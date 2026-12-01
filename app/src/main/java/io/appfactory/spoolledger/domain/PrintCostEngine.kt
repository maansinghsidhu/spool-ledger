package io.appfactory.spoolledger.domain

import kotlin.math.max
import kotlin.math.round

data class SpoolAllocation(
    val spoolId: Long = 0L,
    val spoolName: String,
    val material: FilamentMaterial,
    val gramsUsed: Double,
    val costPerKg: Double,
)

data class PrintCostInput(
    val jobName: String = "Untitled Print",
    val allocations: List<SpoolAllocation>,
    val printDurationHours: Double,
    val printerWatts: Double = 180.0,
    val electricityRatePerKwh: Double = 0.16,
    val failureBufferPercent: Double = 10.0,
    val commercialMode: Boolean = false,
    val printerDepreciationPerHour: Double = 0.45,
    val laborMinutes: Double = 15.0,
    val laborHourlyRate: Double = 24.0,
    val hardwareInsertsCost: Double = 0.0,
    val packagingCost: Double = 0.0,
    val marketplaceFeePercent: Double = 10.0,
    val profitMarginPercent: Double = 35.0,
    val batchQuantity: Int = 1,
)

data class BatchTierRow(
    val quantity: Int,
    val discountPercent: Int,
    val unitPrice: Double,
    val totalPrice: Double,
    val totalNetProfit: Double,
)

data class PrintCostBreakdown(
    val totalGrams: Double,
    val materialCost: Double,
    val electricityKwh: Double,
    val electricityCost: Double,
    val failureAllowanceCost: Double,
    val depreciationCost: Double,
    val laborCost: Double,
    val extrasCost: Double,
    val baseProductionCost: Double,
    val platformFeeCost: Double,
    val suggestedUnitPrice: Double,
    val netProfitPerUnit: Double,
    val effectiveMarginPercent: Double,
    val batchMatrix: List<BatchTierRow>,
)

/**
 * Pure-Kotlin 3D print true cost & commercial quote solver.
 * Free mode computes filament + electricity + failure buffer; Pro commercial mode adds printer
 * depreciation, post-processing labor, hardware/packaging, marketplace fee gross-up, margin & batch tiers.
 */
object PrintCostEngine {
    private val batchTiers = listOf(1 to 0, 5 to 8, 10 to 15, 25 to 22, 50 to 28)

    private fun finiteNonNeg(value: Double): Double = if (value.isFinite()) max(0.0, value) else 0.0

    private fun finiteCoerce(
        value: Double,
        minVal: Double,
        maxVal: Double,
    ): Double = if (value.isFinite()) value.coerceIn(minVal, maxVal) else minVal

    fun calculate(input: PrintCostInput): PrintCostBreakdown {
        val totalGrams = input.allocations.sumOf { finiteNonNeg(it.gramsUsed) }
        val materialCost =
            input.allocations.sumOf { alloc ->
                (finiteNonNeg(alloc.gramsUsed) / 1000.0) * finiteNonNeg(alloc.costPerKg)
            }
        val safeHours = finiteNonNeg(input.printDurationHours)
        val safeWatts = finiteNonNeg(input.printerWatts)
        val electricityKwh = (safeWatts * safeHours) / 1000.0
        val electricityCost = electricityKwh * finiteNonNeg(input.electricityRatePerKwh)

        val failureRatio = finiteCoerce(input.failureBufferPercent, 0.0, 100.0) / 100.0
        val failureAllowanceCost = (materialCost + electricityCost) * failureRatio

        val depreciationCost =
            if (input.commercialMode) safeHours * finiteNonNeg(input.printerDepreciationPerHour) else 0.0
        val laborCost =
            if (input.commercialMode) {
                (finiteNonNeg(input.laborMinutes) / 60.0) * finiteNonNeg(input.laborHourlyRate)
            } else {
                0.0
            }
        val extrasCost =
            if (input.commercialMode) {
                finiteNonNeg(input.hardwareInsertsCost) + finiteNonNeg(input.packagingCost)
            } else {
                0.0
            }

        val baseProductionCost =
            materialCost + electricityCost + failureAllowanceCost + depreciationCost + laborCost + extrasCost

        val marginRatio =
            if (input.commercialMode) finiteCoerce(input.profitMarginPercent, 0.0, 90.0) / 100.0 else 0.0
        val feeRatio =
            if (input.commercialMode) finiteCoerce(input.marketplaceFeePercent, 0.0, 45.0) / 100.0 else 0.0

        val denominator = (1.0 - feeRatio - marginRatio).coerceAtLeast(0.08)
        val suggestedUnitPrice =
            if (input.commercialMode) {
                baseProductionCost / denominator
            } else {
                baseProductionCost
            }
        val platformFeeCost = if (input.commercialMode) suggestedUnitPrice * feeRatio else 0.0
        val netProfitPerUnit = max(0.0, suggestedUnitPrice - baseProductionCost - platformFeeCost)
        val effectiveMarginPercent =
            if (suggestedUnitPrice > 0.0) (netProfitPerUnit / suggestedUnitPrice) * 100.0 else 0.0

        val batchMatrix =
            if (input.commercialMode) {
                batchTiers.map { (qty, discountPct) ->
                    val discountedUnit = suggestedUnitPrice * (1.0 - discountPct / 100.0)
                    val tierFee = discountedUnit * feeRatio
                    val tierProfitPerUnit = discountedUnit - baseProductionCost - tierFee
                    BatchTierRow(
                        quantity = qty,
                        discountPercent = discountPct,
                        unitPrice = round2(discountedUnit),
                        totalPrice = round2(discountedUnit * qty),
                        totalNetProfit = round2(tierProfitPerUnit * qty),
                    )
                }
            } else {
                emptyList()
            }

        return PrintCostBreakdown(
            totalGrams = round2(totalGrams),
            materialCost = round2(materialCost),
            electricityKwh = round3(electricityKwh),
            electricityCost = round2(electricityCost),
            failureAllowanceCost = round2(failureAllowanceCost),
            depreciationCost = round2(depreciationCost),
            laborCost = round2(laborCost),
            extrasCost = round2(extrasCost),
            baseProductionCost = round2(baseProductionCost),
            platformFeeCost = round2(platformFeeCost),
            suggestedUnitPrice = round2(suggestedUnitPrice),
            netProfitPerUnit = round2(netProfitPerUnit),
            effectiveMarginPercent = round1(effectiveMarginPercent),
            batchMatrix = batchMatrix,
        )
    }

    private fun round1(value: Double): Double = round(value * 10.0) / 10.0

    private fun round2(value: Double): Double = round(value * 100.0) / 100.0

    private fun round3(value: Double): Double = round(value * 1000.0) / 1000.0
}
