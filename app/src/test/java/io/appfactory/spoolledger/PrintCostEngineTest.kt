package io.appfactory.spoolledger

import io.appfactory.spoolledger.domain.AiAdvisorRequest
import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.domain.OfflineFilamentAdvisorEngine
import io.appfactory.spoolledger.domain.PrintCostEngine
import io.appfactory.spoolledger.domain.PrintCostInput
import io.appfactory.spoolledger.domain.SpoolAllocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrintCostEngineTest {
    @Test
    fun calculate_freeMode_computesBaseCostAndExcludesCommercialOverheads() {
        val input =
            PrintCostInput(
                jobName = "Calibration Cube",
                allocations =
                listOf(
                    SpoolAllocation(
                        spoolId = 1L,
                        spoolName = "Prusament PLA",
                        material = FilamentMaterial.PLA,
                        gramsUsed = 100.0,
                        costPerKg = 25.0,
                    ),
                ),
                printDurationHours = 2.0,
                printerWatts = 200.0,
                electricityRatePerKwh = 0.20,
                failureBufferPercent = 10.0,
                commercialMode = false,
                printerDepreciationPerHour = 1.0,
                laborMinutes = 30.0,
                laborHourlyRate = 30.0,
                hardwareInsertsCost = 5.0,
                packagingCost = 2.0,
                marketplaceFeePercent = 15.0,
                profitMarginPercent = 40.0,
            )

        val breakdown = PrintCostEngine.calculate(input)

        assertEquals(100.0, breakdown.totalGrams, 1e-6)
        assertEquals(2.50, breakdown.materialCost, 1e-6)
        assertEquals(0.400, breakdown.electricityKwh, 1e-6)
        assertEquals(0.08, breakdown.electricityCost, 1e-6)
        assertEquals(0.26, breakdown.failureAllowanceCost, 1e-6)
        assertEquals(0.0, breakdown.depreciationCost, 1e-6)
        assertEquals(0.0, breakdown.laborCost, 1e-6)
        assertEquals(0.0, breakdown.extrasCost, 1e-6)
        assertEquals(0.0, breakdown.platformFeeCost, 1e-6)
        assertEquals(0.0, breakdown.netProfitPerUnit, 1e-6)
        assertEquals(0.0, breakdown.effectiveMarginPercent, 1e-6)
        assertEquals(2.84, breakdown.baseProductionCost, 1e-6)
        assertEquals(2.84, breakdown.suggestedUnitPrice, 1e-6)
        assertTrue(breakdown.batchMatrix.isEmpty())
    }

    @Test
    fun calculate_commercialMode_multiSpoolAndBatchMatrix_computesGrossUpAndDiscounts() {
        val input =
            PrintCostInput(
                jobName = "Dual-Color Enclosure",
                allocations =
                listOf(
                    SpoolAllocation(
                        spoolId = 1L,
                        spoolName = "PETG Teal",
                        material = FilamentMaterial.PETG,
                        gramsUsed = 150.0,
                        costPerKg = 24.0,
                    ),
                    SpoolAllocation(
                        spoolId = 2L,
                        spoolName = "ABS Graphite",
                        material = FilamentMaterial.ABS,
                        gramsUsed = 50.0,
                        costPerKg = 30.0,
                    ),
                ),
                printDurationHours = 4.0,
                printerWatts = 180.0,
                electricityRatePerKwh = 0.15,
                failureBufferPercent = 10.0,
                commercialMode = true,
                printerDepreciationPerHour = 0.50,
                laborMinutes = 15.0,
                laborHourlyRate = 24.0,
                hardwareInsertsCost = 1.25,
                packagingCost = 0.75,
                marketplaceFeePercent = 10.0,
                profitMarginPercent = 40.0,
            )

        val breakdown = PrintCostEngine.calculate(input)

        assertEquals(200.0, breakdown.totalGrams, 1e-6)
        assertEquals(5.10, breakdown.materialCost, 1e-6)
        assertEquals(0.720, breakdown.electricityKwh, 1e-6)
        assertEquals(0.11, breakdown.electricityCost, 1e-6)
        assertEquals(0.52, breakdown.failureAllowanceCost, 1e-6)
        assertEquals(2.00, breakdown.depreciationCost, 1e-6)
        assertEquals(6.00, breakdown.laborCost, 1e-6)
        assertEquals(2.00, breakdown.extrasCost, 1e-6)
        assertEquals(15.73, breakdown.baseProductionCost, 1e-6)
        assertEquals(31.46, breakdown.suggestedUnitPrice, 1e-6)
        assertEquals(3.15, breakdown.platformFeeCost, 1e-6)
        assertEquals(12.58, breakdown.netProfitPerUnit, 1e-6)
        assertEquals(40.0, breakdown.effectiveMarginPercent, 1e-6)

        assertEquals(listOf(1, 5, 10, 25, 50), breakdown.batchMatrix.map { it.quantity })
        assertEquals(listOf(0, 8, 15, 22, 28), breakdown.batchMatrix.map { it.discountPercent })
        val firstTier = breakdown.batchMatrix.first()
        assertEquals(breakdown.suggestedUnitPrice, firstTier.unitPrice, 1e-6)
        assertEquals(breakdown.suggestedUnitPrice, firstTier.totalPrice, 1e-6)
        assertEquals(breakdown.netProfitPerUnit, firstTier.totalNetProfit, 1e-6)

        for (i in 1 until breakdown.batchMatrix.size) {
            assertTrue(breakdown.batchMatrix[i].unitPrice < breakdown.batchMatrix[i - 1].unitPrice)
            assertTrue(breakdown.batchMatrix[i].totalPrice > breakdown.batchMatrix[i - 1].totalPrice)
        }
    }

    @Test
    fun calculate_zeroAndNegativeInputs_neverProduceNaNOrNegativePrices() {
        val negativeInput =
            PrintCostInput(
                jobName = "Invalid Edge Case",
                allocations =
                listOf(
                    SpoolAllocation(
                        spoolName = "Bad Spool",
                        material = FilamentMaterial.PLA,
                        gramsUsed = -45.0,
                        costPerKg = -20.0,
                    ),
                ),
                printDurationHours = -3.0,
                printerWatts = -180.0,
                electricityRatePerKwh = -0.25,
                failureBufferPercent = -15.0,
                commercialMode = true,
                printerDepreciationPerHour = -1.0,
                laborMinutes = -20.0,
                laborHourlyRate = -30.0,
                hardwareInsertsCost = -5.0,
                packagingCost = -2.0,
                marketplaceFeePercent = 80.0,
                profitMarginPercent = 99.0,
            )

        val breakdown = PrintCostEngine.calculate(negativeInput)

        assertEquals(0.0, breakdown.totalGrams, 1e-6)
        assertEquals(0.0, breakdown.materialCost, 1e-6)
        assertEquals(0.0, breakdown.electricityKwh, 1e-6)
        assertEquals(0.0, breakdown.electricityCost, 1e-6)
        assertEquals(0.0, breakdown.failureAllowanceCost, 1e-6)
        assertEquals(0.0, breakdown.depreciationCost, 1e-6)
        assertEquals(0.0, breakdown.laborCost, 1e-6)
        assertEquals(0.0, breakdown.extrasCost, 1e-6)
        assertEquals(0.0, breakdown.baseProductionCost, 1e-6)
        assertEquals(0.0, breakdown.suggestedUnitPrice, 1e-6)
        assertEquals(0.0, breakdown.netProfitPerUnit, 1e-6)
        assertEquals(0.0, breakdown.effectiveMarginPercent, 1e-6)
        assertEquals(5, breakdown.batchMatrix.size)

        val clampedDenominatorInput =
            PrintCostInput(
                allocations =
                listOf(
                    SpoolAllocation(
                        spoolName = "PLA",
                        material = FilamentMaterial.PLA,
                        gramsUsed = 100.0,
                        costPerKg = 20.0,
                    ),
                ),
                printDurationHours = 0.0,
                failureBufferPercent = 0.0,
                commercialMode = true,
                printerDepreciationPerHour = 0.0,
                laborMinutes = 0.0,
                marketplaceFeePercent = 45.0,
                profitMarginPercent = 90.0,
            )
        val clamped = PrintCostEngine.calculate(clampedDenominatorInput)
        assertEquals(2.00, clamped.baseProductionCost, 1e-6)
        assertEquals(25.00, clamped.suggestedUnitPrice, 1e-6)
        assertTrue(clamped.suggestedUnitPrice.isFinite())
    }

    @Test
    fun calculate_extremeFiniteInputs_boundOverflowAndNeverProduceNaNOrInfinity() {
        val extremeInput =
            PrintCostInput(
                jobName = "Extreme Overflow Test",
                allocations =
                listOf(
                    SpoolAllocation(
                        spoolName = "Extreme Spool",
                        material = FilamentMaterial.PLA,
                        gramsUsed = 1e308,
                        costPerKg = 1e308,
                    ),
                ),
                printDurationHours = 1e308,
                printerWatts = 1e308,
                electricityRatePerKwh = 1e308,
                failureBufferPercent = 100.0,
                commercialMode = true,
                printerDepreciationPerHour = 1e308,
                laborMinutes = 1e308,
                laborHourlyRate = 1e308,
                hardwareInsertsCost = 1e308,
                packagingCost = 1e308,
                marketplaceFeePercent = 45.0,
                profitMarginPercent = 90.0,
            )

        val breakdown = PrintCostEngine.calculate(extremeInput)

        assertTrue(breakdown.totalGrams.isFinite())
        assertTrue(breakdown.materialCost.isFinite())
        assertTrue(breakdown.electricityKwh.isFinite())
        assertTrue(breakdown.electricityCost.isFinite())
        assertTrue(breakdown.failureAllowanceCost.isFinite())
        assertTrue(breakdown.depreciationCost.isFinite())
        assertTrue(breakdown.laborCost.isFinite())
        assertTrue(breakdown.extrasCost.isFinite())
        assertTrue(breakdown.baseProductionCost.isFinite())
        assertTrue(breakdown.platformFeeCost.isFinite())
        assertTrue(breakdown.suggestedUnitPrice.isFinite())
        assertTrue(breakdown.netProfitPerUnit.isFinite())
        assertTrue(breakdown.effectiveMarginPercent.isFinite())
        assertTrue(breakdown.netProfitPerUnit >= 0.0)
        assertEquals(5, breakdown.batchMatrix.size)
        breakdown.batchMatrix.forEach { row ->
            assertTrue(row.unitPrice.isFinite())
            assertTrue(row.totalPrice.isFinite())
            assertTrue(row.totalNetProfit.isFinite())
        }
    }

    @Test
    fun offlineFilamentAdvisorEngine_evaluatesFreeHobbyModeAndResinGuidance() {
        val freeBreakdown =
            PrintCostEngine.calculate(
                PrintCostInput(
                    allocations =
                    listOf(
                        SpoolAllocation(
                            spoolName = "PLA",
                            material = FilamentMaterial.PLA,
                            gramsUsed = 80.0,
                            costPerKg = 25.0,
                        ),
                    ),
                    printDurationHours = 2.0,
                    failureBufferPercent = 10.0,
                    commercialMode = false,
                ),
            )
        val freeAdvice =
            OfflineFilamentAdvisorEngine.analyze(
                AiAdvisorRequest(
                    jobName = "Hobby Bracket",
                    breakdown = freeBreakdown,
                    commercialMode = false,
                    spools = emptyList(),
                    selectedMaterial = FilamentMaterial.PLA,
                ),
                engineLabel = "Custom Offline Label",
            )
        assertTrue(freeAdvice.marginVerdict.contains("At-cost hobby mode"))
        assertTrue(freeAdvice.recommendations.any { it.contains("Quote ratios look balanced") })
        assertTrue(freeAdvice.materialSwapTip.contains("PETG"))
        assertEquals("Custom Offline Label", freeAdvice.engineLabel)

        val resinAdvice =
            OfflineFilamentAdvisorEngine.analyze(
                AiAdvisorRequest(
                    jobName = "Miniature Bust",
                    breakdown = freeBreakdown,
                    commercialMode = true,
                    spools = emptyList(),
                    selectedMaterial = FilamentMaterial.RESIN,
                ),
            )
        assertTrue(resinAdvice.dryingGuidance.contains("UV-shielded"))
        assertTrue(resinAdvice.materialSwapTip.contains("Hollow large models"))
    }

    @Test
    fun offlineFilamentAdvisorEngine_flagsThinMarginLowSpoolsAndHumidity() {
        val lowHumidSpool =
            FilamentSpool(
                id = 1L,
                brand = "Polymaker",
                name = "PolyLite PETG",
                material = FilamentMaterial.PETG,
                colorName = "Teal",
                colorHex = 0xFF0D9488,
                remainingGrams = 150.0,
                storageHumidityPct = 44,
            )
        val thinCommercial =
            PrintCostEngine.calculate(
                PrintCostInput(
                    allocations =
                    listOf(
                        SpoolAllocation(
                            spoolName = "Polymaker Teal",
                            material = FilamentMaterial.PETG,
                            gramsUsed = 200.0,
                            costPerKg = 25.0,
                        ),
                    ),
                    printDurationHours = 3.0,
                    failureBufferPercent = 2.0,
                    commercialMode = true,
                    marketplaceFeePercent = 10.0,
                    profitMarginPercent = 12.0,
                ),
            )
        val thinAdvice =
            OfflineFilamentAdvisorEngine.analyze(
                AiAdvisorRequest(
                    jobName = "Heavy Outdoor Housing",
                    breakdown = thinCommercial,
                    commercialMode = true,
                    spools = listOf(lowHumidSpool),
                    selectedMaterial = FilamentMaterial.NYLON,
                    userPrompt = "Outdoor UV exposure",
                ),
            )
        assertTrue(thinAdvice.headline.contains("Nylon (PA)"))
        assertTrue(thinAdvice.marginVerdict.startsWith("Thin margin"))
        assertTrue(thinAdvice.recommendations.any { it.contains("failure buffer") })
        assertTrue(thinAdvice.recommendations.any { it.contains("Heavy print") })
        assertTrue(thinAdvice.recommendations.any { it.contains("Low-filament alert") })
        assertTrue(thinAdvice.recommendations.any { it.contains("exceed safe humidity") })
        assertTrue(thinAdvice.recommendations.any { it.contains("Outdoor UV exposure") })
        assertTrue(thinAdvice.dryingGuidance.contains("80 C for 8h"))
        assertTrue(thinAdvice.materialSwapTip.contains("active drybox"))
    }
}
