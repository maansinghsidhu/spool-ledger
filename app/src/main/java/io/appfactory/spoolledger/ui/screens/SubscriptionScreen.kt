package io.appfactory.spoolledger.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.appfactory.spoolledger.BuildConfig
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.platform.AppTier
import io.appfactory.spoolledger.platform.BillingCatalogState
import io.appfactory.spoolledger.platform.BillingPlanOption
import io.appfactory.spoolledger.platform.BillingProductOffer
import io.appfactory.spoolledger.platform.DistributionInfo
import io.appfactory.spoolledger.ui.SpoolLedgerUiState
import io.appfactory.spoolledger.ui.components.IndustrialCard
import io.appfactory.spoolledger.ui.components.ProBadge
import io.appfactory.spoolledger.ui.components.TestTags
import io.appfactory.spoolledger.ui.theme.SpoolMonoMedium

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SubscriptionScreen(
    state: SpoolLedgerUiState,
    onSelectPlan: (BillingPlanOption) -> Unit = {},
    onPurchasePlan: (BillingPlanOption, Activity?) -> Unit = { _, _ -> },
    onSetTier: (AppTier) -> Unit,
    onRestorePurchases: () -> Unit,
    onManageSubscription: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTerms: () -> Unit,
    onClose: () -> Unit,
    isFossBuild: Boolean = DistributionInfo.IS_FOSS,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val selectedPlan = state.selectedPlan

    Scaffold(
        modifier = modifier.semantics { testTagsAsResourceId = true },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.sub_title), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onClose, modifier = Modifier.testTag(TestTags.BTN_CLOSE_SUBSCRIPTION)) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.cd_close_plans),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CurrentPlanStatusCard(
                isPro = state.isPro,
                isFossBuild = isFossBuild,
                onTryPreview = { onSetTier(if (state.isPro) AppTier.FREE else AppTier.PRO) },
            )
            if (!isFossBuild) {
                PlanTierSelectorCard(
                    selectedPlan = selectedPlan,
                    catalog = state.billingCatalog,
                    isPro = state.isPro,
                    isBillingLive = state.isBillingLive,
                    onSelectPlan = onSelectPlan,
                    onUpgradeClick = { onPurchasePlan(selectedPlan, context.findActivity()) },
                )
            }
            FreeVsProComparisonCard()
            SubscriptionLinksCard(
                isFossBuild = isFossBuild,
                onRestorePurchases = onRestorePurchases,
                onManageSubscription = onManageSubscription,
                onOpenPrivacyPolicy = onOpenPrivacyPolicy,
                onOpenTerms = onOpenTerms,
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CurrentPlanStatusCard(
    isPro: Boolean,
    isFossBuild: Boolean,
    onTryPreview: () -> Unit,
) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProExtruderGaugeVisual(modifier = Modifier.size(44.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.sub_current_plan_label),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text =
                            stringResource(
                                if (isPro) R.string.sub_plan_pro_name else R.string.settings_dev_free,
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                ProBadge(
                    label = stringResource(if (isPro) R.string.badge_pro_active else R.string.badge_free_tier),
                )
            }

            Text(
                text =
                stringResource(
                    if (isPro) R.string.sub_plan_pro_desc else R.string.sub_plan_free_desc,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (BuildConfig.DEBUG || isFossBuild) {
                FilledTonalButton(
                    onClick = onTryPreview,
                    modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag(TestTags.BTN_SUBSCRIPTION_TRY_PREVIEW),
                ) {
                    Text(
                        text =
                        stringResource(
                            if (isPro) R.string.sub_btn_switch_free else R.string.sub_btn_try_pro,
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanTierSelectorCard(
    selectedPlan: BillingPlanOption,
    catalog: BillingCatalogState,
    isPro: Boolean,
    isBillingLive: Boolean,
    onSelectPlan: (BillingPlanOption) -> Unit,
    onUpgradeClick: () -> Unit,
) {
    val selectedTitle = stringResource(selectedPlan.titleRes)
    val selectedOffer = catalog.offers[selectedPlan]
    val ctaText =
        when {
            isPro -> stringResource(R.string.sub_btn_pro_active)
            isBillingLive && selectedOffer?.hasIntroOffer == true ->
                stringResource(R.string.cta_start_intro_7d, selectedOffer.introFormattedPrice.orEmpty())
            else -> stringResource(R.string.sub_btn_upgrade_with, selectedTitle)
        }
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.sub_choose_plan_title), style = MaterialTheme.typography.titleMedium)
            BillingPlanOption.entries.forEach { option ->
                PlanOptionRow(
                    option = option,
                    offer = catalog.offers[option],
                    selected = selectedPlan == option,
                    onClick = { onSelectPlan(option) },
                    modifier = Modifier.testTag(option.tag),
                )
            }
            Button(
                onClick = onUpgradeClick,
                enabled = !isPro,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(TestTags.BTN_UPGRADE_PLAN),
            ) {
                Icon(Icons.Outlined.WorkspacePremium, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text(
                    text = ctaText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            PlanRenewalNotice(
                isPro = isPro,
                isBillingLive = isBillingLive,
                hasPendingPurchase = catalog.hasPendingPurchase,
                selectedPlan = selectedPlan,
                selectedOffer = selectedOffer,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlanOptionRow(
    option: BillingPlanOption,
    offer: BillingProductOffer?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val priceText = offer?.formattedPrice ?: stringResource(option.priceRes)
    val subtitleText =
        if (offer?.hasIntroOffer == true) {
            stringResource(
                R.string.plan_intro_then_cycle,
                offer.introFormattedPrice.orEmpty(),
                formatOfferCyclePrice(option, offer.formattedPrice),
            )
        } else {
            stringResource(option.subtitleRes)
        }
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val bgColor =
        if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        modifier =
        modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .border(width = if (selected) 2.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(12.dp))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (selected) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(option.titleRes),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    option.badgeRes?.let { badgeRes -> ProBadge(label = stringResource(badgeRes)) }
                }
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = priceText,
                style = SpoolMonoMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PlanRenewalNotice(
    isPro: Boolean,
    isBillingLive: Boolean,
    hasPendingPurchase: Boolean,
    selectedPlan: BillingPlanOption,
    selectedOffer: BillingProductOffer?,
) {
    if (hasPendingPurchase) {
        Text(
            text = stringResource(R.string.sub_pending_notice),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().testTag("sub_pending_notice"),
        )
    } else if (isBillingLive && !isPro && selectedOffer?.hasIntroOffer == true) {
        Text(
            text =
            stringResource(
                R.string.sub_disclosure_renewal,
                selectedOffer.introFormattedPrice.orEmpty(),
                formatOfferCyclePrice(selectedPlan, selectedOffer.formattedPrice),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().testTag("sub_renewal_disclosure"),
        )
    } else if (isBillingLive && !isPro && selectedPlan.isSubscription) {
        val displayPrice =
            selectedOffer?.formattedPrice?.let { formatOfferCyclePrice(selectedPlan, it) }
                ?: stringResource(selectedPlan.priceRes)
        Text(
            text = stringResource(R.string.sub_disclosure_renewal_standard, displayPrice),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().testTag("sub_renewal_disclosure"),
        )
    }
}

@Composable
private fun formatOfferCyclePrice(
    plan: BillingPlanOption,
    formattedPrice: String,
): String =
    when (plan) {
        BillingPlanOption.MONTHLY -> formattedPrice + stringResource(R.string.cycle_short_monthly)
        BillingPlanOption.YEARLY -> formattedPrice + stringResource(R.string.cycle_short_yearly)
        BillingPlanOption.LIFETIME -> formattedPrice
    }

@Composable
private fun FreeVsProComparisonCard() {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.sub_compare_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.sub_compare_free_header),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.tertiary,
            )
            listOf(
                R.string.sub_free_f1,
                R.string.sub_free_f2,
                R.string.sub_free_f3,
                R.string.sub_free_f4,
                R.string.sub_free_f5,
            ).forEach { FeatureBulletRow(text = stringResource(it), isProFeature = false) }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                text = stringResource(R.string.sub_compare_pro_header),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            listOf(
                R.string.sub_pro_f1,
                R.string.sub_pro_f2,
                R.string.sub_pro_f3,
                R.string.sub_pro_f4,
                R.string.sub_pro_f5,
                R.string.sub_pro_f6,
            ).forEach { FeatureBulletRow(text = stringResource(it), isProFeature = true) }
        }
    }
}

@Composable
private fun FeatureBulletRow(
    text: String,
    isProFeature: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = if (isProFeature) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(18.dp).padding(top = 2.dp),
        )
        Text(text = text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubscriptionLinksCard(
    isFossBuild: Boolean,
    onRestorePurchases: () -> Unit,
    onManageSubscription: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTerms: () -> Unit,
) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier =
                    Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag(TestTags.BTN_RESTORE_PURCHASES),
                ) {
                    Text(
                        stringResource(R.string.sub_btn_restore),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!isFossBuild) {
                    OutlinedButton(
                        onClick = onManageSubscription,
                        modifier =
                        Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag(TestTags.BTN_MANAGE_SUBSCRIPTION),
                    ) {
                        Text(
                            stringResource(R.string.sub_btn_manage),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                TextButton(
                    onClick = onOpenTerms,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(stringResource(R.string.settings_btn_terms)) }
                TextButton(
                    onClick = onOpenPrivacyPolicy,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) { Text(stringResource(R.string.settings_btn_privacy_policy)) }
            }
        }
    }
}

@Composable
private fun ProExtruderGaugeVisual(modifier: Modifier = Modifier) {
    val orange = MaterialTheme.colorScheme.primary
    val violet = MaterialTheme.colorScheme.secondary
    val emerald = MaterialTheme.colorScheme.tertiary
    val track = MaterialTheme.colorScheme.surfaceContainerHigh
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Canvas(modifier = modifier.clearAndSetSemantics {}) {
        val barH = size.height * 0.22f
        val gap = size.height * 0.14f
        val colors = listOf(orange, violet, emerald)
        val fills = listOf(0.92f, 0.76f, 0.62f)
        colors.forEachIndexed { idx, color ->
            val y = idx * (barH + gap) + 2.dp.toPx()
            val fillW = size.width * fills[idx]
            val fillX = if (isRtl) size.width - fillW else 0f
            drawRoundRect(
                color = track,
                topLeft = Offset(0f, y),
                size = Size(size.width, barH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(fillX, y),
                size = Size(fillW, barH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
