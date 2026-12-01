package io.appfactory.spoolledger

import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentPhysicsEngine
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.domain.HumidityStatus
import io.appfactory.spoolledger.domain.MoistureEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class FilamentPhysicsEngineTest {
    private fun sampleSpool(
        material: FilamentMaterial = FilamentMaterial.PLA,
        remainingGrams: Double = 750.0,
        initialNetGrams: Double = 1000.0,
        purchasePrice: Double = 24.99,
        storageHumidityPct: Int = 30,
        lastDriedEpochMs: Long = 1_700_000_000_000L,
    ): FilamentSpool =
        FilamentSpool(
            id = 1L,
            brand = "TestBrand",
            name = "Test ${material.displayName}",
            material = material,
            colorName = "Orange",
            colorHex = 0xFFEA580C,
            diameterMm = FilamentPhysicsEngine.DIAMETER_175_MM,
            initialNetGrams = initialNetGrams,
            remainingGrams = remainingGrams,
            emptySpoolTareGrams = 200.0,
            purchasePrice = purchasePrice,
            storageHumidityPct = storageHumidityPct,
            lastDriedEpochMs = lastDriedEpochMs,
        )

    @Test
    fun crossSectionAreaMm2_handlesStandardDiametersAndInvalidInputs() {
        val area175 = FilamentPhysicsEngine.crossSectionAreaMm2(FilamentPhysicsEngine.DIAMETER_175_MM)
        val area285 = FilamentPhysicsEngine.crossSectionAreaMm2(FilamentPhysicsEngine.DIAMETER_285_MM)

        assertEquals(PI * 0.875 * 0.875, area175, 1e-9)
        assertEquals(PI * 1.425 * 1.425, area285, 1e-9)
        assertEquals(0.0, FilamentPhysicsEngine.crossSectionAreaMm2(0.0), 1e-9)
        assertEquals(0.0, FilamentPhysicsEngine.crossSectionAreaMm2(-1.75), 1e-9)
    }

    @Test
    fun gramsAndMetersConversions_matchPolymerDensitiesFor175And285Mm() {
        val fdmMaterials =
            listOf(
                FilamentMaterial.PLA,
                FilamentMaterial.PETG,
                FilamentMaterial.ABS,
                FilamentMaterial.TPU,
                FilamentMaterial.NYLON,
            )
        val diameters =
            listOf(
                FilamentPhysicsEngine.DIAMETER_175_MM,
                FilamentPhysicsEngine.DIAMETER_285_MM,
            )

        for (diameter in diameters) {
            val expectedArea = FilamentPhysicsEngine.crossSectionAreaMm2(diameter)
            for (material in fdmMaterials) {
                val expectedGpm = expectedArea * material.densityGPerCm3
                val actualGpm = FilamentPhysicsEngine.gramsPerMeter(diameter, material)
                assertEquals(expectedGpm, actualGpm, 1e-9)

                val meters = FilamentPhysicsEngine.gramsToMeters(1000.0, diameter, material)
                assertTrue(meters > 0.0)
                assertEquals(1000.0 / expectedGpm, meters, 1e-6)

                val roundTripGrams = FilamentPhysicsEngine.metersToGrams(meters, diameter, material)
                assertEquals(1000.0, roundTripGrams, 1e-6)
            }

            assertEquals(0.0, FilamentPhysicsEngine.gramsPerMeter(diameter, FilamentMaterial.RESIN), 1e-9)
            assertEquals(0.0, FilamentPhysicsEngine.gramsToMeters(500.0, diameter, FilamentMaterial.RESIN), 1e-9)
            assertEquals(0.0, FilamentPhysicsEngine.metersToGrams(100.0, diameter, FilamentMaterial.RESIN), 1e-9)
        }

        assertEquals(0.0, FilamentPhysicsEngine.gramsPerMeter(0.0, FilamentMaterial.PLA), 1e-9)
        assertEquals(0.0, FilamentPhysicsEngine.gramsToMeters(0.0, 1.75, FilamentMaterial.PLA), 1e-9)
        assertEquals(0.0, FilamentPhysicsEngine.gramsToMeters(-25.0, 1.75, FilamentMaterial.PLA), 1e-9)
        assertEquals(0.0, FilamentPhysicsEngine.metersToGrams(0.0, 1.75, FilamentMaterial.PLA), 1e-9)
        assertEquals(0.0, FilamentPhysicsEngine.metersToGrams(-12.0, 1.75, FilamentMaterial.PLA), 1e-9)
    }

    @Test
    fun remainingFromScale_subtractsTareAndClampsNegativeInputs() {
        assertEquals(740.0, FilamentPhysicsEngine.remainingFromScale(941.0, 201.0), 1e-6)
        assertEquals(0.0, FilamentPhysicsEngine.remainingFromScale(180.0, 201.0), 1e-6)
        assertEquals(500.0, FilamentPhysicsEngine.remainingFromScale(500.0, -25.0), 1e-6)
        assertEquals(0.0, FilamentPhysicsEngine.remainingFromScale(-10.0, -25.0), 1e-6)
        assertEquals(0.0, FilamentPhysicsEngine.remainingFromScale(-10.0, 200.0), 1e-6)
    }

    @Test
    fun remainingFraction_costPerKg_andIsLowSpool_handleBoundaries() {
        assertEquals(0.75f, FilamentPhysicsEngine.remainingFraction(750.0, 1000.0), 1e-6f)
        assertEquals(1.0f, FilamentPhysicsEngine.remainingFraction(1200.0, 1000.0), 1e-6f)
        assertEquals(0.0f, FilamentPhysicsEngine.remainingFraction(-50.0, 1000.0), 1e-6f)
        assertEquals(0.0f, FilamentPhysicsEngine.remainingFraction(500.0, 0.0), 1e-6f)
        assertEquals(0.0f, FilamentPhysicsEngine.remainingFraction(500.0, -100.0), 1e-6f)

        assertEquals(24.99, FilamentPhysicsEngine.costPerKg(24.99, 1000.0), 1e-6)
        assertEquals(30.0, FilamentPhysicsEngine.costPerKg(15.0, 500.0), 1e-6)
        assertEquals(0.0, FilamentPhysicsEngine.costPerKg(0.0, 1000.0), 1e-6)
        assertEquals(0.0, FilamentPhysicsEngine.costPerKg(-10.0, 1000.0), 1e-6)
        assertEquals(0.0, FilamentPhysicsEngine.costPerKg(25.0, 0.0), 1e-6)

        assertTrue(FilamentPhysicsEngine.isLowSpool(200.0))
        assertTrue(FilamentPhysicsEngine.isLowSpool(199.9))
        assertFalse(FilamentPhysicsEngine.isLowSpool(200.1))
        assertFalse(FilamentPhysicsEngine.isLowSpool(150.0, thresholdGrams = 100.0))
        assertTrue(FilamentPhysicsEngine.isLowSpool(100.0, thresholdGrams = 100.0))

        val spool = sampleSpool(remainingGrams = 165.0, initialNetGrams = 1000.0, purchasePrice = 24.99)
        assertTrue(spool.isLow)
        assertEquals(0.165f, spool.remainingFraction, 1e-6f)
        assertEquals(24.99, spool.costPerKg, 1e-6)
        assertTrue(spool.remainingMeters > 50.0)
    }

    @Test
    fun moistureEvaluator_classifiesOptimalWatchAndDryRequired() {
        val dayMs = 86_400_000L
        val now = 1_700_000_000_000L

        val optimalPla =
            sampleSpool(
                material = FilamentMaterial.PLA,
                storageHumidityPct = 50,
                lastDriedEpochMs = 0L,
            )
        assertEquals(HumidityStatus.OPTIMAL, MoistureEvaluator.evaluate(optimalPla, now))

        val optimalNylon =
            sampleSpool(
                material = FilamentMaterial.NYLON,
                storageHumidityPct = 20,
                lastDriedEpochMs = now - 21L * dayMs,
            )
        assertEquals(HumidityStatus.OPTIMAL, MoistureEvaluator.evaluate(optimalNylon, now))

        val watchPla =
            sampleSpool(
                material = FilamentMaterial.PLA,
                storageHumidityPct = 55,
                lastDriedEpochMs = now - 2L * dayMs,
            )
        assertEquals(HumidityStatus.WATCH, MoistureEvaluator.evaluate(watchPla, now))

        val watchAgedPetg =
            sampleSpool(
                material = FilamentMaterial.PETG,
                storageHumidityPct = 30,
                lastDriedEpochMs = now - 22L * dayMs,
            )
        assertEquals(HumidityStatus.WATCH, MoistureEvaluator.evaluate(watchAgedPetg, now))

        val watchNeverDriedTpu =
            sampleSpool(
                material = FilamentMaterial.TPU,
                storageHumidityPct = 25,
                lastDriedEpochMs = 0L,
            )
        assertEquals(HumidityStatus.WATCH, MoistureEvaluator.evaluate(watchNeverDriedTpu, now))

        val dryRequiredPla =
            sampleSpool(
                material = FilamentMaterial.PLA,
                storageHumidityPct = 59,
                lastDriedEpochMs = now,
            )
        assertEquals(HumidityStatus.DRY_REQUIRED, MoistureEvaluator.evaluate(dryRequiredPla, now))

        val dryRequiredPetg =
            sampleSpool(
                material = FilamentMaterial.PETG,
                storageHumidityPct = 36,
                lastDriedEpochMs = now,
            )
        assertEquals(HumidityStatus.DRY_REQUIRED, MoistureEvaluator.evaluate(dryRequiredPetg, now))

        val dryRequiredNylon =
            sampleSpool(
                material = FilamentMaterial.NYLON,
                storageHumidityPct = 21,
                lastDriedEpochMs = now,
            )
        assertEquals(HumidityStatus.DRY_REQUIRED, MoistureEvaluator.evaluate(dryRequiredNylon, now))
    }
}
