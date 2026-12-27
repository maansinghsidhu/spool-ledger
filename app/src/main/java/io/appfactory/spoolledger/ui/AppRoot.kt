package io.appfactory.spoolledger.ui

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.appfactory.spoolledger.BuildConfig
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.data.QuoteDocumentExporter
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.platform.DistributionInfo
import io.appfactory.spoolledger.ui.components.ProBadge
import io.appfactory.spoolledger.ui.components.TestTags
import io.appfactory.spoolledger.ui.screens.AddEditSpoolDialog
import io.appfactory.spoolledger.ui.screens.AuthScreen
import io.appfactory.spoolledger.ui.screens.DeductPrintDialog
import io.appfactory.spoolledger.ui.screens.DryLabScreen
import io.appfactory.spoolledger.ui.screens.PrivacyPolicyDialog
import io.appfactory.spoolledger.ui.screens.QuoteScreen
import io.appfactory.spoolledger.ui.screens.ReauthenticateForDeleteDialog
import io.appfactory.spoolledger.ui.screens.ScaleWeightDialog
import io.appfactory.spoolledger.ui.screens.SettingsScreen
import io.appfactory.spoolledger.ui.screens.SubscriptionScreen
import io.appfactory.spoolledger.ui.screens.TermsOfServiceDialog
import io.appfactory.spoolledger.ui.screens.VaultScreen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private enum class AppOverlay {
    NONE,
    AUTH,
    SUBSCRIPTION,
}

