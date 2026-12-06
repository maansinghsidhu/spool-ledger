package io.appfactory.spoolledger.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.appfactory.spoolledger.BuildConfig
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.platform.AppTier
import io.appfactory.spoolledger.ui.SpoolLedgerUiState
import io.appfactory.spoolledger.ui.components.IndustrialCard
import io.appfactory.spoolledger.ui.components.ProBadge
import io.appfactory.spoolledger.ui.components.TestTags
import io.appfactory.spoolledger.ui.theme.SpoolMonoMedium

private enum class BillingPlanOption {
    MONTHLY,
    YEARLY,
    LIFETIME,
    ;

    @get:StringRes
    val titleRes: Int
        get() =
            when (this) {
                MONTHLY -> R.string.sub_plan_monthly_title
                YEARLY -> R.string.sub_plan_yearly_title
                LIFETIME -> R.string.sub_plan_lifetime_title
            }

    @get:StringRes
    val priceRes: Int
        get() =
            when (this) {
                MONTHLY -> R.string.sub_plan_monthly_price
                YEARLY -> R.string.sub_plan_yearly_price
                LIFETIME -> R.string.sub_plan_lifetime_price
            }

    @get:StringRes
    val subtitleRes: Int
        get() =
            when (this) {
                MONTHLY -> R.string.sub_plan_monthly_subtitle
                YEARLY -> R.string.sub_plan_yearly_subtitle
                LIFETIME -> R.string.sub_plan_lifetime_subtitle
            }

    @get:StringRes
    val badgeRes: Int?
        get() =
            when (this) {
                MONTHLY -> null
                YEARLY -> R.string.sub_plan_yearly_badge
                LIFETIME -> R.string.sub_plan_lifetime_badge
            }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SubscriptionScreen(
    state: SpoolLedgerUiState,
    onSetTier: (AppTier) -> Unit,
    onRestorePurchases: () -> Unit,
    onManageSubscription: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTerms: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedPlan by rememberSaveable { mutableStateOf(BillingPlanOption.YEARLY) }
    var showUpgradeDialog by rememberSaveable { mutableStateOf(false) }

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
                onTryPreview = { onSetTier(if (state.isPro) AppTier.FREE else AppTier.PRO) },
            )
            PlanTierSelectorCard(
                selectedPlan = selectedPlan,
                isPro = state.isPro,
                onSelectPlan = { selectedPlan = it },
                onUpgradeClick = { showUpgradeDialog = true },
            )
            FreeVsProComparisonCard()
            SubscriptionLinksCard(
                onRestorePurchases = onRestorePurchases,
                onManageSubscription = onManageSubscription,
                onOpenPrivacyPolicy = onOpenPrivacyPolicy,
                onOpenTerms = onOpenTerms,
            )
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showUpgradeDialog) {
        UpgradeComingSoonDialog(
            selectedPlan = selectedPlan,
            onDismiss = { showUpgradeDialog = false },
            onEnablePreview = {
                onSetTier(AppTier.PRO)
                showUpgradeDialog = false
            },
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun UpgradeComingSoonDialog(
    selectedPlan: BillingPlanOption,
    onDismiss: () -> Unit,
    onEnablePreview: () -> Unit,
) {
    val planTitle = stringResource(selectedPlan.titleRes)
    val planPrice = stringResource(selectedPlan.priceRes)
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(
                stringResource(R.string.sub_upgrade_dialog_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = stringResource(R.string.sub_upgrade_dialog_body, planTitle, planPrice),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        confirmButton = {
            if (BuildConfig.DEBUG || BuildConfig.FLAVOR == "foss") {
                Button(
                    onClick = onEnablePreview,
                    modifier = Modifier.testTag(TestTags.BTN_ENABLE_PRO_DIALOG),
                ) { Text(stringResource(R.string.sub_upgrade_btn_enable)) }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag(TestTags.BTN_CANCEL_UPGRADE_DIALOG),
            ) { Text(stringResource(R.string.sub_upgrade_btn_not_now)) }
        },
    )
}

@Composable
private fun CurrentPlanStatusCard(
    isPro: Boolean,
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
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text =
                            stringResource(
                                if (isPro) R.string.sub_plan_pro_name else R.string.settings_dev_free,
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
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

            if (BuildConfig.DEBUG || BuildConfig.FLAVOR == "foss") {
                FilledTonalButton(
                    onClick = onTryPreview,
                    modifier = Modifier.fillMaxWidth().testTag(TestTags.BTN_SUBSCRIPTION_TRY_PREVIEW),
                ) {
                    Text(
                        text =
                        stringResource(
                            if (isPro) R.string.sub_btn_switch_free else R.string.sub_btn_try_pro,
                        ),
                        maxLines = 1,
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
    isPro: Boolean,
    onSelectPlan: (BillingPlanOption) -> Unit,
    onUpgradeClick: () -> Unit,
) {
    val selectedTitle = stringResource(selectedPlan.titleRes)
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.sub_choose_plan_title), style = MaterialTheme.typography.titleMedium)
            BillingPlanOption.entries.forEach { option ->
                val optionTag =
                    when (option) {
                        BillingPlanOption.MONTHLY -> TestTags.PLAN_MONTHLY
                        BillingPlanOption.YEARLY -> TestTags.PLAN_YEARLY
                        BillingPlanOption.LIFETIME -> TestTags.PLAN_LIFETIME
                    }
                PlanOptionRow(
                    option = option,
                    selected = selectedPlan == option,
                    onClick = { onSelectPlan(option) },
                    modifier = Modifier.testTag(optionTag),
                )
            }
            Button(
                onClick = onUpgradeClick,
                enabled = !isPro,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.BTN_UPGRADE_PLAN),
            ) {
                Icon(Icons.Outlined.WorkspacePremium, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text(
                    text =
                    if (isPro) {
                        stringResource(R.string.sub_btn_pro_active)
                    } else {
                        stringResource(R.string.sub_btn_upgrade_with, selectedTitle)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun PlanOptionRow(
    option: BillingPlanOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            .border(width = if (selected) 2.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(option.titleRes),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    option.badgeRes?.let { badgeRes -> ProBadge(label = stringResource(badgeRes)) }
                }
                Text(
                    text = stringResource(option.subtitleRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = stringResource(option.priceRes),
                style = SpoolMonoMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
        }
    }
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
                    modifier = Modifier.weight(1f).testTag(TestTags.BTN_RESTORE_PURCHASES),
                ) {
                    Text(
                        stringResource(R.string.sub_btn_restore),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onManageSubscription,
                    modifier = Modifier.weight(1f).testTag(TestTags.BTN_MANAGE_SUBSCRIPTION),
                ) {
                    Text(
                        stringResource(R.string.sub_btn_manage),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                TextButton(onClick = onOpenTerms) { Text(stringResource(R.string.settings_btn_terms)) }
                TextButton(onClick = onOpenPrivacyPolicy) { Text(stringResource(R.string.settings_btn_privacy_policy)) }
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
