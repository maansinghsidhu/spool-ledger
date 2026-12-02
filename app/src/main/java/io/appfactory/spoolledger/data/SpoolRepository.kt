package io.appfactory.spoolledger.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.appfactory.spoolledger.domain.DryingLogEntry
import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.domain.PrintJobRecord
import io.appfactory.spoolledger.domain.SavedQuote
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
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
        dataStore.data.map { prefs ->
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
) {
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
        if (database.spoolDao().count() > 0) return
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
    }

    suspend fun upsertSpool(spool: FilamentSpool): Long =
        database.spoolDao().insert(spool.copy(updatedAtEpochMs = System.currentTimeMillis()).toEntity())

    suspend fun deleteSpool(spoolId: Long) {
        database.spoolDao().deleteById(spoolId)
    }

    suspend fun updateSpoolRemainingGrams(
        spoolId: Long,
        newRemainingGrams: Double,
    ): FilamentSpool? {
        val current = database.spoolDao().getById(spoolId) ?: return null
        val safeGrams = if (newRemainingGrams.isFinite()) newRemainingGrams else current.remainingGrams
        val clamped = safeGrams.coerceIn(0.0, max(current.initialNetGrams, safeGrams).coerceAtMost(100_000.0))
        val updated = current.copy(remainingGrams = clamped, updatedAtEpochMs = System.currentTimeMillis())
        database.spoolDao().update(updated)
        return updated.toDomain()
    }

    suspend fun logPrintJobAndDeduct(
        spoolId: Long,
        jobName: String,
        gramsUsed: Double,
        durationHours: Double,
        estimatedCost: Double,
    ): Boolean {
        val current = database.spoolDao().getById(spoolId) ?: return false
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
        return true
    }

    suspend fun saveQuote(quote: SavedQuote): Long = database.savedQuoteDao().insert(quote.toEntity())

    suspend fun deleteQuote(quoteId: Long) {
        database.savedQuoteDao().deleteById(quoteId)
    }

    suspend fun getSpoolsSnapshot(): List<FilamentSpool> =
        database.spoolDao().getAllSnapshot().map { it.toDomain() }

    suspend fun getQuotesSnapshot(): List<SavedQuote> =
        database.savedQuoteDao().getAllSnapshot().map { it.toDomain() }

    suspend fun mergeRemoteSnapshot(
        remoteSpools: List<FilamentSpool>,
        remoteQuotes: List<SavedQuote>,
    ) = mergeRemoteVaultSnapshot(database, remoteSpools, remoteQuotes)

    suspend fun logDryingSession(
        spoolId: Long,
        dryingTempC: Int,
        durationHours: Double,
        storageHumidityPct: Int,
        notes: String,
    ): Boolean {
        val current = database.spoolDao().getById(spoolId) ?: return false
        val now = System.currentTimeMillis()
        database.spoolDao().update(
            current.copy(
                storageHumidityPct = storageHumidityPct.coerceIn(5, 99),
                lastDriedEpochMs = now,
                updatedAtEpochMs = now,
            ),
        )
        database.dryingLogDao().insert(
            DryingLogEntry(
                spoolId = current.id,
                spoolLabel = "${current.brand} ${current.colorName}",
                material = FilamentMaterial.fromNameOrDefault(current.material),
                dryingTempC = dryingTempC,
                durationHours = max(0.5, durationHours),
                storageHumidityPct = storageHumidityPct.coerceIn(5, 99),
                notes = notes.trim(),
                loggedAtEpochMs = now,
            ).toEntity(),
        )
        return true
    }

    suspend fun exportSpoolsToJson(): String =
        json.encodeToString(
            SpoolVaultBackup(
                exportedAtEpochMs = System.currentTimeMillis(),
                spools = getSpoolsSnapshot(),
            ),
        )

    suspend fun exportSpoolsToCsv(): String = formatSpoolsCsv(getSpoolsSnapshot())

    suspend fun importSpoolsFromJson(rawJson: String): Result<Int> =
        runCatching {
            val backup = json.decodeFromString<SpoolVaultBackup>(rawJson)
            val now = System.currentTimeMillis()
            val entities = backup.spools.map { it.copy(id = 0L, updatedAtEpochMs = now).toEntity() }
            database.spoolDao().insertAll(entities)
            entities.size
        }
}
