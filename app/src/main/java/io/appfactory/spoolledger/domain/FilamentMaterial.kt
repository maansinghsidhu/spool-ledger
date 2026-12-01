package io.appfactory.spoolledger.domain

enum class FilamentMaterial(
    val displayName: String,
    val densityGPerCm3: Double,
    val defaultNozzleC: Int,
    val defaultBedC: Int,
    val dryingTempC: Int,
    val dryingHours: Int,
    val moistureSensitive: Boolean,
    val maxSafeHumidityPct: Int,
) {
    PLA(
        displayName = "PLA",
        densityGPerCm3 = 1.24,
        defaultNozzleC = 210,
        defaultBedC = 60,
        dryingTempC = 45,
        dryingHours = 4,
        moistureSensitive = false,
        maxSafeHumidityPct = 50,
    ),
    PETG(
        displayName = "PETG",
        densityGPerCm3 = 1.27,
        defaultNozzleC = 240,
        defaultBedC = 80,
        dryingTempC = 65,
        dryingHours = 6,
        moistureSensitive = true,
        maxSafeHumidityPct = 35,
    ),
    ABS(
        displayName = "ABS",
        densityGPerCm3 = 1.04,
        defaultNozzleC = 250,
        defaultBedC = 100,
        dryingTempC = 80,
        dryingHours = 4,
        moistureSensitive = false,
        maxSafeHumidityPct = 45,
    ),
    TPU(
        displayName = "TPU",
        densityGPerCm3 = 1.21,
        defaultNozzleC = 225,
        defaultBedC = 50,
        dryingTempC = 55,
        dryingHours = 6,
        moistureSensitive = true,
        maxSafeHumidityPct = 30,
    ),
    ASA(
        displayName = "ASA",
        densityGPerCm3 = 1.07,
        defaultNozzleC = 255,
        defaultBedC = 105,
        dryingTempC = 80,
        dryingHours = 4,
        moistureSensitive = false,
        maxSafeHumidityPct = 45,
    ),
    NYLON(
        displayName = "Nylon (PA)",
        densityGPerCm3 = 1.14,
        defaultNozzleC = 270,
        defaultBedC = 85,
        dryingTempC = 80,
        dryingHours = 8,
        moistureSensitive = true,
        maxSafeHumidityPct = 20,
    ),
    RESIN(
        displayName = "Resin",
        densityGPerCm3 = 1.12,
        defaultNozzleC = 0,
        defaultBedC = 0,
        dryingTempC = 0,
        dryingHours = 0,
        moistureSensitive = false,
        maxSafeHumidityPct = 60,
    ),
    ;

    companion object {
        fun fromNameOrDefault(raw: String): FilamentMaterial =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PLA
    }
}
