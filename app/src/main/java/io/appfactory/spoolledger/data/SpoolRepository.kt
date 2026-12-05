package io.appfactory.spoolledger.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.room.withTransaction
import io.appfactory.spoolledger.domain.DryingLogEntry
import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.domain.PrintJobRecord
import io.appfactory.spoolledger.domain.SavedQuote
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException
import kotlin.math.max

@Serializable
data class SpoolVaultBackup(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val spools: List<FilamentSpool>,
)

data class AppPreferences(
    val darkThemeOverride: String = "SYSTEM",
    val dynamicColor: Boolean = false,
    val onboardingDismissed: Boolean = false,
    val defaultKwhRate: Double = 0.16,
    val defaultPrinterWatts: Double = 180.0,
    val studioBrandName: String = "Maker Bench Studio",
    val hapticsEnabled: Boolean = true,
)

class AppPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
) {
    private val keyDarkTheme = stringPreferencesKey("dark_theme_override")
    private val keyDynamicColor = booleanPreferencesKey("dynamic_color")
    private val keyOnboarding = booleanPreferencesKey("onboarding_dismissed")
    private val keyKwhRate = doublePreferencesKey("default_kwh_rate")
    private val keyWatts = doublePreferencesKey("default_printer_watts")
    private val keyBrandName = stringPreferencesKey("studio_brand_name")
    private val keyHaptics = booleanPreferencesKey("haptics_enabled")

    val preferences: Flow<AppPreferences> =
        dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }.map { prefs ->
                AppPreferences(
                    darkThemeOverride = prefs[keyDarkTheme] ?: "SYSTEM",
                    dynamicColor = prefs[keyDynamicColor] ?: false,
                    onboardingDismissed = prefs[keyOnboarding] ?: false,
                    defaultKwhRate = prefs[keyKwhRate] ?: 0.16,
                    defaultPrinterWatts = prefs[keyWatts] ?: 180.0,
                    studioBrandName = prefs[keyBrandName] ?: "Maker Bench Studio",
                    hapticsEnabled = prefs[keyHaptics] ?: true,
                )
            }

    suspend fun setDarkThemeOverride(mode: String) {
        dataStore.edit { it[keyDarkTheme] = mode }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { it[keyDynamicColor] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { it[keyHaptics] = enabled }
    }

    suspend fun dismissOnboarding() {
        dataStore.edit { it[keyOnboarding] = true }
    }

    suspend fun updateWorkshopDefaults(
        kwhRate: Double,
        printerWatts: Double,
        studioBrandName: String,
    ) {
        val safeKwh = if (kwhRate.isFinite()) kwhRate.coerceIn(0.01, 5.0) else 0.16
        val safeWatts = if (printerWatts.isFinite()) printerWatts.coerceIn(20.0, 2500.0) else 180.0
        dataStore.edit { prefs ->
            prefs[keyKwhRate] = safeKwh
            prefs[keyWatts] = safeWatts
            prefs[keyBrandName] = studioBrandName.trim().ifEmpty { "Maker Bench Studio" }
        }
    }
}

