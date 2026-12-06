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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.ui.SpoolLedgerUiState
import io.appfactory.spoolledger.ui.components.IndustrialCard
import io.appfactory.spoolledger.ui.components.MetricChip
import io.appfactory.spoolledger.ui.components.SpoolRingGaugeCanvas
import io.appfactory.spoolledger.ui.components.TestTags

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
                    text = stringResource(R.string.vault_recent_deductions),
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
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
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
                text = stringResource(R.string.vault_deducted_grams_format, gramsUsed.toInt()),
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
                    text = stringResource(R.string.vault_welcome_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.vault_welcome_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag(TestTags.BTN_DISMISS_ONBOARDING),
            ) {
                Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_dismiss_welcome))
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
            label = stringResource(R.string.vault_kpi_spools),
            value = "${state.spools.size}",
            modifier = Modifier.weight(1f),
        )
        MetricChip(
            label = stringResource(R.string.vault_kpi_on_rack),
            value = stringResource(R.string.vault_kpi_on_rack_value, state.totalRemainingKg),
            modifier = Modifier.weight(1f),
        )
        MetricChip(
            label = stringResource(R.string.vault_kpi_low),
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
                label = { Text(stringResource(R.string.vault_filter_all)) },
                modifier = Modifier.testTag(TestTags.CHIP_FILTER_ALL),
            )
        }
        items(FilamentMaterial.entries, key = { it.name }) { mat ->
            FilterChip(
                selected = selected == mat,
                onClick = { onSelect(if (selected == mat) null else mat) },
                label = { Text(stringResource(mat.displayNameRes)) },
                modifier = Modifier.testTag("chip_filter_${mat.name.lowercase()}"),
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
    val weighLabel = stringResource(R.string.cd_weigh_spool)
    val editLabel = stringResource(R.string.cd_edit_spool, spool.name)
    val materialLabel = stringResource(spool.material.displayNameRes)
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
                    modifier = Modifier.clickable(onClickLabel = weighLabel) { onScale() },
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
                            text = "${spool.brand} · $materialLabel",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onEdit,
                            modifier = if (isFirstCard) Modifier.testTag(TestTags.BTN_EDIT_FIRST) else Modifier,
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = editLabel)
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

            SpoolCardActionsRow(isFirstCard = isFirstCard, onDeduct = onDeduct, onScale = onScale)
        }
    }
}

@Composable
private fun SpoolCardActionsRow(
    isFirstCard: Boolean,
    onDeduct: () -> Unit,
    onScale: () -> Unit,
) {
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
            Text(
                stringResource(R.string.vault_btn_deduct_print),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        OutlinedButton(
            onClick = onScale,
            modifier =
            Modifier
                .weight(1f)
                .then(if (isFirstCard) Modifier.testTag(TestTags.BTN_SCALE_FIRST) else Modifier),
        ) {
            Icon(Icons.Outlined.Scale, contentDescription = null)
            Spacer(Modifier.padding(horizontal = 3.dp))
            Text(stringResource(R.string.vault_btn_scale), maxLines = 1, overflow = TextOverflow.Ellipsis)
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
        val metersLabel = stringResource(R.string.vault_meters_left, spool.remainingMeters)
        AssistChip(onClick = onScale, label = { Text(metersLabel, maxLines = 1) })
        if (spool.nozzleTempC > 0) {
            AssistChip(
                onClick = onEdit,
                label = {
                    Text(
                        stringResource(R.string.vault_temps_format, spool.nozzleTempC, spool.bedTempC),
                        maxLines = 1,
                    )
                },
            )
        }
        if (spool.isLow) {
            AssistChip(
                onClick = onDeduct,
                label = {
                    Text(
                        stringResource(R.string.vault_chip_low),
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 1,
                    )
                },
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
            Text(stringResource(R.string.vault_empty_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.vault_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onAddSpoolClick,
                modifier = Modifier.testTag(TestTags.BTN_EMPTY_ADD_SPOOL),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(Modifier.padding(horizontal = 4.dp))
                Text(stringResource(R.string.vault_btn_add_spool))
            }
        }
    }
}
