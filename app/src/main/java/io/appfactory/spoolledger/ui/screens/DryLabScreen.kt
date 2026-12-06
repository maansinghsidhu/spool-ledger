package io.appfactory.spoolledger.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.domain.AiAdvisorResponse
import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.domain.HumidityStatus
import io.appfactory.spoolledger.domain.MoistureEvaluator
import io.appfactory.spoolledger.ui.SpoolLedgerUiState
import io.appfactory.spoolledger.ui.components.ColorSwatchDot
import io.appfactory.spoolledger.ui.components.IndustrialCard
import io.appfactory.spoolledger.ui.components.KeyValueRow
import io.appfactory.spoolledger.ui.components.ProBadge
import io.appfactory.spoolledger.ui.components.TestTags

@Composable
fun DryLabScreen(
    state: SpoolLedgerUiState,
    onUpdateAdvisorPrompt: (String) -> Unit,
    onRunAiAdvisor: () -> Unit,
    onLogDrying: (spoolId: Long, tempC: Int, hours: Double, humidityPct: Int, notes: String) -> Unit,
    onOpenSubscription: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var dryingTargetId by rememberSaveable { mutableStateOf<Long?>(null) }
    val dryingTarget = if (state.isPro) state.spools.firstOrNull { it.id == dryingTargetId } else null
    val nowMs = remember(state.spools) { System.currentTimeMillis() }

    LazyColumn(
        modifier = modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "ai_advisor_card") {
            AiAdvisorSectionCard(
                state = state,
                onUpdatePrompt = onUpdateAdvisorPrompt,
                onRunAdvisor = onRunAiAdvisor,
                onOpenSubscription = onOpenSubscription,
            )
        }
        item(key = "humidity_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.drylab_humidity_header),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                ProBadge(
                    label = stringResource(if (state.isPro) R.string.badge_pro_active else R.string.badge_pro),
                )
            }
        }
        itemsIndexed(state.spools, key = { _, s -> "humid_${s.id}" }) { index, spool ->
            SpoolHumidityCard(
                spool = spool,
                status = MoistureEvaluator.evaluate(spool, nowMs),
                isPro = state.isPro,
                isFirst = index == 0,
                onLogDryClick = { dryingTargetId = spool.id },
                onUnlockPro = onOpenSubscription,
            )
        }
        item(key = "dry_reference_card") {
            DryingReferenceTableCard()
        }
    }

    dryingTarget?.let { target ->
        LogDryingDialog(
            spool = target,
            onDismiss = { dryingTargetId = null },
            onConfirm = { temp, hrs, rh, note ->
                onLogDrying(target.id, temp, hrs, rh, note)
                dryingTargetId = null
            },
        )
    }
}

@Composable
private fun AiAdvisorSectionCard(
    state: SpoolLedgerUiState,
    onUpdatePrompt: (String) -> Unit,
    onRunAdvisor: () -> Unit,
    onOpenSubscription: () -> Unit,
) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.drylab_ai_title),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                ProBadge(label = stringResource(R.string.badge_pro))
            }
            Text(
                text = stringResource(R.string.drylab_engine_label, state.advisorEngineDescription),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!state.isPro) {
                Text(
                    text = stringResource(R.string.drylab_ai_promo_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FilledTonalButton(
                    onClick = onOpenSubscription,
                    modifier = Modifier.testTag(TestTags.BTN_DRYLAB_EXPLORE_PRO),
                ) {
                    Text(stringResource(R.string.action_explore_pro))
                }
            } else {
                AiAdvisorProControls(
                    state = state,
                    onUpdatePrompt = onUpdatePrompt,
                    onRunAdvisor = onRunAdvisor,
                )
            }
        }
    }
}

@Composable
private fun AiAdvisorProControls(
    state: SpoolLedgerUiState,
    onUpdatePrompt: (String) -> Unit,
    onRunAdvisor: () -> Unit,
) {
    OutlinedTextField(
        value = state.advisor.prompt,
        onValueChange = onUpdatePrompt,
        label = { Text(stringResource(R.string.drylab_prompt_label)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_ADVISOR_PROMPT),
    )
    Button(
        onClick = onRunAdvisor,
        enabled = !state.advisor.isLoading,
        modifier = Modifier.fillMaxWidth().testTag(TestTags.BTN_RUN_AI_ADVISOR),
    ) {
        if (state.advisor.isLoading) {
            CircularProgressIndicator(strokeWidth = 2.dp)
        } else {
            Text(stringResource(R.string.drylab_btn_analyze))
        }
    }
    state.advisor.error?.let { err ->
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = err.asString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(10.dp),
            )
        }
    }
    state.advisor.response?.let { resp ->
        AiAdvisorResultBlock(response = resp)
    }
}

