package io.appfactory.spoolledger.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.domain.BatchTierRow
import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.domain.SavedQuote
import io.appfactory.spoolledger.domain.SpoolAllocation
import io.appfactory.spoolledger.ui.QuoteDraft
import io.appfactory.spoolledger.ui.SpoolLedgerUiState
import io.appfactory.spoolledger.ui.components.IndustrialCard
import io.appfactory.spoolledger.ui.components.KeyValueRow
import io.appfactory.spoolledger.ui.components.ProBadge
import io.appfactory.spoolledger.ui.components.QuoteBreakdownBar
import io.appfactory.spoolledger.ui.components.TestTags
import io.appfactory.spoolledger.ui.theme.ChartDepreciation
import io.appfactory.spoolledger.ui.theme.ChartElectricity
import io.appfactory.spoolledger.ui.theme.ChartFailure
import io.appfactory.spoolledger.ui.theme.ChartLabor
import io.appfactory.spoolledger.ui.theme.ChartMaterial
import io.appfactory.spoolledger.ui.theme.ChartProfit
import io.appfactory.spoolledger.ui.theme.SpoolMonoLarge
import io.appfactory.spoolledger.ui.theme.SpoolMonoSmall
import java.util.Locale

@Composable
fun QuoteScreen(
    state: SpoolLedgerUiState,
    onUpdateDraft: ((QuoteDraft) -> QuoteDraft) -> Unit,
    onLogPrintAndDeduct: () -> Unit,
    onSaveQuote: () -> Unit,
    onLoadSavedQuote: (SavedQuote) -> Unit,
    onDeleteSavedQuote: (Long) -> Unit,
    onShareMarkdown: () -> Unit,
    onExportPdf: () -> Unit,
    onOpenSubscription: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "quote_summary") {
            QuoteSummaryCard(
                state = state,
                onLogPrintAndDeduct = onLogPrintAndDeduct,
                onSaveQuote = onSaveQuote,
                onShareMarkdown = onShareMarkdown,
                onExportPdf = onExportPdf,
            )
        }
        item(key = "core_inputs") {
            CoreQuoteInputsCard(
                spools = state.spools,
                draft = state.quoteDraft,
                isPro = state.isPro,
                onUpdateDraft = onUpdateDraft,
            )
        }
        item(key = "commercial_section") {
            if (state.isPro) {
                CommercialQuoteCard(
                    draft = state.quoteDraft,
                    batchRows = state.quoteBreakdown.batchMatrix,
                    onUpdateDraft = onUpdateDraft,
                )
            } else {
                CommercialProPromoCard(onOpenSubscription = onOpenSubscription)
            }
        }
        if (state.recentQuotes.isNotEmpty()) {
            item(key = "saved_quotes_header") {
                Text(stringResource(R.string.quote_saved_quotes_header), style = MaterialTheme.typography.titleMedium)
            }
            itemsIndexed(state.recentQuotes.take(8), key = { _, q -> "quote_${q.id}" }) { index, quote ->
                SavedQuoteRowCard(
                    quote = quote,
                    isFirst = index == 0,
                    onLoad = { onLoadSavedQuote(quote) },
                    onDelete = { onDeleteSavedQuote(quote.id) },
                )
            }
        }
    }
}

