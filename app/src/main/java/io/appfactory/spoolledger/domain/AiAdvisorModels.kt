package io.appfactory.spoolledger.domain

import java.util.Locale

data class AiAdvisorRequest(
    val jobName: String,
    val breakdown: PrintCostBreakdown,
    val commercialMode: Boolean,
    val spools: List<FilamentSpool>,
    val selectedMaterial: FilamentMaterial,
    val userPrompt: String = "",
)

data class AiAdvisorResponse(
    val headline: String,
    val marginVerdict: String,
    val recommendations: List<String>,
    val dryingGuidance: String,
    val materialSwapTip: String,
    val engineLabel: String,
)

/**
 * Contract for the Pro-tier AI Print-Pricing & Filament Advisor.
 * - `src/play/` uses Firebase AI Logic (Gemini) with automatic offline fallback when unprovisioned.
 * - `src/foss/` runs the 100% offline deterministic Smart Heuristic Engine with zero network/GMS deps.
 */
interface AiAdvisorRepository {
    val engineDescription: String

    suspend fun analyzeQuoteAndSpools(request: AiAdvisorRequest): Result<AiAdvisorResponse>
}

interface AdvisorStrings {
    fun materialName(material: FilamentMaterial): String

    fun headline(
        jobName: String,
        materialName: String,
    ): String

    fun marginHobby(baseCost: String): String

    fun marginThin(marginPercent: String): String

    fun marginModerate(
        marginPercent: String,
        netProfit: String,
    ): String

    fun marginStrong(
        marginPercent: String,
        netProfit: String,
    ): String

    fun recFailureBuffer(): String

    fun recHeavyPrint(grams: Int): String

    fun recLowSpools(names: String): String

    fun recHumidSpools(count: Int): String

    fun recUserPrompt(prompt: String): String

    fun recBalanced(): String

    fun dryingResin(): String

    fun dryingFdm(
        materialName: String,
        tempC: Int,
        hours: Int,
        maxHumidityPct: Int,
    ): String

    fun swapTip(material: FilamentMaterial): String
}

object EnglishAdvisorStrings : AdvisorStrings {
    override fun materialName(material: FilamentMaterial): String = material.displayName

    override fun headline(
        jobName: String,
        materialName: String,
    ): String = "$jobName — $materialName Pricing & Filament Audit"

    override fun marginHobby(baseCost: String): String =
        "At-cost hobby mode (\$$baseCost base cost). " +
            "Enable Commercial Quote mode to protect margin & marketplace fees."

    override fun marginThin(marginPercent: String): String =
        "Thin margin ($marginPercent%). Raise target margin to 35-45% " +
            "to absorb failed prints and nozzle wear."

    override fun marginModerate(
        marginPercent: String,
        netProfit: String,
    ): String =
        "Moderate margin ($marginPercent%, \$$netProfit/unit). " +
            "Healthy for repeat B2B batches."

    override fun marginStrong(
        marginPercent: String,
        netProfit: String,
    ): String =
        "Strong commercial margin ($marginPercent%, \$$netProfit/unit). " +
            "Price comfortably covers depreciation and platform fees."

    override fun recFailureBuffer(): String =
        "Bump failure buffer to at least 10-12% for overnight or tall prints."

    override fun recHeavyPrint(grams: Int): String =
        "Heavy print ($grams g): verify spool remaining weight before starting."

    override fun recLowSpools(names: String): String =
        "Low-filament alert (<200 g) on: $names. Queue a reorder or enable filament-runout sensor."

    override fun recHumidSpools(count: Int): String =
        "$count spool(s) exceed safe humidity — dry before customer prints " +
            "to avoid stringing and weak layer adhesion."

    override fun recUserPrompt(prompt: String): String =
        "Prompt note considered: \"$prompt\" — prioritize consistent wall count."

    override fun recBalanced(): String =
        "Quote ratios look balanced. Lock in batch pricing for 5+ unit orders to improve bed utilization."

    override fun dryingResin(): String =
        "Resin: store UV-shielded at 20-25 C, mix gently before pouring, and post-cure per spec."

    override fun dryingFdm(
        materialName: String,
        tempC: Int,
        hours: Int,
        maxHumidityPct: Int,
    ): String =
        "$materialName: dry at $tempC C for ${hours}h; " +
            "store below $maxHumidityPct% RH with fresh silica desiccant."

