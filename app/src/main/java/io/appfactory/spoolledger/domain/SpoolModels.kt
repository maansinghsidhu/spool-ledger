package io.appfactory.spoolledger.domain

import kotlinx.serialization.Serializable

@Serializable
data class FilamentSpool(
    val id: Long = 0L,
    val brand: String,
    val name: String,
    val material: FilamentMaterial,
    val colorName: String,
    val colorHex: Long,
    val diameterMm: Double = FilamentPhysicsEngine.DIAMETER_175_MM,
    val initialNetGrams: Double = 1000.0,
    val remainingGrams: Double = 1000.0,
    val emptySpoolTareGrams: Double = 200.0,
    val purchasePrice: Double = 24.99,
    val nozzleTempC: Int = material.defaultNozzleC,
    val bedTempC: Int = material.defaultBedC,
    val storageHumidityPct: Int = 32,
    val lastDriedEpochMs: Long = 0L,
    val notes: String = "",
    val updatedAtEpochMs: Long = 0L,
) {
    val remainingMeters: Double
        get() = FilamentPhysicsEngine.gramsToMeters(remainingGrams, diameterMm, material)

    val remainingFraction: Float
        get() = FilamentPhysicsEngine.remainingFraction(remainingGrams, initialNetGrams)

    val costPerKg: Double
        get() = FilamentPhysicsEngine.costPerKg(purchasePrice, initialNetGrams)

    val isLow: Boolean
        get() = FilamentPhysicsEngine.isLowSpool(remainingGrams)
}

@Serializable
data class PrintJobRecord(
    val id: Long = 0L,
    val spoolId: Long,
    val spoolLabel: String,
    val jobName: String,
    val gramsUsed: Double,
    val durationHours: Double,
    val estimatedCost: Double,
    val loggedAtEpochMs: Long,
)

@Serializable
data class SavedQuote(
    val id: Long = 0L,
    val jobName: String,
    val customerName: String = "",
    val materialSummary: String,
    val totalGrams: Double,
    val durationHours: Double,
    val baseProductionCost: Double,
    val suggestedPrice: Double,
    val marginPercent: Double,
    val commercialMode: Boolean,
    val createdAtEpochMs: Long,
)

@Serializable
data class DryingLogEntry(
    val id: Long = 0L,
    val spoolId: Long,
    val spoolLabel: String,
    val material: FilamentMaterial,
    val dryingTempC: Int,
    val durationHours: Double,
    val storageHumidityPct: Int,
    val notes: String = "",
    val loggedAtEpochMs: Long,
)

enum class HumidityStatus {
    OPTIMAL,
    WATCH,
    DRY_REQUIRED,
}

object MoistureEvaluator {
    private const val MILLIS_PER_DAY = 86_400_000L

    fun evaluate(
        spool: FilamentSpool,
        nowEpochMs: Long,
    ): HumidityStatus {
        val threshold = spool.material.maxSafeHumidityPct
        val daysSinceDried =
            if (spool.lastDriedEpochMs > 0L && nowEpochMs >= spool.lastDriedEpochMs) {
                (nowEpochMs - spool.lastDriedEpochMs) / MILLIS_PER_DAY
            } else {
                99L
            }
        return when {
            spool.storageHumidityPct > threshold + 8 -> HumidityStatus.DRY_REQUIRED
            spool.material.moistureSensitive && spool.storageHumidityPct > threshold -> HumidityStatus.DRY_REQUIRED
            spool.material.moistureSensitive && daysSinceDried > 21L -> HumidityStatus.WATCH
            spool.storageHumidityPct > threshold -> HumidityStatus.WATCH
            else -> HumidityStatus.OPTIMAL
        }
    }
}
