package io.appfactory.spoolledger.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.appfactory.spoolledger.data.QuoteDocumentExporter
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.ui.components.ProBadge
import io.appfactory.spoolledger.ui.components.TestTags
import io.appfactory.spoolledger.ui.screens.AddEditSpoolDialog
import io.appfactory.spoolledger.ui.screens.DeductPrintDialog
import io.appfactory.spoolledger.ui.screens.DryLabScreen
import io.appfactory.spoolledger.ui.screens.QuoteScreen
import io.appfactory.spoolledger.ui.screens.ScaleWeightDialog
import io.appfactory.spoolledger.ui.screens.SettingsScreen
import io.appfactory.spoolledger.ui.screens.VaultScreen

enum class SpoolTab(
    val label: String,
    val icon: ImageVector,
    val testTag: String,
) {
    VAULT("Vault", Icons.Outlined.Inventory2, TestTags.NAV_VAULT),
    QUOTE("Quote", Icons.Outlined.Calculate, TestTags.NAV_QUOTE),
    DRY_AI("Dry & AI", Icons.Outlined.AutoAwesome, TestTags.NAV_DRY_AI),
    SETTINGS("Settings", Icons.Outlined.Settings, TestTags.NAV_SETTINGS),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(
    viewModel: SpoolLedgerViewModel,
    initialShortcutAction: String? = null,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by rememberSaveable { mutableStateOf(SpoolTab.VAULT) }
    var showAddSpoolDialog by rememberSaveable { mutableStateOf(false) }
    var editingSpool by remember { mutableStateOf<FilamentSpool?>(null) }
    var deductingSpool by remember { mutableStateOf<FilamentSpool?>(null) }
    var scaleSpool by remember { mutableStateOf<FilamentSpool?>(null) }

    LaunchedEffect(initialShortcutAction, state.spools.size) {
        when (initialShortcutAction) {
            "quote" -> currentTab = SpoolTab.QUOTE
            "add_spool" -> showAddSpoolDialog = true
            "deduct" -> state.spools.firstOrNull()?.let { deductingSpool = it }
        }
    }

    LaunchedEffect(state.statusMessage, state.exportedBackupPayload) {
        state.exportedBackupPayload?.let { payload ->
            sharePlainText(context, "SpoolLedger Inventory Backup", payload)
        }
        state.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusAndPayload()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("SpoolLedger", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                actions = {
                    if (state.isPro) {
                        ProBadge(label = "PRO")
                    }
                },
            )
        },
        floatingActionButton = {
            if (currentTab == SpoolTab.VAULT) {
                FloatingActionButton(
                    onClick = { showAddSpoolDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag(TestTags.FAB_ADD_SPOOL),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add Filament Spool")
                }
            }
        },
        bottomBar = {
            SpoolBottomNavBar(currentTab = currentTab, onSelect = { currentTab = it })
        },
    ) { innerPadding ->
        AppTabContent(
            currentTab = currentTab,
            state = state,
            viewModel = viewModel,
            context = context,
            onOpenSettings = { currentTab = SpoolTab.SETTINGS },
            onAddSpool = { showAddSpoolDialog = true },
            onEditSpool = { editingSpool = it },
            onDeductSpool = { deductingSpool = it },
            onScaleSpool = { scaleSpool = it },
            modifier = Modifier.padding(innerPadding),
        )
    }

    AppModalDialogs(
        showAddSpool = showAddSpoolDialog,
        editingSpool = editingSpool,
        deductingSpool = deductingSpool,
        scaleSpool = scaleSpool,
        viewModel = viewModel,
        onDismissAdd = { showAddSpoolDialog = false },
        onDismissEdit = { editingSpool = null },
        onDismissDeduct = { deductingSpool = null },
        onDismissScale = { scaleSpool = null },
    )
}

@Composable
private fun SpoolBottomNavBar(
    currentTab: SpoolTab,
    onSelect: (SpoolTab) -> Unit,
) {
    NavigationBar {
        SpoolTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = currentTab == tab,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag(tab.testTag),
            )
        }
    }
}

