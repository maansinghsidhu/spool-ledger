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

enum class AdvisorTextKey {
    HEADLINE,
    MARGIN_HOBBY,
    MARGIN_THIN,
    MARGIN_MODERATE,
    MARGIN_STRONG,
    REC_FAILURE_BUFFER,
    REC_HEAVY_PRINT,
    REC_LOW_SPOOLS,
    REC_HUMID_SPOOLS,
    REC_USER_PROMPT,
    REC_BALANCED,
    DRYING_RESIN,
    DRYING_FDM,
    SWAP_PLA,
    SWAP_PETG,
    SWAP_ABS,
    SWAP_TPU,
    SWAP_ASA,
    SWAP_NYLON,
    SWAP_RESIN,
    ;

    companion object {
        fun forSwapTip(material: FilamentMaterial): AdvisorTextKey =
            when (material) {
                FilamentMaterial.PLA -> SWAP_PLA
                FilamentMaterial.PETG -> SWAP_PETG
                FilamentMaterial.ABS -> SWAP_ABS
                FilamentMaterial.TPU -> SWAP_TPU
                FilamentMaterial.ASA -> SWAP_ASA
                FilamentMaterial.NYLON -> SWAP_NYLON
                FilamentMaterial.RESIN -> SWAP_RESIN
            }
    }
}

interface AdvisorStringResolver {
    fun materialName(material: FilamentMaterial): String

    fun format(
        key: AdvisorTextKey,
        vararg args: Any,
    ): String
}

object EnglishAdvisorStrings : AdvisorStringResolver {
    override fun materialName(material: FilamentMaterial): String = material.displayName

    @Suppress("SpreadOperator")
    override fun format(
        key: AdvisorTextKey,
        vararg args: Any,
    ): String {
        val template =
            when (key) {
                AdvisorTextKey.HEADLINE -> "%1\$s — %2\$s Pricing & Filament Audit"
                AdvisorTextKey.MARGIN_HOBBY ->
                    "At-cost hobby mode ($%1\$s base cost). " +
                        "Enable Commercial Quote mode to protect margin & marketplace fees."
                AdvisorTextKey.MARGIN_THIN ->
                    "Thin margin (%1\$s%%). Raise target margin to 35-45%% " +
                        "to absorb failed prints and nozzle wear."
                AdvisorTextKey.MARGIN_MODERATE ->
                    "Moderate margin (%1\$s%%, $%2\$s/unit). Healthy for repeat B2B batches."
                AdvisorTextKey.MARGIN_STRONG ->
                    "Strong commercial margin (%1\$s%%, $%2\$s/unit). " +
                        "Price comfortably covers depreciation and platform fees."
                AdvisorTextKey.REC_FAILURE_BUFFER ->
                    "Bump failure buffer to at least 10-12% for overnight or tall prints."
                AdvisorTextKey.REC_HEAVY_PRINT ->
                    "Heavy print (%1\$d g): verify spool remaining weight before starting."
                AdvisorTextKey.REC_LOW_SPOOLS ->
                    "Low-filament alert (<200 g) on: %1\$s. Queue a reorder or enable filament-runout sensor."
                AdvisorTextKey.REC_HUMID_SPOOLS ->
                    "%1\$d spool(s) exceed safe humidity — dry before customer prints " +
                        "to avoid stringing and weak layer adhesion."
                AdvisorTextKey.REC_USER_PROMPT ->
                    "Prompt note considered: \"%1\$s\" — prioritize consistent wall count."
                AdvisorTextKey.REC_BALANCED ->
                    "Quote ratios look balanced. Lock in batch pricing for 5+ unit orders to improve bed utilization."
                AdvisorTextKey.DRYING_RESIN ->
                    "Resin: store UV-shielded at 20-25 C, mix gently before pouring, and post-cure per spec."
                AdvisorTextKey.DRYING_FDM ->
                    "%1\$s: dry at %2\$d C for %3\$dh; store below %4\$d%% RH with fresh silica desiccant."
                AdvisorTextKey.SWAP_PLA ->
                    "Need heat/UV resistance (>55 C)? Swap PLA -> PETG (+6% cost) or ASA for outdoor parts."
                AdvisorTextKey.SWAP_PETG ->
                    "For stiffer cosmetic brackets with less stringing, PLA+ prints 20% faster; " +
                        "for UV outdoor durability, step up to ASA."
                AdvisorTextKey.SWAP_ABS ->
                    "ASA offers nearly identical strength to ABS with superior UV resistance and lower odor."
                AdvisorTextKey.SWAP_TPU ->
                    "Print slowly (25-35 mm/s) on direct-drive; dry at 55 C for 6h right before printing."
                AdvisorTextKey.SWAP_ASA ->
                    "Enclosure at 45-55 C prevents warping; consider PETG if indoor-only to save warm-up power."
                AdvisorTextKey.SWAP_NYLON ->
                    "Print directly from an active drybox (<20% RH); CF-PETG is a lower-warp alternative."
                AdvisorTextKey.SWAP_RESIN ->
                    "Hollow large models with 2.5 mm drain holes to cut resin cost by 35-50%."
            }
        return if (args.isEmpty()) template else String.format(Locale.US, template, *args)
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
        strings: AdvisorStringResolver = EnglishAdvisorStrings,
    ): AiAdvisorResponse {
        val b = request.breakdown
        val mat = request.selectedMaterial
        val matName = strings.materialName(mat)
        val marginVerdict = evaluateMargin(request.commercialMode, b, strings)
        val recommendations = buildRecommendations(request, b, strings)
        val dryingGuidance =
            if (mat == FilamentMaterial.RESIN) {
                strings.format(AdvisorTextKey.DRYING_RESIN)
            } else {
                strings.format(
                    AdvisorTextKey.DRYING_FDM,
                    matName,
                    mat.dryingTempC,
                    mat.dryingHours,
                    mat.maxSafeHumidityPct,
                )
            }
        return AiAdvisorResponse(
            headline = strings.format(AdvisorTextKey.HEADLINE, request.jobName, matName),
            marginVerdict = marginVerdict,
            recommendations = recommendations,
            dryingGuidance = dryingGuidance,
            materialSwapTip = strings.format(AdvisorTextKey.forSwapTip(mat)),
            engineLabel = engineLabel,
        )
    }