class SpoolRepository(
    private val database: SpoolLedgerDatabase,
    private val onVaultMutated: suspend () -> Unit = {},
) {
    internal val syncStore: SpoolSyncStore = SpoolSyncStore(database, onVaultMutated)
    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    val spools: Flow<List<FilamentSpool>> =
        database.spoolDao().observeAll().map { list -> list.map { it.toDomain() } }

    val recentPrintJobs: Flow<List<PrintJobRecord>> =
        database.printJobDao().observeRecent().map { list -> list.map { it.toDomain() } }

    val recentQuotes: Flow<List<SavedQuote>> =
        database.savedQuoteDao().observeRecent().map { list -> list.map { it.toDomain() } }

    val recentDryingLogs: Flow<List<DryingLogEntry>> =
        database.dryingLogDao().observeRecent().map { list -> list.map { it.toDomain() } }

    suspend fun seedIfEmpty(nowEpochMs: Long = System.currentTimeMillis()) {
        val seeded =
            database.withTransaction {
                if (database.spoolDao().count() > 0) {
                    false
                } else {
                    database.spoolDao().insertAll(buildStarterSpools(nowEpochMs).map { it.toEntity() })
                    database.savedQuoteDao().insert(
                        SavedQuote(
                            jobName = "Gridfinity 3x4 Organizer Tray",
                            customerName = "Local Workshop",
                            materialSummary = "PLA · Prusa Orange",
                            totalGrams = 142.0,
                            durationHours = 4.5,
                            baseProductionCost = 4.28,
                            suggestedPrice = 12.90,
                            marginPercent = 40.0,
                            commercialMode = true,
                            createdAtEpochMs = nowEpochMs - 3_600_000L,
                        ).toEntity(),
                    )
                    true
                }
            }
        if (seeded) onVaultMutated()
    }

    suspend fun upsertSpool(spool: FilamentSpool): Long {
        val id = database.spoolDao().insert(spool.copy(updatedAtEpochMs = System.currentTimeMillis()).toEntity())
        onVaultMutated()
        return id
    }

    suspend fun deleteSpool(spoolId: Long) {
        database.spoolDao().deleteById(spoolId)
        onVaultMutated()
    }

    suspend fun updateSpoolRemainingGrams(
        spoolId: Long,
        newRemainingGrams: Double,
    ): FilamentSpool? {
        val updated =
            database.withTransaction {
                val current = database.spoolDao().getById(spoolId) ?: return@withTransaction null
                val safeGrams = if (newRemainingGrams.isFinite()) newRemainingGrams else current.remainingGrams
                val clamped = safeGrams.coerceIn(0.0, max(current.initialNetGrams, safeGrams).coerceAtMost(100_000.0))
                val next = current.copy(remainingGrams = clamped, updatedAtEpochMs = System.currentTimeMillis())
                database.spoolDao().update(next)
                next.toDomain()
            }
        if (updated != null) onVaultMutated()
        return updated
    }

    suspend fun logPrintJobAndDeduct(
        spoolId: Long,
        jobName: String,
        gramsUsed: Double,
        durationHours: Double,
        estimatedCost: Double,
    ): Boolean {
        val ok =
            database.withTransaction {
                val current = database.spoolDao().getById(spoolId) ?: return@withTransaction false
                val safeGrams = if (gramsUsed.isFinite()) max(0.0, gramsUsed) else 0.0
                val safeHours = if (durationHours.isFinite()) max(0.0, durationHours) else 0.0
                val safeCost = if (estimatedCost.isFinite()) max(0.0, estimatedCost) else 0.0
                val remaining = max(0.0, current.remainingGrams - safeGrams)
                val now = System.currentTimeMillis()
                database.spoolDao().update(current.copy(remainingGrams = remaining, updatedAtEpochMs = now))
                database.printJobDao().insert(
                    PrintJobRecord(
                        spoolId = current.id,
                        spoolLabel = "${current.brand} ${current.colorName}",
                        jobName = jobName.trim().ifEmpty { "Print Job" },
                        gramsUsed = safeGrams,
                        durationHours = safeHours,
                        estimatedCost = safeCost,
                        loggedAtEpochMs = now,
                    ).toEntity(),
                )
                true
            }
        if (ok) onVaultMutated()
        return ok
    }

    suspend fun saveQuote(quote: SavedQuote): Long {
        val id = database.savedQuoteDao().insert(quote.toEntity())
        onVaultMutated()
        return id
    }

    suspend fun logDryingSession(
        spoolId: Long,
        dryingTempC: Int,
        durationHours: Double,
        storageHumidityPct: Int,
        notes: String,
    ): Boolean {
        val ok =
            database.withTransaction {
                val current = database.spoolDao().getById(spoolId) ?: return@withTransaction false
                val now = System.currentTimeMillis()
                val safeHumidity = storageHumidityPct.coerceIn(5, 99)
                val safeDuration = if (durationHours.isFinite()) max(0.5, durationHours) else 1.0
                database.spoolDao().update(
                    current.copy(
                        storageHumidityPct = safeHumidity,
                        lastDriedEpochMs = now,
                        updatedAtEpochMs = now,
                    ),
                )
                database.dryingLogDao().insert(
                    DryingLogEntry(
                        spoolId = current.id,
                        spoolLabel = "${current.brand} ${current.colorName}",
                        material = FilamentMaterial.fromNameOrDefault(current.material),
                        dryingTempC = dryingTempC.coerceIn(30, 140),
                        durationHours = safeDuration,
                        storageHumidityPct = safeHumidity,
                        notes = notes.trim().take(500),
                        loggedAtEpochMs = now,
                    ).toEntity(),
                )
                true
            }
        if (ok) onVaultMutated()
        return ok
    }

    suspend fun exportSpoolsToJson(): String {
        val snapshot = database.spoolDao().getAllSnapshot().map { it.toDomain() }
        return withContext(Dispatchers.Default) {
            json.encodeToString(
                SpoolVaultBackup(
                    exportedAtEpochMs = System.currentTimeMillis(),
                    spools = snapshot,
                ),
            )
        }
    }

    suspend fun exportSpoolsToCsv(): String {
        val snapshot = database.spoolDao().getAllSnapshot().map { it.toDomain() }
        return withContext(Dispatchers.Default) {
            formatSpoolsCsv(snapshot)
        }
    }

    suspend fun importSpoolsFromJson(rawJson: String): Result<Int> =
        runCatching {
            require(rawJson.isNotBlank()) { "Backup JSON is empty." }
            require(rawJson.length <= MAX_IMPORT_JSON_CHARS) { "Backup JSON exceeds size limit." }
            val entities =
                withContext(Dispatchers.Default) {
                    val backup = json.decodeFromString<SpoolVaultBackup>(rawJson)
                    require(backup.schemaVersion == 1) { "Unsupported backup schema version." }
                    require(backup.spools.isNotEmpty()) { "Backup contains no spools." }
                    require(backup.spools.size <= MAX_IMPORT_SPOOLS) { "Backup exceeds maximum spool count." }
                    val now = System.currentTimeMillis()
                    backup.spools.map { sanitizeImportedSpool(it, now).toEntity() }
                }
            database.withTransaction {
                database.spoolDao().insertAll(entities)
            }
            onVaultMutated()
            entities.size
        }.onFailure { err ->
            if (err is CancellationException) throw err
        }

    private companion object {
        const val MAX_IMPORT_JSON_CHARS = 2_000_000
        const val MAX_IMPORT_SPOOLS = 1_000
    }
}

