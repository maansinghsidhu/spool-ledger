package io.appfactory.spoolledger.platform

import android.content.Context
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.domain.AdvisorStrings
import io.appfactory.spoolledger.domain.FilamentMaterial

internal class ContextAdvisorStrings(
    private val baseContext: Context,
) : AdvisorStrings {
    private val ctx: Context
        get() = AppLocaleManager.wrapContext(baseContext)

    override fun materialName(material: FilamentMaterial): String = ctx.getString(material.displayNameRes)

    override fun headline(
        jobName: String,
        materialName: String,
    ): String = ctx.getString(R.string.advisor_headline_format, jobName, materialName)

    override fun marginHobby(baseCost: String): String =
        ctx.getString(R.string.advisor_margin_hobby, baseCost)

    override fun marginThin(marginPercent: String): String =
        ctx.getString(R.string.advisor_margin_thin, marginPercent)

    override fun marginModerate(
        marginPercent: String,
        netProfit: String,
    ): String = ctx.getString(R.string.advisor_margin_moderate, marginPercent, netProfit)

    override fun marginStrong(
        marginPercent: String,
        netProfit: String,
    ): String = ctx.getString(R.string.advisor_margin_strong, marginPercent, netProfit)

    override fun recFailureBuffer(): String = ctx.getString(R.string.advisor_rec_failure_buffer)

    override fun recHeavyPrint(grams: Int): String =
        ctx.getString(R.string.advisor_rec_heavy_print, grams)

    override fun recLowSpools(names: String): String =
        ctx.getString(R.string.advisor_rec_low_spools, names)

    override fun recHumidSpools(count: Int): String =
        ctx.getString(R.string.advisor_rec_humid_spools, count)

    override fun recUserPrompt(prompt: String): String =
        ctx.getString(R.string.advisor_rec_user_prompt, prompt)

    override fun recBalanced(): String = ctx.getString(R.string.advisor_rec_balanced)

    override fun dryingResin(): String = ctx.getString(R.string.advisor_drying_resin)

    override fun dryingFdm(
        materialName: String,
        tempC: Int,
        hours: Int,
        maxHumidityPct: Int,
    ): String = ctx.getString(R.string.advisor_drying_fdm, materialName, tempC, hours, maxHumidityPct)

    override fun swapTip(material: FilamentMaterial): String =
        ctx.getString(
            when (material) {
                FilamentMaterial.PLA -> R.string.advisor_swap_pla
                FilamentMaterial.PETG -> R.string.advisor_swap_petg
                FilamentMaterial.ABS -> R.string.advisor_swap_abs
                FilamentMaterial.TPU -> R.string.advisor_swap_tpu
                FilamentMaterial.ASA -> R.string.advisor_swap_asa
                FilamentMaterial.NYLON -> R.string.advisor_swap_nylon
                FilamentMaterial.RESIN -> R.string.advisor_swap_resin
            },
        )
}
