package io.appfactory.spoolledger.data

import androidx.room.withTransaction
import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.domain.SavedQuote
import java.util.Locale

internal fun buildStarterSpools(now: Long): List<FilamentSpool> =
    listOf(
        FilamentSpool(
            brand = "Prusament",
            name = "PLA Prusa Orange",
            material = FilamentMaterial.PLA,
            colorName = "Prusa Orange",
            colorHex = 0xFFEA580C,
            diameterMm = 1.75,
            initialNetGrams = 1000.0,
            remainingGrams = 740.0,
            emptySpoolTareGrams = 201.0,
            purchasePrice = 29.99,
            nozzleTempC = 215,
            bedTempC = 60,
            storageHumidityPct = 28,
            lastDriedEpochMs = now - 5 * 86_400_000L,
            notes = "Primary prototyping spool",
            updatedAtEpochMs = now,
        ),
        FilamentSpool(
            brand = "Polymaker",
            name = "PolyLite PETG Teal",
            material = FilamentMaterial.PETG,
            colorName = "Machined Teal",
            colorHex = 0xFF0D9488,
            diameterMm = 1.75,
            initialNetGrams = 1000.0,
            remainingGrams = 165.0,
            emptySpoolTareGrams = 140.0,
            purchasePrice = 24.99,
            nozzleTempC = 240,
            bedTempC = 80,
            storageHumidityPct = 44,
            lastDriedEpochMs = now - 26 * 86_400_000L,
            notes = "Low filament — functional brackets",
            updatedAtEpochMs = now - 10_000L,
        ),
        FilamentSpool(
            brand = "eSUN",
            name = "ABS+ Graphite",
            material = FilamentMaterial.ABS,
            colorName = "Graphite",
            colorHex = 0xFF475569,
            diameterMm = 1.75,
            initialNetGrams = 1000.0,
            remainingGrams = 590.0,
            emptySpoolTareGrams = 230.0,
            purchasePrice = 22.99,
            nozzleTempC = 250,
            bedTempC = 100,
            storageHumidityPct = 30,
            lastDriedEpochMs = now - 10 * 86_400_000L,
            notes = "Enclosed printhead mounts",
            updatedAtEpochMs = now - 20_000L,
        ),
        FilamentSpool(
            brand = "Bambu Lab",
            name = "TPU 95A HF Violet",
            material = FilamentMaterial.TPU,
            colorName = "Calibration Violet",
            colorHex = 0xFF7C3AED,
            diameterMm = 1.75,
            initialNetGrams = 1000.0,
            remainingGrams = 860.0,
            emptySpoolTareGrams = 250.0,
            purchasePrice = 39.99,
            nozzleTempC = 228,
            bedTempC = 50,
            storageHumidityPct = 38,
            lastDriedEpochMs = now - 18 * 86_400_000L,
            notes = "Vibration dampers & gaskets",
            updatedAtEpochMs = now - 30_000L,
        ),
    )

internal fun formatSpoolsCsv(snapshot: List<FilamentSpool>): String {
    val header = "brand,name,material,color,diameter_mm,remaining_g,initial_g,tare_g,price_usd,humidity_pct"
    val rows =
        snapshot.map { s ->
            listOf(
                csvEscape(s.brand),
                csvEscape(s.name),
                s.material.name,
                csvEscape(s.colorName),
                s.diameterMm.toString(),
                s.remainingGrams.toInt().toString(),
                s.initialNetGrams.toInt().toString(),
                s.emptySpoolTareGrams.toInt().toString(),
                String.format(Locale.US, "%.2f", s.purchasePrice),
                s.storageHumidityPct.toString(),
            ).joinToString(",")
        }
    return (listOf(header) + rows).joinToString("\n")
}

private fun csvEscape(raw: String): String {
    val flattened = raw.replace("\r", " ").replace("\n", " ")
    val trimmedFirst = flattened.trimStart().firstOrNull()
    val formulaSafe =
        if (trimmedFirst != null && trimmedFirst in charArrayOf('=', '+', '-', '@', '\t')) {
            "'$flattened"
        } else {
            flattened
        }
    return if (
        formulaSafe.contains(",") ||
        formulaSafe.contains("\"") ||
        formulaSafe != flattened
    ) {
        "\"${formulaSafe.replace("\"", "\"\"")}\""
    } else {
        formulaSafe
    }
}

class SpoolSyncStore(
    private val database: SpoolLedgerDatabase,
    private val onVaultMutated: suspend () -> Unit = {},
) {
    suspend fun deleteQuote(quoteId: Long) {
        database.savedQuoteDao().deleteById(quoteId)
        onVaultMutated()
    }

    suspend fun getSpoolsSnapshot(): List<FilamentSpool> =
        database.spoolDao().getAllSnapshot().map { it.toDomain() }

    suspend fun getQuotesSnapshot(): List<SavedQuote> =
        database.savedQuoteDao().getAllSnapshot().map { it.toDomain() }

    suspend fun mergeRemoteSnapshot(
        remoteSpools: List<FilamentSpool>,
        remoteQuotes: List<SavedQuote>,
    ) {
        val changed =
            database.withTransaction {
                var anyInserted = false
                val existingSpoolKeys =
                    database
                        .spoolDao()
                        .getAllSnapshot()
                        .map { "${it.brand.lowercase()}|${it.name.lowercase()}|${it.material}" }
                        .toSet()
                val missingSpools =
                    remoteSpools.filter {
                        "${it.brand.lowercase()}|${it.name.lowercase()}|${it.material.name}" !in existingSpoolKeys
                    }
                if (missingSpools.isNotEmpty()) {
                    database.spoolDao().insertAll(missingSpools.map { it.copy(id = 0L).toEntity() })
                    anyInserted = true
                }

                val existingQuoteKeys =
                    database
                        .savedQuoteDao()
                        .getAllSnapshot()
                        .map { "${it.jobName.lowercase()}|${it.createdAtEpochMs}" }
                        .toSet()
                remoteQuotes
                    .filter { "${it.jobName.lowercase()}|${it.createdAtEpochMs}" !in existingQuoteKeys }
                    .forEach { quote ->
                        database.savedQuoteDao().insert(quote.copy(id = 0L).toEntity())
                        anyInserted = true
                    }
                anyInserted
            }
        if (changed) onVaultMutated()
    }
}
