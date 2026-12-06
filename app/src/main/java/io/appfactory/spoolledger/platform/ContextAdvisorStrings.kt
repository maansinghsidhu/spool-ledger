package io.appfactory.spoolledger.platform

import android.content.Context
import androidx.annotation.StringRes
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
        val resId = key.stringRes()
        return if (args.isEmpty()) ctx.getString(resId) else ctx.getString(resId, *args)
    }

    @StringRes
    private fun AdvisorTextKey.stringRes(): Int =
        when (this) {
            AdvisorTextKey.HEADLINE -> R.string.advisor_headline_format
            AdvisorTextKey.MARGIN_HOBBY -> R.string.advisor_margin_hobby
            AdvisorTextKey.MARGIN_THIN -> R.string.advisor_margin_thin
            AdvisorTextKey.MARGIN_MODERATE -> R.string.advisor_margin_moderate
            AdvisorTextKey.MARGIN_STRONG -> R.string.advisor_margin_strong
            AdvisorTextKey.REC_FAILURE_BUFFER -> R.string.advisor_rec_failure_buffer
            AdvisorTextKey.REC_HEAVY_PRINT -> R.string.advisor_rec_heavy_print
            AdvisorTextKey.REC_LOW_SPOOLS -> R.string.advisor_rec_low_spools
            AdvisorTextKey.REC_HUMID_SPOOLS -> R.string.advisor_rec_humid_spools
            AdvisorTextKey.REC_USER_PROMPT -> R.string.advisor_rec_user_prompt
            AdvisorTextKey.REC_BALANCED -> R.string.advisor_rec_balanced
            AdvisorTextKey.DRYING_RESIN -> R.string.advisor_drying_resin
            AdvisorTextKey.DRYING_FDM -> R.string.advisor_drying_fdm
            AdvisorTextKey.SWAP_PLA -> R.string.advisor_swap_pla
            AdvisorTextKey.SWAP_PETG -> R.string.advisor_swap_petg
            AdvisorTextKey.SWAP_ABS -> R.string.advisor_swap_abs
            AdvisorTextKey.SWAP_TPU -> R.string.advisor_swap_tpu
            AdvisorTextKey.SWAP_ASA -> R.string.advisor_swap_asa
            AdvisorTextKey.SWAP_NYLON -> R.string.advisor_swap_nylon
            AdvisorTextKey.SWAP_RESIN -> R.string.advisor_swap_resin
        }
}
