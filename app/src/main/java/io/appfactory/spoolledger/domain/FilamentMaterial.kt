package io.appfactory.spoolledger.domain

import androidx.annotation.StringRes
import io.appfactory.spoolledger.R

data class DryingProfile(
    val dryingTempC: Int,
    val dryingHours: Int,
    val maxSafeHumidityPct: Int,
) {
    val moistureSensitive: Boolean
        get() = maxSafeHumidityPct <= 35
}

enum class FilamentMaterial(
    val displayName: String,
    val densityGPerCm3: Double,
    val defaultNozzleC: Int,
    val defaultBedC: Int,
    val drying: DryingProfile,
) {
    PLA(
        displayName = "PLA",
        densityGPerCm3 = 1.24,
        defaultNozzleC = 210,
        defaultBedC = 60,
        drying = DryingProfile(dryingTempC = 45, dryingHours = 4, maxSafeHumidityPct = 50),
    ),
    PETG(
        displayName = "PETG",
        densityGPerCm3 = 1.27,
        defaultNozzleC = 240,
        defaultBedC = 80,
        drying = DryingProfile(dryingTempC = 65, dryingHours = 6, maxSafeHumidityPct = 35),
    ),
    ABS(
        displayName = "ABS",
        densityGPerCm3 = 1.04,
        defaultNozzleC = 250,
        defaultBedC = 100,
        drying = DryingProfile(dryingTempC = 80, dryingHours = 4, maxSafeHumidityPct = 45),
    ),
    TPU(
        displayName = "TPU",
        densityGPerCm3 = 1.21,
        defaultNozzleC = 225,
        defaultBedC = 50,
        drying = DryingProfile(dryingTempC = 55, dryingHours = 6, maxSafeHumidityPct = 30),
    ),
    ASA(
        displayName = "ASA",
        densityGPerCm3 = 1.07,
        defaultNozzleC = 255,
        defaultBedC = 105,
        drying = DryingProfile(dryingTempC = 80, dryingHours = 4, maxSafeHumidityPct = 45),
    ),
    NYLON(
        displayName = "Nylon (PA)",
        densityGPerCm3 = 1.14,
        defaultNozzleC = 270,
        defaultBedC = 85,
        drying = DryingProfile(dryingTempC = 80, dryingHours = 8, maxSafeHumidityPct = 20),
    ),
    RESIN(
        displayName = "Resin",
        densityGPerCm3 = 1.12,
        defaultNozzleC = 0,
        defaultBedC = 0,
        drying = DryingProfile(dryingTempC = 0, dryingHours = 0, maxSafeHumidityPct = 60),
    ),
    ;

    val dryingTempC: Int get() = drying.dryingTempC
    val dryingHours: Int get() = drying.dryingHours
    val moistureSensitive: Boolean get() = drying.moistureSensitive
    val maxSafeHumidityPct: Int get() = drying.maxSafeHumidityPct

    @get:StringRes
    val displayNameRes: Int
        get() =
            when (this) {
                PLA -> R.string.material_pla
                PETG -> R.string.material_petg
                ABS -> R.string.material_abs
                TPU -> R.string.material_tpu
                ASA -> R.string.material_asa
                NYLON -> R.string.material_nylon
                RESIN -> R.string.material_resin
            }

    companion object {
        fun fromNameOrDefault(raw: String): FilamentMaterial =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PLA
    }
}
