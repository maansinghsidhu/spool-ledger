package io.appfactory.spoolledger.domain

import kotlin.math.PI
import kotlin.math.max

/**
 * Pure-Kotlin filament physics solver.
 * Converts between filament mass (grams) and length (meters) from filament diameter and polymer density,
 * and computes remaining net filament weight from a kitchen scale gross weight minus empty spool tare.
 */
object FilamentPhysicsEngine {
    const val DIAMETER_175_MM: Double = 1.75
    const val DIAMETER_285_MM: Double = 2.85
    const val DEFAULT_LOW_SPOOL_GRAMS: Double = 200.0

    fun crossSectionAreaMm2(diameterMm: Double): Double {
        if (!diameterMm.isFinite() || diameterMm <= 0.0) return 0.0
        val radius = diameterMm / 2.0
        return PI * radius * radius
    }

    /**
     * Grams per linear meter of cylindrical filament.
     * 1 meter = 1000 mm -> volume in cm^3 = (area_mm2 * 1000) / 1000 = area_mm2.
     */
    fun gramsPerMeter(
        diameterMm: Double,
        material: FilamentMaterial,
    ): Double {
        if (material == FilamentMaterial.RESIN || !diameterMm.isFinite() || diameterMm <= 0.0) return 0.0
        return crossSectionAreaMm2(diameterMm) * material.densityGPerCm3
    }

    fun gramsToMeters(
        grams: Double,
        diameterMm: Double,
        material: FilamentMaterial,
    ): Double {
        val gpm = gramsPerMeter(diameterMm, material)
        return if (!grams.isFinite() || grams <= 0.0 || gpm <= 0.0) 0.0 else grams / gpm
    }

    fun metersToGrams(
        meters: Double,
        diameterMm: Double,
        material: FilamentMaterial,
    ): Double {
        if (!meters.isFinite() || meters <= 0.0) return 0.0
        return meters * gramsPerMeter(diameterMm, material)
    }

    fun remainingFromScale(
        grossWeightGrams: Double,
        emptySpoolTareGrams: Double,
    ): Double {
        val safeGross = if (grossWeightGrams.isFinite()) grossWeightGrams else 0.0
        val safeTare = if (emptySpoolTareGrams.isFinite()) max(0.0, emptySpoolTareGrams) else 0.0
        return max(0.0, safeGross - safeTare)
    }

    fun remainingFraction(
        remainingGrams: Double,
        initialNetGrams: Double,
    ): Float {
        if (!remainingGrams.isFinite() || !initialNetGrams.isFinite() || initialNetGrams <= 0.0) return 0f
        return (remainingGrams / initialNetGrams).toFloat().coerceIn(0f, 1f)
    }

    fun costPerGram(
        spoolPrice: Double,
        initialNetGrams: Double,
    ): Double {
        if (!spoolPrice.isFinite() || !initialNetGrams.isFinite() || spoolPrice <= 0.0 || initialNetGrams <= 0.0) {
            return 0.0
        }
        return spoolPrice / initialNetGrams
    }

    fun costPerKg(
        spoolPrice: Double,
        initialNetGrams: Double,
    ): Double = costPerGram(spoolPrice, initialNetGrams) * 1000.0

    fun isLowSpool(
        remainingGrams: Double,
        thresholdGrams: Double = DEFAULT_LOW_SPOOL_GRAMS,
    ): Boolean = remainingGrams <= thresholdGrams
}