private fun sanitizeImportedSpool(
    spool: FilamentSpool,
    nowEpochMs: Long,
): FilamentSpool {
    val safeInitial =
        if (spool.initialNetGrams.isFinite()) spool.initialNetGrams.coerceIn(50.0, 50_000.0) else 1000.0
    val safeRemaining =
        if (spool.remainingGrams.isFinite()) spool.remainingGrams.coerceIn(0.0, 50_000.0) else safeInitial
    val safeColorName = spool.colorName.trim().take(60).ifEmpty { "Unknown" }
    return spool.copy(
        id = 0L,
        brand = spool.brand.trim().take(80).ifEmpty { "Generic" },
        name =
        spool.name
            .trim()
            .take(120)
            .ifEmpty { "${spool.material.displayName} $safeColorName".take(120) },
        colorName = safeColorName,
        diameterMm = if (spool.diameterMm.isFinite()) spool.diameterMm.coerceIn(1.0, 3.2) else 1.75,
        initialNetGrams = safeInitial,
        remainingGrams = safeRemaining,
        emptySpoolTareGrams =
        if (spool.emptySpoolTareGrams.isFinite()) spool.emptySpoolTareGrams.coerceIn(0.0, 5_000.0) else 200.0,
        purchasePrice =
        if (spool.purchasePrice.isFinite()) spool.purchasePrice.coerceIn(0.0, 10_000.0) else 24.99,
        nozzleTempC = spool.nozzleTempC.coerceIn(150, 400),
        bedTempC = spool.bedTempC.coerceIn(0, 160),
        storageHumidityPct = spool.storageHumidityPct.coerceIn(5, 99),
        lastDriedEpochMs = spool.lastDriedEpochMs.coerceAtLeast(0L),
        notes = spool.notes.trim().take(500),
        updatedAtEpochMs = nowEpochMs,
    )
}
