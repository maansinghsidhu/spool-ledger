package io.appfactory.spoolledger.platform

import android.app.Activity
import androidx.annotation.StringRes
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.ui.components.TestTags
import kotlinx.coroutines.flow.StateFlow

enum class AppTier {
    FREE,
    PRO,
}

enum class EntitlementSource {
    DEFAULT_FREE,
    LOCAL_PREVIEW_UNLOCK,
    PLAY_BILLING,
}

enum class BillingPlanOption(
    val id: String,
    val tag: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val priceRes: Int,
    @param:StringRes val subtitleRes: Int,
    @param:StringRes val badgeRes: Int?,
) {
    MONTHLY(
        id = "spoolledger_pro_monthly",
        tag = TestTags.PLAN_MONTHLY,
        titleRes = R.string.sub_plan_monthly_title,
        priceRes = R.string.sub_plan_monthly_price,
        subtitleRes = R.string.sub_plan_monthly_subtitle,
        badgeRes = null,
    ),
    YEARLY(
        id = "spoolledger_pro_yearly",
        tag = TestTags.PLAN_YEARLY,
        titleRes = R.string.sub_plan_yearly_title,
        priceRes = R.string.sub_plan_yearly_price,
        subtitleRes = R.string.sub_plan_yearly_subtitle,
        badgeRes = R.string.sub_plan_yearly_badge,
    ),
    LIFETIME(
        id = "spoolledger_pro_lifetime",
        tag = TestTags.PLAN_LIFETIME,
        titleRes = R.string.sub_plan_lifetime_title,
        priceRes = R.string.sub_plan_lifetime_price,
        subtitleRes = R.string.sub_plan_lifetime_subtitle,
        badgeRes = R.string.sub_plan_lifetime_badge,
    ),
    ;

    val isSubscription: Boolean
        get() = this != LIFETIME

    companion object {
        val allProductIds: Set<String> = entries.mapTo(mutableSetOf()) { it.id }

        fun fromProductId(productId: String): BillingPlanOption? = entries.firstOrNull { it.id == productId }
    }
}

data class BillingProductOffer(
    val plan: BillingPlanOption,
    val formattedPrice: String,
    val introFormattedPrice: String? = null,
    val introPeriodIso: String? = null,
) {
    val hasIntroOffer: Boolean
        get() = !introFormattedPrice.isNullOrBlank()
}

data class BillingCatalogState(
    val isConnected: Boolean = false,
    val offers: Map<BillingPlanOption, BillingProductOffer> = emptyMap(),
    val hasPendingPurchase: Boolean = false,
)

/**
 * Single source of truth for Free vs Pro entitlements across the app.
 * UI & ViewModels read [tier] and [billingCatalog] only, keeping FOSS 100% open-source
 * while Play builds use Google Play Billing Library v8 in `src/play/`.
 */
interface EntitlementRepository {
    val tier: StateFlow<AppTier>
    val source: StateFlow<EntitlementSource>
    val selectedPlan: StateFlow<BillingPlanOption>
    val billingCatalog: StateFlow<BillingCatalogState>
    val isBillingLive: Boolean

    suspend fun setPreviewTier(tier: AppTier)

    suspend fun selectPlan(plan: BillingPlanOption)

    suspend fun purchaseOrPreviewUpgrade(
        plan: BillingPlanOption,
        activity: Activity? = null,
    ): Result<AppTier>

    suspend fun restorePurchases(): Result<AppTier>

    suspend fun refreshEntitlements()
}