@Composable
private fun QuoteSummaryCard(
    state: SpoolLedgerUiState,
    onLogPrintAndDeduct: () -> Unit,
    onSaveQuote: () -> Unit,
    onShareMarkdown: () -> Unit,
    onExportPdf: () -> Unit,
) {
    val b = state.quoteBreakdown
    val isCommercial = state.isPro && state.quoteDraft.commercialMode
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text =
                    stringResource(
                        if (isCommercial) R.string.quote_title_commercial else R.string.quote_title_base,
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (isCommercial) {
                    ProBadge(label = stringResource(R.string.quote_margin_badge, b.effectiveMarginPercent.toString()))
                }
            }
            Text(
                text = String.format(Locale.US, "$%.2f", b.suggestedUnitPrice),
                style = SpoolMonoLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            QuoteBreakdownBar(breakdown = b)
            QuoteBreakdownLegend(isCommercial = isCommercial)
            KeyValueRow(
                stringResource(R.string.quote_row_filament, b.totalGrams.toInt()),
                fmtUsd(b.materialCost),
            )
            KeyValueRow(
                stringResource(R.string.quote_row_electricity, b.electricityKwh.toString()),
                fmtUsd(b.electricityCost),
            )
            KeyValueRow(stringResource(R.string.quote_row_failure_buffer), fmtUsd(b.failureAllowanceCost))
            if (isCommercial) {
                KeyValueRow(
                    stringResource(R.string.quote_row_depreciation_labor),
                    fmtUsd(b.depreciationCost + b.laborCost),
                )
                KeyValueRow(
                    stringResource(R.string.quote_row_extras_fee),
                    fmtUsd(b.extrasCost + b.platformFeeCost),
                )
                KeyValueRow(
                    stringResource(R.string.quote_row_net_profit),
                    fmtUsd(b.netProfitPerUnit),
                    highlightValue = true,
                )
            }
            QuoteActionButtons(
                isPro = state.isPro,
                onLogPrintAndDeduct = onLogPrintAndDeduct,
                onSaveQuote = onSaveQuote,
                onShareMarkdown = onShareMarkdown,
                onExportPdf = onExportPdf,
            )
        }
    }
}

