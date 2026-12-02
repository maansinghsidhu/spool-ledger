package io.appfactory.spoolledger.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.spoolledger.platform.AppTier
import io.appfactory.spoolledger.ui.SpoolLedgerUiState
import io.appfactory.spoolledger.ui.components.IndustrialCard
import io.appfactory.spoolledger.ui.components.ProBadge
import io.appfactory.spoolledger.ui.components.TestTags
import io.appfactory.spoolledger.ui.theme.SpoolMonoMedium

private enum class BillingPlanOption(
    val title: String,
    val price: String,
    val subtitle: String,
    val badge: String?,
) {
    MONTHLY("Monthly", "$3.99 / mo", "Flexible month-to-month", null),
    YEARLY("Yearly", "$24.99 / yr", "$2.08/mo billed annually", "SAVE 48%"),
    LIFETIME("Lifetime", "$49.99 once", "Pay once, keep Pro forever", "BEST VALUE"),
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
                title = { Text("SpoolLedger Plans", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onClose, modifier = Modifier.testTag(TestTags.BTN_CLOSE_SUBSCRIPTION)) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Close plans")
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

@Composable
private fun UpgradeComingSoonDialog(
    selectedPlan: BillingPlanOption,
    onDismiss: () -> Unit,
    onEnablePreview: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Google Play Billing Launching Soon", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text =
                    "In-app Play Store checkout for ${selectedPlan.title} (${selectedPlan.price}) is not " +
                        "connected in this release yet. You can unlock every Pro Workshop feature right now " +
                        "for free using Preview Mode.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        confirmButton = { Button(onClick = onEnablePreview) { Text("Enable Pro Preview") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Not Now") } },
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
                            text = "Current Plan",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (isPro) "Pro Workshop" else "Free Bench",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                ProBadge(label = if (isPro) "PRO ACTIVE" else "FREE TIER")
            }

            Text(
                text =
                if (isPro) {
                    "Commercial Quote Builder, Multi-Spool allocations, Drying Logs, PDF Invoices, " +
                        "and AI Advisor unlocked."
                } else {
                    "Your core Spool Vault, Scale-Minus-Tare calculator, and Base Cost Quoter are free forever."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FilledTonalButton(
                onClick = onTryPreview,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.BTN_SUBSCRIPTION_TRY_PREVIEW),
            ) {
                Text(
                    text = if (isPro) "Switch Back to Free Bench" else "Try Pro Features Free (Preview)",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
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
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Choose Pro Workshop Plan", style = MaterialTheme.typography.titleMedium)
            BillingPlanOption.entries.forEach { option ->
                PlanOptionRow(
                    option = option,
                    selected = selectedPlan == option,
                    onClick = { onSelectPlan(option) },
                )
            }
            Button(
                onClick = onUpgradeClick,
                enabled = !isPro,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Outlined.WorkspacePremium, contentDescription = null)
                Spacer(Modifier.size(6.dp))
                Text(
                    text = if (isPro) "Pro Workshop Active" else "Upgrade with ${selectedPlan.title}",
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
        Modifier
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
                        text = option.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    option.badge?.let { badge -> ProBadge(label = badge) }
                }
                Text(
                    text = option.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = option.price,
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
            Text("Free Bench vs Pro Workshop", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Included Free Forever",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.tertiary,
            )
            listOf(
                "Unlimited Spool Vault & Material Filters",
                "Scale-Minus-Tare Grams & Meters Calculator",
                "True Base Print Cost (Filament + kWh + Failure Buffer)",
                "One-Tap Print Deduction & Home Screen Widget",
                "JSON & CSV Backup Export / Restore",
            ).forEach { FeatureBulletRow(text = it, isProFeature = false) }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                text = "Pro Workshop Upgrades",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            listOf(
                "Commercial Quote Builder (Depreciation, Labor, Fees & Margin)",
                "Multi-Color / Multi-Spool Job Allocations",
                "Batch Volume Discount Matrix (1x–50x Pricing)",
                "Spool Humidity Watch & Drying Cycle Logs",
                "Branded Customer PDF Invoices & Markdown Quotes",
                "AI Print-Pricing & Filament Advisor",
            ).forEach { FeatureBulletRow(text = it, isProFeature = true) }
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
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier.weight(1f).testTag(TestTags.BTN_RESTORE_PURCHASES),
                ) {
                    Text("Restore Purchases", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onManageSubscription,
                    modifier = Modifier.weight(1f).testTag(TestTags.BTN_MANAGE_SUBSCRIPTION),
                ) {
                    Text("Manage Plan", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                TextButton(onClick = onOpenTerms) { Text("Terms of Service") }
                TextButton(onClick = onOpenPrivacyPolicy) { Text("Privacy Policy") }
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

    Canvas(modifier = modifier.clearAndSetSemantics {}) {
        val barH = size.height * 0.22f
        val gap = size.height * 0.14f
        val colors = listOf(orange, violet, emerald)
        val fills = listOf(0.92f, 0.76f, 0.62f)
        colors.forEachIndexed { idx, color ->
            val y = idx * (barH + gap) + 2.dp.toPx()
            drawRoundRect(
                color = track,
                topLeft = Offset(0f, y),
                size = Size(size.width, barH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(0f, y),
                size = Size(size.width * fills[idx], barH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            )
        }
    }
}