    private fun evaluateMargin(
        commercialMode: Boolean,
        b: PrintCostBreakdown,
        strings: AdvisorStringResolver,
    ): String =
        when {
            !commercialMode -> strings.format(AdvisorTextKey.MARGIN_HOBBY, fmt(b.baseProductionCost))
            b.effectiveMarginPercent < 20.0 ->
                strings.format(AdvisorTextKey.MARGIN_THIN, b.effectiveMarginPercent.toString())
            b.effectiveMarginPercent < 35.0 ->
                strings.format(
                    AdvisorTextKey.MARGIN_MODERATE,
                    b.effectiveMarginPercent.toString(),
                    fmt(b.netProfitPerUnit),
                )
            else ->
                strings.format(
                    AdvisorTextKey.MARGIN_STRONG,
                    b.effectiveMarginPercent.toString(),
                    fmt(b.netProfitPerUnit),
                )
        }

    private fun buildRecommendations(
        request: AiAdvisorRequest,
        b: PrintCostBreakdown,
        strings: AdvisorStringResolver,
    ): List<String> =
        buildList {
            if (b.failureAllowanceCost < b.materialCost * 0.08) {
                add(strings.format(AdvisorTextKey.REC_FAILURE_BUFFER))
            }
            if (b.totalGrams > 150.0) {
                add(strings.format(AdvisorTextKey.REC_HEAVY_PRINT, b.totalGrams.toInt()))
            }
            val lowSpools = request.spools.filter { it.isLow }
            if (lowSpools.isNotEmpty()) {
                val names = lowSpools.take(2).joinToString(", ") { "${it.brand} ${it.colorName}" }
                add(strings.format(AdvisorTextKey.REC_LOW_SPOOLS, names))
            }
            val humidSpools =
                request.spools.filter { it.storageHumidityPct > it.material.maxSafeHumidityPct }
            if (humidSpools.isNotEmpty()) {
                add(strings.format(AdvisorTextKey.REC_HUMID_SPOOLS, humidSpools.size))
            }
            if (request.userPrompt.isNotBlank()) {
                add(strings.format(AdvisorTextKey.REC_USER_PROMPT, request.userPrompt.take(70)))
            }
            if (isEmpty()) {
                add(strings.format(AdvisorTextKey.REC_BALANCED))
            }
        }

    private fun fmt(value: Double): String = String.format(Locale.US, "%.2f", value)
}
