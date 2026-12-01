package io.appfactory.spoolledger.domain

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

/**
 * Deterministic offline Smart Heuristic Engine for 3D print pricing, margin sanity checks,
 * hygroscopic drying protocols, and filament swap guidance.
 */
object OfflineFilamentAdvisorEngine {
    fun analyze(
        request: AiAdvisorRequest,
        engineLabel: String = "Offline Smart Heuristic Engine",
    ): AiAdvisorResponse {
        val b = request.breakdown
        val mat = request.selectedMaterial
        val marginVerdict = evaluateMargin(request.commercialMode, b)
        val recommendations = buildRecommendations(request, b)
        val dryingGuidance =
            if (mat == FilamentMaterial.RESIN) {
                "Resin: store UV-shielded at 20-25 C, mix gently before pouring, and post-cure per spec."
            } else {
                "${mat.displayName}: dry at ${mat.dryingTempC} C for ${mat.dryingHours}h; " +
                    "store below ${mat.maxSafeHumidityPct}% RH with fresh silica desiccant."
            }
        return AiAdvisorResponse(
            headline = "${request.jobName} — ${mat.displayName} Pricing & Filament Audit",
            marginVerdict = marginVerdict,
            recommendations = recommendations,
            dryingGuidance = dryingGuidance,
            materialSwapTip = buildMaterialSwapTip(mat),
            engineLabel = engineLabel,
        )
    }

    private fun evaluateMargin(
        commercialMode: Boolean,
        b: PrintCostBreakdown,
    ): String =
        when {
            !commercialMode ->
                "At-cost hobby mode (\$${fmt(b.baseProductionCost)} base cost). " +
                    "Enable Commercial Quote mode to protect margin & marketplace fees."
            b.effectiveMarginPercent < 20.0 ->
                "Thin margin (${b.effectiveMarginPercent}%). Raise target margin to 35-45% " +
                    "to absorb failed prints and nozzle wear."
            b.effectiveMarginPercent < 35.0 ->
                "Moderate margin (${b.effectiveMarginPercent}%, \$${fmt(b.netProfitPerUnit)}/unit). " +
                    "Healthy for repeat B2B batches."
            else ->
                "Strong commercial margin (${b.effectiveMarginPercent}%, \$${fmt(b.netProfitPerUnit)}/unit). " +
                    "Price comfortably covers depreciation and platform fees."
        }

    private fun buildRecommendations(
        request: AiAdvisorRequest,
        b: PrintCostBreakdown,
    ): List<String> =
        buildList {
            if (b.failureAllowanceCost < b.materialCost * 0.08) {
                add("Bump failure buffer to at least 10-12% for overnight or tall prints.")
            }
            if (b.totalGrams > 150.0) {
                add("Heavy print (${b.totalGrams.toInt()} g): verify spool remaining weight before starting.")
            }
            val lowSpools = request.spools.filter { it.isLow }
            if (lowSpools.isNotEmpty()) {
                val names = lowSpools.take(2).joinToString(", ") { "${it.brand} ${it.colorName}" }
                add("Low-filament alert (<200 g) on: $names. Queue a reorder or enable filament-runout sensor.")
            }
            val humidSpools =
                request.spools.filter { it.storageHumidityPct > it.material.maxSafeHumidityPct }
            if (humidSpools.isNotEmpty()) {
                add(
                    "${humidSpools.size} spool(s) exceed safe humidity — dry before customer prints " +
                        "to avoid stringing and weak layer adhesion.",
                )
            }
            if (request.userPrompt.isNotBlank()) {
                add("Prompt note considered: \"${request.userPrompt.take(70)}\" — prioritize consistent wall count.")
            }
            if (isEmpty()) {
                add("Quote ratios look balanced. Lock in batch pricing for 5+ unit orders to improve bed utilization.")
            }
        }

    private fun buildMaterialSwapTip(mat: FilamentMaterial): String =
        when (mat) {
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

    private fun fmt(value: Double): String = String.format(java.util.Locale.US, "%.2f", value)
}