@Composable
private fun AppTabContent(
    currentTab: SpoolTab,
    state: SpoolLedgerUiState,
    viewModel: SpoolLedgerViewModel,
    context: Context,
    onOpenSettings: () -> Unit,
    onAddSpool: () -> Unit,
    onEditSpool: (FilamentSpool) -> Unit,
    onDeductSpool: (FilamentSpool) -> Unit,
    onScaleSpool: (FilamentSpool) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (currentTab) {
        SpoolTab.VAULT ->
            VaultScreen(
                state = state,
                onSelectMaterial = viewModel::selectMaterialFilter,
                onDismissOnboarding = { viewModel.updatePreferences(dismissOnboarding = true) },
                onAddSpoolClick = onAddSpool,
                onEditSpoolClick = onEditSpool,
                onDeductClick = onDeductSpool,
                onScaleClick = onScaleSpool,
                modifier = modifier,
            )
        SpoolTab.QUOTE ->
            QuoteScreen(
                state = state,
                onUpdateDraft = viewModel::updateQuoteDraft,
                onLogPrintAndDeduct = { deductFromCurrentQuote(state, viewModel) },
                onSaveQuote = viewModel::saveCurrentQuote,
                onShareMarkdown = { shareQuoteMarkdown(context, state, viewModel) },
                onExportPdf = { shareQuotePdf(context, state, viewModel) },
                onOpenProPreview = onOpenSettings,
                modifier = modifier,
            )
        SpoolTab.DRY_AI ->
            DryLabScreen(
                state = state,
                onUpdateAdvisorPrompt = viewModel::updateAdvisorPrompt,
                onRunAiAdvisor = viewModel::runAiAdvisor,
                onLogDrying = viewModel::logDryingSession,
                onOpenProPreview = onOpenSettings,
                modifier = modifier,
            )
        SpoolTab.SETTINGS ->
            SettingsScreen(
                state = state,
                onSetTier = viewModel::setPreviewTier,
                onSetDarkTheme = { viewModel.updatePreferences(darkTheme = it) },
                onSetDynamicColor = { viewModel.updatePreferences(dynamicColor = it) },
                onSaveWorkshopDefaults = { kwh, w, brand ->
                    viewModel.updatePreferences(kwhRate = kwh, watts = w, studioName = brand)
                },
                onExportJson = { viewModel.triggerBackupExport(asCsv = false) },
                onExportCsv = { viewModel.triggerBackupExport(asCsv = true) },
                onImportJson = viewModel::importJsonBackup,
                onToggleAccount = viewModel::toggleAccountSignIn,
                modifier = modifier,
            )
    }
}

@Composable
private fun AppModalDialogs(
    showAddSpool: Boolean,
    editingSpool: FilamentSpool?,
    deductingSpool: FilamentSpool?,
    scaleSpool: FilamentSpool?,
    viewModel: SpoolLedgerViewModel,
    onDismissAdd: () -> Unit,
    onDismissEdit: () -> Unit,
    onDismissDeduct: () -> Unit,
    onDismissScale: () -> Unit,
) {
    if (showAddSpool) {
        AddEditSpoolDialog(
            initialSpool = null,
            onDismiss = onDismissAdd,
            onSave = {
                viewModel.saveSpool(it)
                onDismissAdd()
            },
        )
    }
    editingSpool?.let { spool ->
        AddEditSpoolDialog(
            initialSpool = spool,
            onDismiss = onDismissEdit,
            onSave = {
                viewModel.saveSpool(it)
                onDismissEdit()
            },
            onDelete = {
                viewModel.deleteSpool(it)
                onDismissEdit()
            },
        )
    }
    deductingSpool?.let { spool ->
        DeductPrintDialog(
            spool = spool,
            onDismiss = onDismissDeduct,
            onConfirm = { job, grams, hrs, cost ->
                viewModel.deductPrintJob(spool.id, job, grams, hrs, cost)
                onDismissDeduct()
            },
        )
    }
    scaleSpool?.let { spool ->
        ScaleWeightDialog(
            spool = spool,
            onDismiss = onDismissScale,
            onApply = { netGrams ->
                viewModel.applyScaleWeight(spool.id, netGrams)
                onDismissScale()
            },
        )
    }
}

private fun deductFromCurrentQuote(
    state: SpoolLedgerUiState,
    viewModel: SpoolLedgerViewModel,
) {
    val primary =
        state.spools.firstOrNull { it.id == state.quoteDraft.primarySpoolId }
            ?: state.spools.firstOrNull()
    if (primary != null) {
        viewModel.deductPrintJob(
            spoolId = primary.id,
            jobName = state.quoteDraft.jobName,
            gramsUsed = state.quoteBreakdown.totalGrams,
            durationHours = state.quoteDraft.durationHoursText.toDoubleOrNull() ?: 0.0,
            estimatedCost = state.quoteBreakdown.suggestedUnitPrice,
        )
    }
}

private fun shareQuoteMarkdown(
    context: Context,
    state: SpoolLedgerUiState,
    viewModel: SpoolLedgerViewModel,
) {
    val md =
        QuoteDocumentExporter.buildMarkdownQuote(
            studioName = state.preferences.studioBrandName,
            customerName = state.quoteDraft.customerName,
            input = viewModel.currentCostInput(),
            breakdown = state.quoteBreakdown,
        )
    sharePlainText(context, "${state.quoteDraft.jobName} Quote", md)
}

private fun shareQuotePdf(
    context: Context,
    state: SpoolLedgerUiState,
    viewModel: SpoolLedgerViewModel,
) {
    runCatching {
        val uri =
            QuoteDocumentExporter.writeQuotePdf(
                context = context,
                studioName = state.preferences.studioBrandName,
                customerName = state.quoteDraft.customerName,
                input = viewModel.currentCostInput(),
                breakdown = state.quoteBreakdown,
            )
        val intent =
            Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        context.startActivity(Intent.createChooser(intent, "Share Quote PDF"))
    }
}

private fun sharePlainText(
    context: Context,
    subject: String,
    body: String,
) {
    runCatching {
        val intent =
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
            }
        context.startActivity(Intent.createChooser(intent, subject))
    }
}
