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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
                Text("Saved Quotes", style = MaterialTheme.typography.titleMedium)
            }
            items(state.recentQuotes.take(8), key = { "quote_${it.id}" }) { quote ->
                SavedQuoteRowCard(
                    quote = quote,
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
                    text = if (isCommercial) "QUOTED UNIT PRICE" else "TRUE BASE PRINT COST",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (isCommercial) {
                    ProBadge(label = "${b.effectiveMarginPercent}% MARGIN")
                }
            }
            Text(
                text = String.format(Locale.US, "$%.2f", b.suggestedUnitPrice),
                style = SpoolMonoLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            QuoteBreakdownBar(breakdown = b)
            QuoteBreakdownLegend(isCommercial = isCommercial)
            KeyValueRow("Filament (${b.totalGrams.toInt()} g)", fmtUsd(b.materialCost))
            KeyValueRow("Electricity (${b.electricityKwh} kWh)", fmtUsd(b.electricityCost))
            KeyValueRow("Failure Buffer", fmtUsd(b.failureAllowanceCost))
            if (isCommercial) {
                KeyValueRow("Depreciation & Labor", fmtUsd(b.depreciationCost + b.laborCost))
                KeyValueRow("Extras & Platform Fee", fmtUsd(b.extrasCost + b.platformFeeCost))
                KeyValueRow("Net Profit / Unit", fmtUsd(b.netProfitPerUnit), highlightValue = true)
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
                Text("Save Quote", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            FilledTonalButton(
                onClick = onLogPrintAndDeduct,
                modifier = Modifier.weight(1f),
            ) {
                Text("Log & Deduct", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                    Text("Markdown", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    modifier = Modifier.weight(1f).testTag(TestTags.BTN_EXPORT_PDF),
                ) {
                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.padding(horizontal = 3.dp))
                    Text("PDF Invoice", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
            Text("Print Job & Filament", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = draft.jobName,
                onValueChange = { v -> onUpdateDraft { it.copy(jobName = v) } },
                label = { Text("Job Name") },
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
                    label = "Filament (g)",
                    onChange = { v -> onUpdateDraft { it.copy(gramsUsedText = v) } },
                    modifier = Modifier.weight(1f).testTag(TestTags.INPUT_QUOTE_GRAMS),
                )
                NumberField(
                    value = draft.durationHoursText,
                    label = "Print Time (h)",
                    onChange = { v -> onUpdateDraft { it.copy(durationHoursText = v) } },
                    modifier = Modifier.weight(1f).testTag(TestTags.INPUT_QUOTE_HOURS),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(
                    value = draft.printerWattsText,
                    label = "Watts (W)",
                    onChange = { v -> onUpdateDraft { it.copy(printerWattsText = v) } },
                    modifier = Modifier.weight(1f),
                )
                NumberField(
                    value = draft.kwhRateText,
                    label = "$/kWh",
                    onChange = { v -> onUpdateDraft { it.copy(kwhRateText = v) } },
                    modifier = Modifier.weight(1f),
                )
            }
            NumberField(
                value = draft.failureBufferText,
                label = "Failure Buffer (%)",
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
                    text = "Multi-Color Spools",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                ProBadge()
            }
            OutlinedButton(
                onClick = {
                    val second = spools.getOrNull(1) ?: spools.firstOrNull()
                    val alloc =
                        SpoolAllocation(
                            spoolId = second?.id ?: 0L,
                            spoolName = second?.let { "${it.brand} ${it.colorName}" } ?: "Accent Color",
                            material = second?.material ?: FilamentMaterial.PLA,
                            gramsUsed = 25.0,
                            costPerKg = second?.costPerKg ?: 29.99,
                        )
                    onUpdateDraft { it.copy(extraAllocations = it.extraAllocations + alloc) }
                },
                modifier = Modifier.testTag(TestTags.BTN_ADD_MULTISPOOL),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Text("Add Spool", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        draft.extraAllocations.forEachIndexed { idx, alloc ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${alloc.spoolName} · ${alloc.gramsUsed.toInt()} g",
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
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove extra spool")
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
                        text = "Commercial Quote Builder",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    ProBadge()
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
                    Text("Batch Quantity Discount Matrix", style = MaterialTheme.typography.titleSmall)
                    batchRows.forEach { row ->
                        KeyValueRow(
                            label = "${row.quantity}x (${row.discountPercent}% off) · ${fmtUsd(row.unitPrice)}/ea",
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
            label = { Text("Customer / Company Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField(
                value = draft.depreciationPerHourText,
                label = "Machine $/hr",
                onChange = { v -> onUpdateDraft { it.copy(depreciationPerHourText = v) } },
                modifier = Modifier.weight(1f),
            )
            NumberField(
                value = draft.laborMinutesText,
                label = "Labor (min)",
                onChange = { v -> onUpdateDraft { it.copy(laborMinutesText = v) } },
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField(
                value = draft.laborHourlyRateText,
                label = "Labor $/hr",
                onChange = { v -> onUpdateDraft { it.copy(laborHourlyRateText = v) } },
                modifier = Modifier.weight(1f),
            )
            NumberField(
                value = draft.hardwareCostText,
                label = "Inserts ($)",
                onChange = { v -> onUpdateDraft { it.copy(hardwareCostText = v) } },
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField(
                value = draft.marketplaceFeeText,
                label = "Fee (%)",
                onChange = { v -> onUpdateDraft { it.copy(marketplaceFeeText = v) } },
                modifier = Modifier.weight(1f),
            )
            NumberField(
                value = draft.profitMarginText,
                label = "Margin (%)",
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
                    text = "Commercial Quote & Batch Matrix",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                ProBadge()
            }
            Text(
                text =
                "Add printer depreciation, post-processing labor, hardware inserts, " +
                    "marketplace fees, multi-color spools, and branded PDF/Markdown quotes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FilledTonalButton(
                onClick = onOpenSubscription,
                modifier = Modifier.testTag(TestTags.BTN_UNLOCK_PRO_BANNER),
            ) {
                Text("Explore Pro Workshop")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuoteBreakdownLegend(isCommercial: Boolean) {
    val entries =
        buildList {
            add("Filament" to ChartMaterial)
            add("Power" to ChartElectricity)
            add("Buffer" to ChartFailure)
            if (isCommercial) {
                add("Machine" to ChartDepreciation)
                add("Labor/Fees" to ChartLabor)
                add("Profit" to ChartProfit)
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
                    modifier =
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color),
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
    onLoad: () -> Unit,
    onDelete: () -> Unit,
) {
    IndustrialCard(
        modifier = Modifier.clickable(onClick = onLoad),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = quote.jobName,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${quote.materialSummary} · ${quote.totalGrams.toInt()} g · Tap to load",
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
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete quote ${quote.jobName}")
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