@Composable
private fun AiAdvisorResultBlock(response: AiAdvisorResponse) {
    Column(
        modifier = Modifier.fillMaxWidth().testTag(TestTags.AI_ADVISOR_RESULT),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HorizontalDivider()
        Text(response.headline, style = MaterialTheme.typography.titleSmall)
        Text(
            text = response.marginVerdict,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        response.recommendations.forEach { tip ->
            Text(
                text = "• $tip",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Text(
            text = stringResource(R.string.drylab_result_drying, response.dryingGuidance),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.drylab_result_swap, response.materialSwapTip),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
        )
        Text(
            text = stringResource(R.string.drylab_result_source, response.engineLabel),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SpoolHumidityCard(
    spool: FilamentSpool,
    status: HumidityStatus,
    isPro: Boolean,
    isFirst: Boolean,
    onLogDryClick: () -> Unit,
    onUnlockPro: () -> Unit,
) {
    val statusColor =
        when (status) {
            HumidityStatus.OPTIMAL -> MaterialTheme.colorScheme.tertiary
            HumidityStatus.WATCH -> MaterialTheme.colorScheme.primary
            HumidityStatus.DRY_REQUIRED -> MaterialTheme.colorScheme.error
        }
    val statusLabel =
        stringResource(
            when (status) {
                HumidityStatus.OPTIMAL -> R.string.drylab_status_ok
                HumidityStatus.WATCH -> R.string.drylab_status_watch
                HumidityStatus.DRY_REQUIRED -> R.string.drylab_status_dry_now
            },
        )
    val matLabel = stringResource(spool.material.displayNameRes)
    IndustrialCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ColorSwatchDot(spool.colorHex)
                    Text(
                        text = "${spool.brand} $matLabel",
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text =
                    stringResource(
                        R.string.drylab_storage_line,
                        spool.storageHumidityPct,
                        spool.material.maxSafeHumidityPct,
                        statusLabel,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OutlinedButton(
                onClick = if (isPro) onLogDryClick else onUnlockPro,
                modifier = if (isFirst) Modifier.testTag(TestTags.BTN_LOG_DRY_FIRST) else Modifier,
            ) {
                Text(
                    text = stringResource(if (isPro) R.string.drylab_btn_log_dry else R.string.drylab_btn_pro),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun DryingReferenceTableCard() {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(stringResource(R.string.drylab_reference_title), style = MaterialTheme.typography.titleMedium)
            FilamentMaterial.entries.filter { it.dryingTempC > 0 }.forEach { mat ->
                val matName = stringResource(mat.displayNameRes)
                KeyValueRow(
                    label = stringResource(R.string.drylab_reference_label, matName, mat.maxSafeHumidityPct),
                    value = stringResource(R.string.drylab_reference_value, mat.dryingTempC, mat.dryingHours),
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun LogDryingDialog(
    spool: FilamentSpool,
    onDismiss: () -> Unit,
    onConfirm: (tempC: Int, hours: Double, humidityPct: Int, notes: String) -> Unit,
) {
    val defaultNotes = stringResource(R.string.drylab_dialog_default_notes)
    var tempText by rememberSaveable { mutableStateOf(spool.material.dryingTempC.coerceAtLeast(45).toString()) }
    var hoursText by rememberSaveable { mutableStateOf(spool.material.dryingHours.coerceAtLeast(4).toString()) }
    var rhText by rememberSaveable { mutableStateOf("22") }
    var notes by rememberSaveable { mutableStateOf(defaultNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 520.dp).semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.drylab_dialog_title), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("${spool.brand} ${spool.name}", style = MaterialTheme.typography.bodyMedium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tempText,
                        onValueChange = { tempText = it },
                        label = { Text(stringResource(R.string.drylab_dialog_label_temp)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = hoursText,
                        onValueChange = { hoursText = it },
                        label = { Text(stringResource(R.string.dialog_deduct_label_hours)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = rhText,
                    onValueChange = { rhText = it },
                    label = { Text(stringResource(R.string.drylab_dialog_label_humidity)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_DRY_HUMIDITY),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.drylab_dialog_label_notes)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        tempText.toIntOrNull() ?: 55,
                        hoursText.toDoubleOrNull() ?: 4.0,
                        rhText.toIntOrNull() ?: 25,
                        notes,
                    )
                },
                modifier = Modifier.testTag(TestTags.BTN_SAVE_DRYING),
            ) {
                Text(stringResource(R.string.drylab_dialog_btn_save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
