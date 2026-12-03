package io.appfactory.spoolledger.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.appfactory.spoolledger.AppContainer
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.data.AppPreferences
import io.appfactory.spoolledger.data.AppPreferencesRepository
import io.appfactory.spoolledger.data.SpoolRepository
import io.appfactory.spoolledger.domain.AiAdvisorRepository
import io.appfactory.spoolledger.domain.DryingLogEntry
import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.domain.PrintCostEngine
import io.appfactory.spoolledger.domain.PrintCostInput
import io.appfactory.spoolledger.domain.PrintJobRecord
import io.appfactory.spoolledger.domain.SavedQuote
import io.appfactory.spoolledger.platform.AccountAuthRepository
import io.appfactory.spoolledger.platform.AccountState
import io.appfactory.spoolledger.platform.AppTier
import io.appfactory.spoolledger.platform.CloudSyncRepository
import io.appfactory.spoolledger.platform.CloudSyncState
import io.appfactory.spoolledger.platform.EntitlementRepository
import io.appfactory.spoolledger.platform.EntitlementSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class LocalUiState(
    val materialFilter: FilamentMaterial? = null,
    val quoteDraft: QuoteDraft = QuoteDraft(),
    val advisor: AdvisorUiState = AdvisorUiState(),
    val authFlow: AuthUiState = AuthUiState(),
    val statusMessage: UiText? = null,
    val exportedBackupPayload: String? = null,
)

private data class DataSnapshot(
    val spools: List<FilamentSpool>,
    val jobs: List<PrintJobRecord>,
    val quotes: List<SavedQuote>,
    val logs: List<DryingLogEntry>,
)

private data class PlatformSnapshot(
    val tier: AppTier,
    val source: EntitlementSource,
    val account: AccountState,
    val syncState: CloudSyncState,
    val prefs: AppPreferences,
)