@Composable
fun AppRoot(
    viewModel: SpoolLedgerViewModel,
    initialShortcutAction: String? = null,
    onConsumeShortcutAction: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by rememberSaveable { mutableStateOf(SpoolTab.VAULT) }
    var overlay by rememberSaveable { mutableStateOf(AppOverlay.NONE) }
    var showAddSpoolDialog by rememberSaveable { mutableStateOf(false) }
    var editingSpoolId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deductingSpoolId by rememberSaveable { mutableStateOf<Long?>(null) }
    var scaleSpoolId by rememberSaveable { mutableStateOf<Long?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    viewModel.onAction(SpoolAction.RefreshEntitlements)
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(overlay) {
        if (overlay == AppOverlay.SUBSCRIPTION) {
            viewModel.onAction(SpoolAction.RefreshEntitlements)
        }
    }

    AppRootEffects(
        state = state,
        initialShortcutAction = initialShortcutAction,
        snackbarHostState = snackbarHostState,
        viewModel = viewModel,
        onConsumeShortcutAction = onConsumeShortcutAction,
        onSelectTab = { currentTab = it },
        onShowAddSpool = { showAddSpoolDialog = true },
        onDeductSpoolId = { deductingSpoolId = it },
    )

    BackHandler(enabled = overlay != AppOverlay.NONE) {
        overlay = AppOverlay.NONE
    }

    AppRootOverlayOrMain(
        overlay = overlay,
        currentTab = currentTab,
        state = state,
        viewModel = viewModel,
        context = context,
        scope = scope,
        snackbarHostState = snackbarHostState,
        onSelectTab = { currentTab = it },
        onChangeOverlay = { overlay = it },
        onAddSpool = { showAddSpoolDialog = true },
        onEditSpool = { editingSpoolId = it.id },
        onDeductSpool = { deductingSpoolId = it.id },
        onScaleSpool = { scaleSpoolId = it.id },
        modifier = modifier,
    )

    AppModalDialogs(
        showAddSpool = showAddSpoolDialog,
        editingSpool = state.spools.firstOrNull { it.id == editingSpoolId },
        deductingSpool = state.spools.firstOrNull { it.id == deductingSpoolId },
        scaleSpool = state.spools.firstOrNull { it.id == scaleSpoolId },
        state = state,
        viewModel = viewModel,
        onDismissAdd = { showAddSpoolDialog = false },
        onDismissEdit = { editingSpoolId = null },
        onDismissDeduct = { deductingSpoolId = null },
        onDismissScale = { scaleSpoolId = null },
    )
}

@Composable
private fun AppRootEffects(
    state: SpoolLedgerUiState,
    initialShortcutAction: String?,
    snackbarHostState: SnackbarHostState,
    viewModel: SpoolLedgerViewModel,
    onConsumeShortcutAction: () -> Unit,
    onSelectTab: (SpoolTab) -> Unit,
    onShowAddSpool: () -> Unit,
    onDeductSpoolId: (Long) -> Unit,
) {
    val context = LocalContext.current
    LaunchedEffect(initialShortcutAction, state.spools.isNotEmpty()) {
        when (initialShortcutAction) {
            "quote" -> {
                onSelectTab(SpoolTab.QUOTE)
                onConsumeShortcutAction()
            }
            "add_spool" -> {
                onShowAddSpool()
                onConsumeShortcutAction()
            }
            "deduct" ->
                state.spools.firstOrNull()?.let { firstSpool ->
                    onDeductSpoolId(firstSpool.id)
                    onConsumeShortcutAction()
                }
        }
    }

    LaunchedEffect(state.statusMessage, state.exportedBackupPayload) {
        val handledStatus = state.statusMessage
        val payload = state.exportedBackupPayload
        val msg = handledStatus?.asString(context)
        if (payload != null || msg != null) {
            try {
                if (payload != null) {
                    sharePlainText(
                        context = context,
                        subject = context.getString(R.string.share_backup_subject),
                        body = payload,
                    ) { errText ->
                        viewModel.onAction(SpoolAction.PostStatus(errText))
                    }
                }
                if (msg != null) {
                    snackbarHostState.showSnackbar(msg)
                }
            } finally {
                viewModel.onAction(SpoolAction.ClearHandledStatus(handledStatus, payload))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
private fun AppRootOverlayOrMain(
    overlay: AppOverlay,
    currentTab: SpoolTab,
    state: SpoolLedgerUiState,
    viewModel: SpoolLedgerViewModel,
    context: Context,
    scope: CoroutineScope,
    snackbarHostState: SnackbarHostState,
    onSelectTab: (SpoolTab) -> Unit,
    onChangeOverlay: (AppOverlay) -> Unit,
    onAddSpool: () -> Unit,
    onEditSpool: (FilamentSpool) -> Unit,
    onDeductSpool: (FilamentSpool) -> Unit,
    onScaleSpool: (FilamentSpool) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showSubscriptionPrivacy by rememberSaveable { mutableStateOf(false) }
    var showSubscriptionTerms by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
        when (overlay) {
            AppOverlay.AUTH ->
                AuthScreen(
                    accountState = state.accountState,
                    authFlow = state.authFlow,
                    isLiveFirebaseConfigured = state.authCapabilities.isLiveFirebaseConfigured,
                    onSignInWithGoogle = { viewModel.onAction(SpoolAction.SignInWithGoogle(it)) },
                    onSignInWithEmail = { email, pw -> viewModel.onAction(SpoolAction.SignInWithEmail(email, pw)) },
                    onCreateAccountWithEmail = { name, email, pw ->
                        viewModel.onAction(SpoolAction.CreateAccountWithEmail(name, email, pw))
                    },
                    onSendPasswordReset = { viewModel.onAction(SpoolAction.SendPasswordReset(it)) },
                    onClearMessages = { viewModel.onAction(SpoolAction.ClearAuthMessages) },
                    onContinueOffline = { onChangeOverlay(AppOverlay.NONE) },
                )
            AppOverlay.SUBSCRIPTION -> {
                SubscriptionScreen(
                    state = state,
                    onSelectPlan = { viewModel.onAction(SpoolAction.SelectPlan(it)) },
                    onPurchasePlan = { plan, activity ->
                        viewModel.onAction(SpoolAction.PurchasePlan(plan, activity))
                    },
                    onSetTier = { viewModel.onAction(SpoolAction.SetTier(it)) },
                    onRestorePurchases = { viewModel.onAction(SpoolAction.RestorePurchases) },
                    onManageSubscription = { openPlaySubscriptions(context, viewModel) },
                    onOpenPrivacyPolicy = { showSubscriptionPrivacy = true },
                    onOpenTerms = { showSubscriptionTerms = true },
                    onClose = { onChangeOverlay(AppOverlay.NONE) },
                )
                if (showSubscriptionPrivacy) {
                    PrivacyPolicyDialog(
                        onPostStatus = { viewModel.onAction(SpoolAction.PostStatus(it)) },
                        onDismiss = { showSubscriptionPrivacy = false },
                    )
                }
                if (showSubscriptionTerms) TermsOfServiceDialog { showSubscriptionTerms = false }
            }
            AppOverlay.NONE ->
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = { SpoolTopBar(isPro = state.isPro) },
                    floatingActionButton = {
                        if (currentTab == SpoolTab.VAULT) {
                            FloatingActionButton(
                                onClick = onAddSpool,
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.testTag(TestTags.FAB_ADD_SPOOL),
                            ) {
                                Icon(
                                    Icons.Outlined.Add,
                                    contentDescription = stringResource(R.string.cd_add_filament_spool),
                                )
                            }
                        }
                    },
                    bottomBar = { SpoolBottomNavBar(currentTab = currentTab, onSelect = onSelectTab) },
                ) { innerPadding ->
                    AppTabContent(
                        currentTab = currentTab,
                        state = state,
                        viewModel = viewModel,
                        context = context,
                        scope = scope,
                        onOpenAuth = { onChangeOverlay(AppOverlay.AUTH) },
                        onOpenSubscription = { onChangeOverlay(AppOverlay.SUBSCRIPTION) },
                        onAddSpool = onAddSpool,
                        onEditSpool = onEditSpool,
                        onDeductSpool = onDeductSpool,
                        onScaleSpool = onScaleSpool,
                        modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
                    )
                }
        }
        if (overlay != AppOverlay.NONE) {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().imePadding().padding(16.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpoolTopBar(isPro: Boolean) {
    CenterAlignedTopAppBar(
        title = { Text(stringResource(R.string.app_name), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        actions = {
            if (isPro) {
                ProBadge(label = stringResource(R.string.badge_pro))
            }
        },
    )
}

@Composable
private fun SpoolBottomNavBar(
    currentTab: SpoolTab,
    onSelect: (SpoolTab) -> Unit,
) {
    NavigationBar {
        SpoolTab.entries.forEach { tab ->
            val tabLabel = stringResource(tab.labelRes)
            NavigationBarItem(
                selected = currentTab == tab,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = tabLabel) },
                label = { Text(tabLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
    scope: CoroutineScope,
    onOpenAuth: () -> Unit,
    onOpenSubscription: () -> Unit,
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
                onSelectMaterial = { viewModel.onAction(SpoolAction.SelectMaterial(it)) },
                onDismissOnboarding = { viewModel.onAction(SpoolAction.DismissOnboarding) },
                onAddSpoolClick = onAddSpool,
                onEditSpoolClick = onEditSpool,
                onDeductClick = onDeductSpool,
                onScaleClick = onScaleSpool,
                modifier = modifier,
            )
        SpoolTab.QUOTE ->
            QuoteScreen(
                state = state,
                onUpdateDraft = { viewModel.onAction(SpoolAction.UpdateQuote(it)) },
                onLogPrintAndDeduct = { deductFromCurrentQuote(state, viewModel) },
                onSaveQuote = { viewModel.onAction(SpoolAction.SaveCurrentQuote) },
                onLoadSavedQuote = { viewModel.onAction(SpoolAction.LoadSavedQuote(it)) },
                onDeleteSavedQuote = { viewModel.onAction(SpoolAction.DeleteSavedQuote(it)) },
                onShareMarkdown = { shareQuoteMarkdown(context, state, viewModel) },
                onExportPdf = { shareQuotePdf(context, scope, state, viewModel) },
                onOpenSubscription = onOpenSubscription,
                modifier = modifier,
            )
        SpoolTab.DRY_AI ->
            DryLabScreen(
                state = state,
                onUpdateAdvisorPrompt = { viewModel.onAction(SpoolAction.UpdateAdvisorPrompt(it)) },
                onRunAiAdvisor = { viewModel.onAction(SpoolAction.RunAiAdvisor) },
                onLogDrying = { id, temp, hrs, rh, note ->
                    viewModel.onAction(SpoolAction.LogDrying(id, temp, hrs, rh, note))
                },
                onOpenSubscription = onOpenSubscription,
                modifier = modifier,
            )
        SpoolTab.SETTINGS ->
            SettingsScreen(
                state = state,
                onOpenAuth = onOpenAuth,
                onOpenSubscription = onOpenSubscription,
                onSyncNow = { viewModel.onAction(SpoolAction.SyncNow) },
                onSignOut = { viewModel.onAction(SpoolAction.SignOut) },
                onRequestDeleteAccount = { viewModel.onAction(SpoolAction.RequestDeleteAccount) },
                onSetTier = { viewModel.onAction(SpoolAction.SetTier(it)) },
                onSetDarkTheme = { viewModel.onAction(SpoolAction.SetDarkTheme(it)) },
                onSetDynamicColor = { viewModel.onAction(SpoolAction.SetDynamicColor(it)) },
                onSetHapticsEnabled = { viewModel.onAction(SpoolAction.SetHapticsEnabled(it)) },
                onSaveWorkshopDefaults = { kwh, w, brand ->
                    viewModel.onAction(SpoolAction.SaveWorkshopDefaults(kwh, w, brand))
                },
                onExportJson = { viewModel.onAction(SpoolAction.ExportBackup(asCsv = false)) },
                onExportCsv = { viewModel.onAction(SpoolAction.ExportBackup(asCsv = true)) },
                onImportJson = { viewModel.onAction(SpoolAction.ImportBackup(it)) },
                onClearCache = { clearLocalAppCache(context, scope, viewModel) },
                onRateApp = { openRateApp(context, viewModel) },
                onShareApp = { shareAppLink(context, viewModel) },
                onSendFeedback = { openFeedback(context, viewModel) },
                onPostStatus = { viewModel.onAction(SpoolAction.PostStatus(it)) },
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
    state: SpoolLedgerUiState,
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
                viewModel.onAction(SpoolAction.SaveSpool(it))
                onDismissAdd()
            },
        )
    }
    editingSpool?.let { spool ->
        AddEditSpoolDialog(
            initialSpool = spool,
            onDismiss = onDismissEdit,
            onSave = {
                viewModel.onAction(SpoolAction.SaveSpool(it))
                onDismissEdit()
            },
            onDelete = {
                viewModel.onAction(SpoolAction.DeleteSpool(it))
                onDismissEdit()
            },
        )
    }
    deductingSpool?.let { spool ->
        DeductPrintDialog(
            spool = spool,
            onDismiss = onDismissDeduct,
            onConfirm = { job, grams, hrs, cost ->
                viewModel.onAction(SpoolAction.DeductPrintJob(spool.id, job, grams, hrs, cost))
                onDismissDeduct()
            },
        )
    }
    scaleSpool?.let { spool ->
        ScaleWeightDialog(
            spool = spool,
            onDismiss = onDismissScale,
            onApply = { netGrams ->
                viewModel.onAction(SpoolAction.ApplyScaleWeight(spool.id, netGrams))
                onDismissScale()
            },
        )
    }
    if (state.authFlow.requiresReauthForDelete) {
        ReauthenticateForDeleteDialog(
            accountState = state.accountState,
            authFlow = state.authFlow,
            onReauthGoogle = { viewModel.onAction(SpoolAction.ReauthWithGoogleForDelete(it)) },
            onReauthEmail = { viewModel.onAction(SpoolAction.ReauthWithEmailForDelete(it)) },
            onDismiss = { viewModel.onAction(SpoolAction.DismissReauthPrompt) },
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
        viewModel.onAction(
            SpoolAction.DeductPrintJob(
                spoolId = primary.id,
                jobName = state.quoteDraft.jobName,
                gramsUsed = state.quoteBreakdown.totalGrams,
                durationHours = state.quoteDraft.durationHoursText.toDoubleOrNull() ?: 0.0,
                estimatedCost = state.quoteBreakdown.suggestedUnitPrice,
            ),
        )
    } else {
        viewModel.onAction(SpoolAction.PostStatus(UiText.Resource(R.string.status_add_spool_first)))
    }
}

private fun shareQuoteMarkdown(
    context: Context,
    state: SpoolLedgerUiState,
    viewModel: SpoolLedgerViewModel,
) {
    if (!state.isPro) return
    val md =
        QuoteDocumentExporter.buildMarkdownQuote(
            context = context,
            studioName = state.preferences.studioBrandName,
            customerName = state.quoteDraft.customerName,
            input = viewModel.currentCostInput(state),
            breakdown = state.quoteBreakdown,
        )
    sharePlainText(
        context = context,
        subject = context.getString(R.string.share_quote_subject, state.quoteDraft.jobName),
        body = md,
    ) {
        viewModel.onAction(SpoolAction.PostStatus(it))
    }
}

private fun shareQuotePdf(
    context: Context,
    scope: CoroutineScope,
    state: SpoolLedgerUiState,
    viewModel: SpoolLedgerViewModel,
) {
    if (!state.isPro) return
    val costInput = viewModel.currentCostInput(state)
    scope.launch {
        runCatching {
            val uri =
                withContext(Dispatchers.IO) {
                    QuoteDocumentExporter.writeQuotePdf(
                        context = context,
                        studioName = state.preferences.studioBrandName,
                        customerName = state.quoteDraft.customerName,
                        input = costInput,
                        breakdown = state.quoteBreakdown,
                    )
                }
            val intent =
                Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            context.startActivity(
                Intent.createChooser(intent, context.getString(R.string.share_quote_pdf_chooser)),
            )
        }.onFailure { err ->
            if (err is CancellationException) throw err
            viewModel.onAction(SpoolAction.PostStatus(UiText.Resource(R.string.err_no_pdf_app)))
        }
    }
}

private fun clearLocalAppCache(
    context: Context,
    scope: CoroutineScope,
    viewModel: SpoolLedgerViewModel,
) {
    scope.launch {
        withContext(Dispatchers.IO) {
            File(context.cacheDir, "quotes").listFiles()?.forEach { file ->
                if (file.name.endsWith(".pdf")) file.delete()
            }
            context.cacheDir.listFiles()?.forEach { file ->
                if (file.name.endsWith(".pdf")) file.delete()
            }
        }
        viewModel.onAction(SpoolAction.ClearAdvisorCache)
    }
}

private fun openPlaySubscriptions(
    context: Context,
    viewModel: SpoolLedgerViewModel,
) {
    val url = "https://play.google.com/store/account/subscriptions"
    openExternalUrl(
        context = context,
        url = url,
        fallbackMessage = UiText.Resource(R.string.msg_open_play_subscriptions),
    ) { msg ->
        viewModel.onAction(SpoolAction.PostStatus(msg))
    }
}

private fun openRateApp(
    context: Context,
    viewModel: SpoolLedgerViewModel,
) {
    val pkg = BuildConfig.APPLICATION_ID
    val target =
        if (DistributionInfo.IS_FOSS) {
            "https://github.com/maansinghsidhu/spool-ledger"
        } else {
            "https://play.google.com/store/apps/details?id=$pkg"
        }
    openExternalUrl(
        context = context,
        url = target,
        fallbackMessage = UiText.Resource(R.string.msg_thanks_supporting),
    ) { msg ->
        viewModel.onAction(SpoolAction.PostStatus(msg))
    }
}

private fun shareAppLink(
    context: Context,
    viewModel: SpoolLedgerViewModel,
) {
    val msg = context.getString(R.string.share_app_message)
    sharePlainText(context, context.getString(R.string.share_app_subject), msg) {
        viewModel.onAction(SpoolAction.PostStatus(it))
    }
}

private fun openFeedback(
    context: Context,
    viewModel: SpoolLedgerViewModel,
) {
    openExternalUrl(
        context = context,
        url = "https://github.com/maansinghsidhu/spool-ledger/issues",
        fallbackMessage = UiText.Resource(R.string.msg_feedback_github),
    ) { msg ->
        viewModel.onAction(SpoolAction.PostStatus(msg))
    }
}

private fun sharePlainText(
    context: Context,
    subject: String,
    body: String,
    onError: (UiText) -> Unit,
) {
    runCatching {
        val intent =
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
            }
        context.startActivity(Intent.createChooser(intent, subject))
    }.onFailure {
        onError(UiText.Resource(R.string.err_no_sharing_app))
    }
}