@Composable
private fun QuoteActionButtons(
    isPro: Boolean,
    onLogPrintAndDeduct: () -> Unit,
    onSaveQuote: () -> Unit,
    onShareMarkdown: () -> Unit,
    onExportPdf: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onSaveQuote,
                modifier = Modifier.weight(1f).testTag(TestTags.BTN_SAVE_QUOTE),
            ) {
                Text(stringResource(R.string.quote_btn_save), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            FilledTonalButton(
                onClick = onLogPrintAndDeduct,
                modifier = Modifier.weight(1f).testTag(TestTags.BTN_QUOTE_LOG_DEDUCT),
            ) {
                Text(stringResource(R.string.quote_btn_log_deduct), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (isPro) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onShareMarkdown,
                    modifier = Modifier.weight(1f).testTag(TestTags.BTN_SHARE_MARKDOWN),
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null)
                    Spacer(Modifier.padding(horizontal = 3.dp))
                    Text(stringResource(R.string.quote_btn_markdown), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    modifier = Modifier.weight(1f).testTag(TestTags.BTN_EXPORT_PDF),
                ) {
                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.padding(horizontal = 3.dp))
                    Text(stringResource(R.string.quote_btn_pdf_invoice), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun CoreQuoteInputsCard(
    spools: List<FilamentSpool>,
    draft: QuoteDraft,
    isPro: Boolean,
    onUpdateDraft: ((QuoteDraft) -> QuoteDraft) -> Unit,
) {
    val activeSpoolId = draft.primarySpoolId ?: spools.firstOrNull()?.id
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.quote_core_inputs_title), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = draft.jobName,
                onValueChange = { v -> onUpdateDraft { it.copy(jobName = v) } },
                label = { Text(stringResource(R.string.quote_label_job_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_QUOTE_JOB),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(spools, key = { it.id }) { spool ->
                    FilterChip(
                        selected = spool.id == activeSpoolId,
                        onClick = { onUpdateDraft { it.copy(primarySpoolId = spool.id) } },
                        label = { Text("${spool.brand} ${spool.colorName}", maxLines = 1) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(
                    value = draft.gramsUsedText,
                    label = stringResource(R.string.quote_label_filament_g),
                    onChange = { v -> onUpdateDraft { it.copy(gramsUsedText = v) } },
                    modifier = Modifier.weight(1f).testTag(TestTags.INPUT_QUOTE_GRAMS),
                )
                NumberField(
                    value = draft.durationHoursText,
                    label = stringResource(R.string.quote_label_print_time_h),
                    onChange = { v -> onUpdateDraft { it.copy(durationHoursText = v) } },
                    modifier = Modifier.weight(1f).testTag(TestTags.INPUT_QUOTE_HOURS),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(
                    value = draft.printerWattsText,
                    label = stringResource(R.string.quote_label_watts),
                    onChange = { v -> onUpdateDraft { it.copy(printerWattsText = v) } },
                    modifier = Modifier.weight(1f),
                )
                NumberField(
                    value = draft.kwhRateText,
                    label = stringResource(R.string.quote_label_kwh_rate),
                    onChange = { v -> onUpdateDraft { it.copy(kwhRateText = v) } },
                    modifier = Modifier.weight(1f),
                )
            }
            NumberField(
                value = draft.failureBufferText,
                label = stringResource(R.string.quote_label_failure_pct),
                onChange = { v -> onUpdateDraft { it.copy(failureBufferText = v) } },
                modifier = Modifier.fillMaxWidth(),
            )
            if (isPro) {
                MultiSpoolSection(spools = spools, draft = draft, onUpdateDraft = onUpdateDraft)
            }
        }
    }
}

@Composable
private fun MultiSpoolSection(
    spools: List<FilamentSpool>,
    draft: QuoteDraft,
    onUpdateDraft: ((QuoteDraft) -> QuoteDraft) -> Unit,
) {
    val accentDefault = stringResource(R.string.quote_multispool_accent_default)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.quote_multispool_title),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                ProBadge(label = stringResource(R.string.badge_pro))
            }
            OutlinedButton(
                onClick = {
                    val second = spools.getOrNull(1) ?: spools.firstOrNull()
                    val alloc =
                        SpoolAllocation(
                            spoolId = second?.id ?: 0L,
                            spoolName = second?.let { "${it.brand} ${it.colorName}" } ?: accentDefault,
                            material = second?.material ?: FilamentMaterial.PLA,
                            gramsUsed = 25.0,
                            costPerKg = second?.costPerKg ?: 29.99,
                        )
                    onUpdateDraft { it.copy(extraAllocations = it.extraAllocations + alloc) }
                },
                modifier = Modifier.testTag(TestTags.BTN_ADD_MULTISPOOL),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Text(stringResource(R.string.vault_btn_add_spool), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        draft.extraAllocations.forEachIndexed { idx, alloc ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text =
                    stringResource(
                        R.string.quote_multispool_item_format,
                        alloc.spoolName,
                        alloc.gramsUsed.toInt(),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                IconButton(
                    onClick = {
                        onUpdateDraft {
                            it.copy(extraAllocations = it.extraAllocations.filterIndexed { i, _ -> i != idx })
                        }
                    },
                ) {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_remove_extra_spool),
                    )
                }
            }
        }
    }
}

@Composable
private fun CommercialQuoteCard(
    draft: QuoteDraft,
    batchRows: List<BatchTierRow>,
    onUpdateDraft: ((QuoteDraft) -> QuoteDraft) -> Unit,
) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.quote_commercial_title),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    ProBadge(label = stringResource(R.string.badge_pro))
                }
                Switch(
                    checked = draft.commercialMode,
                    onCheckedChange = { checked -> onUpdateDraft { it.copy(commercialMode = checked) } },
                    modifier = Modifier.testTag(TestTags.SWITCH_COMMERCIAL_MODE),
                )
            }
            if (draft.commercialMode) {
                CommercialFieldsGrid(draft = draft, onUpdateDraft = onUpdateDraft)
                if (batchRows.isNotEmpty()) {
                    HorizontalDivider()
                    Text(
                        stringResource(R.string.quote_batch_matrix_title),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    batchRows.forEach { row ->
                        KeyValueRow(
                            label =
                            stringResource(
                                R.string.quote_batch_row_label,
                                row.quantity,
                                row.discountPercent,
                                fmtUsd(row.unitPrice),
                            ),
                            value = fmtUsd(row.totalPrice),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommercialFieldsGrid(
    draft: QuoteDraft,
    onUpdateDraft: ((QuoteDraft) -> QuoteDraft) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = draft.customerName,
            onValueChange = { v -> onUpdateDraft { it.copy(customerName = v) } },
            label = { Text(stringResource(R.string.quote_label_customer)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField(
                value = draft.depreciationPerHourText,
                label = stringResource(R.string.quote_label_machine_hr),
                onChange = { v -> onUpdateDraft { it.copy(depreciationPerHourText = v) } },
                modifier = Modifier.weight(1f),
            )
            NumberField(
                value = draft.laborMinutesText,
                label = stringResource(R.string.quote_label_labor_min),
                onChange = { v -> onUpdateDraft { it.copy(laborMinutesText = v) } },
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField(
                value = draft.laborHourlyRateText,
                label = stringResource(R.string.quote_label_labor_hr),
                onChange = { v -> onUpdateDraft { it.copy(laborHourlyRateText = v) } },
                modifier = Modifier.weight(1f),
            )
            NumberField(
                value = draft.hardwareCostText,
                label = stringResource(R.string.quote_label_inserts),
                onChange = { v -> onUpdateDraft { it.copy(hardwareCostText = v) } },
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField(
                value = draft.marketplaceFeeText,
                label = stringResource(R.string.quote_label_fee_pct),
                onChange = { v -> onUpdateDraft { it.copy(marketplaceFeeText = v) } },
                modifier = Modifier.weight(1f),
            )
            NumberField(
                value = draft.profitMarginText,
                label = stringResource(R.string.quote_label_margin_pct),
                onChange = { v -> onUpdateDraft { it.copy(profitMarginText = v) } },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CommercialProPromoCard(onOpenSubscription: () -> Unit) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.quote_promo_title),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                ProBadge(label = stringResource(R.string.badge_pro))
            }
            Text(
                text = stringResource(R.string.quote_promo_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FilledTonalButton(
                onClick = onOpenSubscription,
                modifier = Modifier.testTag(TestTags.BTN_UNLOCK_PRO_BANNER),
            ) {
                Text(stringResource(R.string.action_explore_pro))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuoteBreakdownLegend(isCommercial: Boolean) {
    val entries =
        buildList {
            add(stringResource(R.string.quote_legend_filament) to ChartMaterial)
            add(stringResource(R.string.quote_legend_power) to ChartElectricity)
            add(stringResource(R.string.quote_legend_buffer) to ChartFailure)
            if (isCommercial) {
                add(stringResource(R.string.quote_legend_machine) to ChartDepreciation)
                add(stringResource(R.string.quote_legend_labor_fees) to ChartLabor)
                add(stringResource(R.string.quote_legend_profit) to ChartProfit)
            }
        }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        entries.forEach { (label, color) ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(8.dp).clip(CircleShape).background(color),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SavedQuoteRowCard(
    quote: SavedQuote,
    isFirst: Boolean,
    onLoad: () -> Unit,
    onDelete: () -> Unit,
) {
    IndustrialCard(
        modifier =
        Modifier
            .clickable(onClick = onLoad)
            .then(if (isFirst) Modifier.testTag(TestTags.CARD_SAVED_QUOTE_FIRST) else Modifier),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = quote.jobName,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                    stringResource(
                        R.string.quote_saved_row_subtitle,
                        quote.materialSummary,
                        quote.totalGrams.toInt(),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = fmtUsd(quote.suggestedPrice),
                style = SpoolMonoSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            IconButton(
                onClick = onDelete,
                modifier = if (isFirst) Modifier.testTag(TestTags.BTN_DELETE_QUOTE_FIRST) else Modifier,
            ) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_quote, quote.jobName),
                )
            }
        }
    }
}

@Composable
private fun NumberField(
    value: String,
    label: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier,
    )
}

private fun fmtUsd(amount: Double): String = String.format(Locale.US, "$%.2f", amount)