class SpoolLedgerViewModel(
    private val spoolRepository: SpoolRepository,
    private val preferencesRepository: AppPreferencesRepository,
    entitlementRepository: EntitlementRepository,
    private val accountAuthRepository: AccountAuthRepository,
    cloudSyncRepository: CloudSyncRepository,
    private val aiAdvisorRepository: AiAdvisorRepository,
) : ViewModel() {
    private val localState = MutableStateFlow(LocalUiState())
    private val accountCoordinator =
        SpoolAccountCoordinator(accountAuthRepository, cloudSyncRepository, localState)
    private val dataExecutor =
        SpoolDataActionExecutor(
            spoolRepository,
            preferencesRepository,
            entitlementRepository,
            aiAdvisorRepository,
            localState,
        )

    private val dataFlow =
        combine(
            spoolRepository.spools,
            spoolRepository.recentPrintJobs,
            spoolRepository.recentQuotes,
            spoolRepository.recentDryingLogs,
        ) { spools, jobs, quotes, logs ->
            DataSnapshot(spools, jobs, quotes, logs)
        }

    private val platformFlow =
        combine(
            entitlementRepository.tier,
            entitlementRepository.source,
            accountAuthRepository.accountState,
            cloudSyncRepository.syncState,
            preferencesRepository.preferences,
        ) { tier, source, account, syncState, prefs ->
            PlatformSnapshot(tier, source, account, syncState, prefs)
        }

    val uiState: StateFlow<SpoolLedgerUiState> =
        combine(dataFlow, platformFlow, localState) { data, platform, local ->
            val isPro = platform.tier == AppTier.PRO
            val effectiveDraft =
                if (!isPro) {
                    local.quoteDraft.copy(commercialMode = false, extraAllocations = emptyList())
                } else {
                    local.quoteDraft
                }
            val effectiveAdvisor = if (isPro) local.advisor else AdvisorUiState()
            val input = buildCostInput(effectiveDraft, data.spools, isPro)
            SpoolLedgerUiState(
                spools = data.spools,
                recentPrintJobs = data.jobs,
                recentQuotes = data.quotes,
                recentDryingLogs = data.logs,
                selectedMaterialFilter = local.materialFilter,
                tier = platform.tier,
                entitlementSource = platform.source,
                isBillingLive = entitlementRepository.isBillingLive,
                accountState = platform.account,
                authCapabilities = accountAuthRepository.capabilities,
                cloudSyncState = platform.syncState,
                authFlow = local.authFlow,
                preferences = platform.prefs,
                quoteDraft = effectiveDraft,
                quoteBreakdown = PrintCostEngine.calculate(input),
                advisor = effectiveAdvisor,
                advisorEngineDescription = aiAdvisorRepository.engineDescription,
                statusMessage = local.statusMessage,
                exportedBackupPayload = local.exportedBackupPayload,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue =
            SpoolLedgerUiState(
                authCapabilities = accountAuthRepository.capabilities,
                advisorEngineDescription = aiAdvisorRepository.engineDescription,
            ),
        )

    init {
        viewModelScope.launch {
            spoolRepository.seedIfEmpty()
            val prefs = preferencesRepository.preferences.first()
            localState.update { state ->
                state.copy(
                    quoteDraft =
                    state.quoteDraft.copy(
                        kwhRateText = prefs.defaultKwhRate.toString(),
                        printerWattsText = prefs.defaultPrinterWatts.toInt().toString(),
                    ),
                )
            }
        }
    }

    fun onAction(action: SpoolAction) {
        when (action) {
            is SpoolAction.SelectMaterial -> localState.update { it.copy(materialFilter = action.material) }
            is SpoolAction.UpdateQuote -> localState.update { it.copy(quoteDraft = action.transform(it.quoteDraft)) }
            is SpoolAction.UpdateAdvisorPrompt ->
                localState.update { it.copy(advisor = it.advisor.copy(prompt = action.prompt)) }
            is SpoolAction.ClearStatus ->
                localState.update { it.copy(statusMessage = null, exportedBackupPayload = null) }
            is SpoolAction.ClearAuthMessages ->
                localState.update { it.copy(authFlow = it.authFlow.copy(errorMessage = null, infoMessage = null)) }
            is SpoolAction.DismissReauthPrompt ->
                localState.update {
                    it.copy(
                        authFlow =
                        it.authFlow.copy(
                            requiresReauthForDelete = false,
                            reauthPromptMessage = null,
                            reauthErrorMessage = null,
                        ),
                    )
                }
            is SpoolAction.ClearAdvisorCache ->
                localState.update {
                    it.copy(
                        advisor = AdvisorUiState(),
                        statusMessage = UiText.Resource(R.string.status_cleared_cache),
                    )
                }
            is SpoolAction.PostStatus -> localState.update { it.copy(statusMessage = action.message) }
            is SpoolAction.LoadSavedQuote -> loadSavedQuote(action.quote)
            else -> dispatchAsyncAction(action)
        }
    }

    fun currentCostInput(): PrintCostInput {
        val state = uiState.value
        return buildCostInput(state.quoteDraft, state.spools, state.isPro)
    }

    private fun loadSavedQuote(quote: SavedQuote) {
        localState.update { state ->
            state.copy(
                quoteDraft =
                state.quoteDraft.copy(
                    jobName = quote.jobName,
                    customerName = quote.customerName,
                    gramsUsedText = quote.totalGrams.toInt().toString(),
                    durationHoursText = quote.durationHours.toString(),
                    profitMarginText = quote.marginPercent.toInt().toString(),
                    commercialMode = quote.commercialMode && uiState.value.isPro,
                ),
                statusMessage = UiText.Resource(R.string.status_loaded_quote, listOf(quote.jobName)),
            )
        }
    }

    private fun dispatchAsyncAction(action: SpoolAction) {
        val snapshot = uiState.value
        viewModelScope.launch {
            when (action) {
                is SpoolAction.SignInWithGoogle,
                is SpoolAction.SignInWithEmail,
                is SpoolAction.CreateAccountWithEmail,
                is SpoolAction.SendPasswordReset,
                is SpoolAction.SignOut,
                is SpoolAction.SyncNow,
                is SpoolAction.RequestDeleteAccount,
                is SpoolAction.ReauthWithGoogleForDelete,
                is SpoolAction.ReauthWithEmailForDelete,
                -> accountCoordinator.handle(action, snapshot)
                else -> dataExecutor.handleDataAndPrefs(action, snapshot)
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    SpoolLedgerViewModel(
                        spoolRepository = container.spoolRepository,
                        preferencesRepository = container.preferencesRepository,
                        entitlementRepository = container.entitlementRepository,
                        accountAuthRepository = container.accountAuthRepository,
                        cloudSyncRepository = container.cloudSyncRepository,
                        aiAdvisorRepository = container.aiAdvisorRepository,
                    ) as T
            }
    }
}