    override fun swapTip(material: FilamentMaterial): String =
        when (material) {
            FilamentMaterial.PLA ->
                "Need heat/UV resistance (>55 C)? Swap PLA -> PETG (+6% cost) or ASA for outdoor parts."
            FilamentMaterial.PETG ->
                "For stiffer cosmetic brackets with less stringing, PLA+ prints 20% faster; " +
                    "for UV outdoor durability, step up to ASA."
            FilamentMaterial.ABS ->
                "ASA offers nearly identical strength to ABS with superior UV resistance and lower odor."
            FilamentMaterial.TPU ->
                "Print slowly (25-35 mm/s) on direct-drive; dry at 55 C for 6h right before printing."
            FilamentMaterial.ASA ->
                "Enclosure at 45-55 C prevents warping; consider PETG if indoor-only to save warm-up power."
            FilamentMaterial.NYLON ->
                "Print directly from an active drybox (<20% RH); CF-PETG is a lower-warp alternative."
            FilamentMaterial.RESIN ->
                "Hollow large models with 2.5 mm drain holes to cut resin cost by 35-50%."
        }
}

/**
 * Deterministic offline Smart Heuristic Engine for 3D print pricing, margin sanity checks,
 * hygroscopic drying protocols, and filament swap guidance.
 */
object OfflineFilamentAdvisorEngine {
    fun analyze(
        request: AiAdvisorRequest,
        engineLabel: String = "Offline Smart Heuristic Engine",
        strings: AdvisorStrings = EnglishAdvisorStrings,
    ): AiAdvisorResponse {
        val b = request.breakdown
        val mat = request.selectedMaterial
        val matName = strings.materialName(mat)
        val marginVerdict = evaluateMargin(request.commercialMode, b, strings)
        val recommendations = buildRecommendations(request, b, strings)
        val dryingGuidance =
            if (mat == FilamentMaterial.RESIN) {
                strings.dryingResin()
            } else {
                strings.dryingFdm(matName, mat.dryingTempC, mat.dryingHours, mat.maxSafeHumidityPct)
            }
        return AiAdvisorResponse(
            headline = strings.headline(request.jobName, matName),
            marginVerdict = marginVerdict,
            recommendations = recommendations,
            dryingGuidance = dryingGuidance,
            materialSwapTip = strings.swapTip(mat),
            engineLabel = engineLabel,
        )
    }

    private fun evaluateMargin(
        commercialMode: Boolean,
        b: PrintCostBreakdown,
        strings: AdvisorStrings,
    ): String =
        when {
            !commercialMode -> strings.marginHobby(fmt(b.baseProductionCost))
            b.effectiveMarginPercent < 20.0 -> strings.marginThin(b.effectiveMarginPercent.toString())
            b.effectiveMarginPercent < 35.0 ->
                strings.marginModerate(b.effectiveMarginPercent.toString(), fmt(b.netProfitPerUnit))
            else -> strings.marginStrong(b.effectiveMarginPercent.toString(), fmt(b.netProfitPerUnit))
        }

    private fun buildRecommendations(
        request: AiAdvisorRequest,
        b: PrintCostBreakdown,
        strings: AdvisorStrings,
    ): List<String> =
        buildList {
            if (b.failureAllowanceCost < b.materialCost * 0.08) {
                add(strings.recFailureBuffer())
            }
            if (b.totalGrams > 150.0) {
                add(strings.recHeavyPrint(b.totalGrams.toInt()))
            }
            val lowSpools = request.spools.filter { it.isLow }
            if (lowSpools.isNotEmpty()) {
                val names = lowSpools.take(2).joinToString(", ") { "${it.brand} ${it.colorName}" }
                add(strings.recLowSpools(names))
            }
            val humidSpools =
                request.spools.filter { it.storageHumidityPct > it.material.maxSafeHumidityPct }
            if (humidSpools.isNotEmpty()) {
                add(strings.recHumidSpools(humidSpools.size))
            }
            if (request.userPrompt.isNotBlank()) {
                add(strings.recUserPrompt(request.userPrompt.take(70)))
            }
            if (isEmpty()) {
                add(strings.recBalanced())
            }
        }

    private fun fmt(value: Double): String = String.format(Locale.US, "%.2f", value)
}
