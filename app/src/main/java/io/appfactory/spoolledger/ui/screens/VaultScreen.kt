package io.appfactory.spoolledger.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.ui.SpoolLedgerUiState
import io.appfactory.spoolledger.ui.components.IndustrialCard
import io.appfactory.spoolledger.ui.components.MetricChip
import io.appfactory.spoolledger.ui.components.SpoolRingGaugeCanvas
import io.appfactory.spoolledger.ui.components.TestTags
import java.util.Locale

@Composable
fun VaultScreen(
    state: SpoolLedgerUiState,
    onSelectMaterial: (FilamentMaterial?) -> Unit,
    onDismissOnboarding: () -> Unit,
    onAddSpoolClick: () -> Unit,
    onEditSpoolClick: (FilamentSpool) -> Unit,
    onDeductClick: (FilamentSpool) -> Unit,
    onScaleClick: (FilamentSpool) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!state.preferences.onboardingDismissed) {
            item(key = "onboarding_banner") {
                WelcomeBenchCard(onDismiss = onDismissOnboarding)
            }
        }

        item(key = "bench_kpis") {
            BenchKpiRow(state = state)
        }

        item(key = "material_filters") {
            MaterialFilterBar(
                selected = state.selectedMaterialFilter,
                onSelect = onSelectMaterial,
            )
        }

        if (state.filteredSpools.isEmpty()) {
            item(key = "empty_vault") {
                EmptyVaultCard(onAddSpoolClick = onAddSpoolClick)
            }
        } else {
            itemsIndexed(
                items = state.filteredSpools,
                key = { _, spool -> spool.id },
            ) { index, spool ->
                SpoolVaultCard(
                    spool = spool,
                    isFirstCard = index == 0,
                    onDeduct = {
                        if (state.preferences.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onDeductClick(spool)
                    },
                    onScale = {
                        if (state.preferences.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onScaleClick(spool)
                    },
                    onEdit = { onEditSpoolClick(spool) },
                )
            }
        }

        if (state.recentPrintJobs.isNotEmpty()) {
            item(key = "recent_jobs_header") {
                Text(
                    text = "Recent Print Deductions",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            items(
                items = state.recentPrintJobs.take(5),
                key = { job -> "job_${job.id}" },
            ) { job ->
                RecentPrintJobRow(jobName = job.jobName, spoolLabel = job.spoolLabel, gramsUsed = job.gramsUsed)
            }
        }
    }
}

@Composable
private fun RecentPrintJobRow(
    jobName: String,
    spoolLabel: String,
    gramsUsed: Double,
) {
    IndustrialCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = jobName,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = spoolLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = "-${gramsUsed.toInt()} g",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun WelcomeBenchCard(onDismiss: () -> Unit) {
    IndustrialCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Offline Maker Bench Ready",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                    "Track remaining grams & meters, weigh spools minus tare, " +
                        "and quote true FDM print costs with zero cloud or ads.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag(TestTags.BTN_DISMISS_ONBOARDING),
            ) {
                Icon(Icons.Outlined.Close, contentDescription = "Dismiss welcome card")
            }
        }
    }
}

@Composable
private fun BenchKpiRow(state: SpoolLedgerUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MetricChip(
            label = "SPOOLS",
            value = "${state.spools.size}",
            modifier = Modifier.weight(1f),
        )
        MetricChip(
            label = "ON RACK",
            value = String.format(Locale.US, "%.2f kg", state.totalRemainingKg),
            modifier = Modifier.weight(1f),
        )
        MetricChip(
            label = "LOW (<200g)",
            value = "${state.lowSpoolCount}",
            accentColor =
            if (state.lowSpoolCount > 0) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.tertiary
            },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MaterialFilterBar(
    selected: FilamentMaterial?,
    onSelect: (FilamentMaterial?) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "all") {
            FilterChip(
                selected = selected == null,
                onClick = { onSelect(null) },
                label = { Text("All") },
            )
        }
        items(FilamentMaterial.entries, key = { it.name }) { mat ->
            FilterChip(
                selected = selected == mat,
                onClick = { onSelect(if (selected == mat) null else mat) },
                label = { Text(mat.displayName) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpoolVaultCard(
    spool: FilamentSpool,
    isFirstCard: Boolean,
    onDeduct: () -> Unit,
    onScale: () -> Unit,
    onEdit: () -> Unit,
) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SpoolRingGaugeCanvas(
                    remainingFraction = spool.remainingFraction,
                    remainingGrams = spool.remainingGrams,
                    spoolColorHex = spool.colorHex,
                    size = 92.dp,
                    modifier = Modifier.clickable(onClickLabel = "Weigh spool on scale") { onScale() },
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${spool.brand} · ${spool.material.displayName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit ${spool.name}")
                        }
                    }
                    Text(
                        text = spool.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    SpoolMetaChips(
                        spool = spool,
                        onScale = onScale,
                        onEdit = onEdit,
                        onDeduct = onDeduct,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = onDeduct,
                    modifier =
                    Modifier
                        .weight(1f)
                        .then(if (isFirstCard) Modifier.testTag(TestTags.BTN_DEDUCT_FIRST) else Modifier),
                ) {
                    Text("Deduct Print", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onScale,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Outlined.Scale, contentDescription = null)
                    Spacer(Modifier.padding(horizontal = 3.dp))
                    Text("Scale", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpoolMetaChips(
    spool: FilamentSpool,
    onScale: () -> Unit,
    onEdit: () -> Unit,
    onDeduct: () -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        val metersLabel = String.format(Locale.US, "%.0f m left", spool.remainingMeters)
        AssistChip(onClick = onScale, label = { Text(metersLabel, maxLines = 1) })
        if (spool.nozzleTempC > 0) {
            AssistChip(
                onClick = onEdit,
                label = { Text("${spool.nozzleTempC}°/${spool.bedTempC}°C", maxLines = 1) },
            )
        }
        if (spool.isLow) {
            AssistChip(
                onClick = onDeduct,
                label = { Text("LOW", color = MaterialTheme.colorScheme.error, maxLines = 1) },
            )
        }
    }
}

@Composable
private fun EmptyVaultCard(onAddSpoolClick: () -> Unit) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("No spools match this filter", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Add a PLA, PETG, ABS, TPU, or ASA spool to track remaining grams and meters offline.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Button(onClick = onAddSpoolClick) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(Modifier.padding(horizontal = 4.dp))
                Text("Add Spool")
            }
        }
    }
}
