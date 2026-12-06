package io.appfactory.spoolledger.platform

import android.content.Context
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.domain.AdvisorStringResolver
import io.appfactory.spoolledger.domain.AdvisorTextKey
import io.appfactory.spoolledger.domain.FilamentMaterial

internal class ContextAdvisorStrings(
    private val baseContext: Context,
) : AdvisorStringResolver {
    private val ctx: Context
        get() = AppLocaleManager.wrapContext(baseContext)

    override fun materialName(material: FilamentMaterial): String = ctx.getString(material.displayNameRes)

    @Suppress("SpreadOperator")
    override fun format(
        key: AdvisorTextKey,
        vararg args: Any,
    ): String {
        val resId = RES_BY_KEY.getValue(key)
        return if (args.isEmpty()) ctx.getString(resId) else ctx.getString(resId, *args)
    }

    private companion object {
        val RES_BY_KEY: Map<AdvisorTextKey, Int> =
            mapOf(
                AdvisorTextKey.HEADLINE to R.string.advisor_headline_format,
                AdvisorTextKey.MARGIN_HOBBY to R.string.advisor_margin_hobby,
                AdvisorTextKey.MARGIN_THIN to R.string.advisor_margin_thin,
                AdvisorTextKey.MARGIN_MODERATE to R.string.advisor_margin_moderate,
                AdvisorTextKey.MARGIN_STRONG to R.string.advisor_margin_strong,
                AdvisorTextKey.REC_FAILURE_BUFFER to R.string.advisor_rec_failure_buffer,
                AdvisorTextKey.REC_HEAVY_PRINT to R.string.advisor_rec_heavy_print,
                AdvisorTextKey.REC_LOW_SPOOLS to R.string.advisor_rec_low_spools,
                AdvisorTextKey.REC_HUMID_SPOOLS to R.string.advisor_rec_humid_spools,
                AdvisorTextKey.REC_USER_PROMPT to R.string.advisor_rec_user_prompt,
                AdvisorTextKey.REC_BALANCED to R.string.advisor_rec_balanced,
                AdvisorTextKey.DRYING_RESIN to R.string.advisor_drying_resin,
                AdvisorTextKey.DRYING_FDM to R.string.advisor_drying_fdm,
                AdvisorTextKey.SWAP_PLA to R.string.advisor_swap_pla,
                AdvisorTextKey.SWAP_PETG to R.string.advisor_swap_petg,
                AdvisorTextKey.SWAP_ABS to R.string.advisor_swap_abs,
                AdvisorTextKey.SWAP_TPU to R.string.advisor_swap_tpu,
                AdvisorTextKey.SWAP_ASA to R.string.advisor_swap_asa,
                AdvisorTextKey.SWAP_NYLON to R.string.advisor_swap_nylon,
                AdvisorTextKey.SWAP_RESIN to R.string.advisor_swap_resin,
            )
    }
}
