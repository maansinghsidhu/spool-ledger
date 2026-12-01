package io.appfactory.spoolledger.ui

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.appfactory.spoolledger.AppContainer
import io.appfactory.spoolledger.data.AppPreferences
import io.appfactory.spoolledger.data.AppPreferencesRepository
import io.appfactory.spoolledger.data.SpoolRepository
import io.appfactory.spoolledger.domain.AiAdvisorRepository
import io.appfactory.spoolledger.domain.AiAdvisorRequest
import io.appfactory.spoolledger.domain.AiAdvisorResponse
import io.appfactory.spoolledger.domain.DryingLogEntry
import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.domain.PrintCostBreakdown
import io.appfactory.spoolledger.domain.PrintCostEngine
import io.appfactory.spoolledger.domain.PrintCostInput
import io.appfactory.spoolledger.domain.PrintJobRecord
import io.appfactory.spoolledger.domain.SavedQuote
import io.appfactory.spoolledger.domain.SpoolAllocation
import io.appfactory.spoolledger.platform.AccountAuthRepository
import io.appfactory.spoolledger.platform.AccountState
import io.appfactory.spoolledger.platform.AppTier
import io.appfactory.spoolledger.platform.EntitlementRepository
import io.appfactory.spoolledger.platform.EntitlementSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuoteDraft(
    val jobName: String = "Gridfinity 3x4 Bin",
    val customerName: String = "",
    val primarySpoolId: Long? = null,
    val gramsUsedText: String = "85",
    val extraAllocations: List<SpoolAllocation> = emptyList(),
    val durationHoursText: String = "3.5",
    val printerWattsText: String = "180",
    val kwhRateText: String = "0.16",
    val failureBufferText: String = "10",
    val commercialMode: Boolean = false,
    val depreciationPerHourText: String = "0.45",
    val laborMinutesText: String = "15",
    val laborHourlyRateText: String = "25",
    val hardwareCostText: String = "1.50",
    val packagingCostText: String = "0.75",
    val marketplaceFeeText: String = "12",
    val profitMarginText: String = "40",
)

data class AdvisorUiState(
    val prompt: String = "",
    val isLoading: Boolean = false,
    val response: AiAdvisorResponse? = null,
    val error: String? = null,
)

data class SpoolLedgerUiState(
    val spools: List<FilamentSpool> = emptyList(),
    val recentPrintJobs: List<PrintJobRecord> = emptyList(),
    val recentQuotes: List<SavedQuote> = emptyList(),
    val recentDryingLogs: List<DryingLogEntry> = emptyList(),
    val selectedMaterialFilter: FilamentMaterial? = null,
    val tier: AppTier = AppTier.FREE,
    val entitlementSource: EntitlementSource = EntitlementSource.DEFAULT_FREE,
    val isBillingLive: Boolean = false,
    val accountState: AccountState = AccountState.SignedOut,
    val preferences: AppPreferences = AppPreferences(),
    val quoteDraft: QuoteDraft = QuoteDraft(),
    val quoteBreakdown: PrintCostBreakdown =
        PrintCostEngine.calculate(PrintCostInput(allocations = emptyList(), printDurationHours = 0.0)),
    val advisor: AdvisorUiState = AdvisorUiState(),
    val advisorEngineDescription: String = "",
    val statusMessage: String? = null,
    val exportedBackupPayload: String? = null,
) {
    val isPro: Boolean get() = tier == AppTier.PRO

    val filteredSpools: List<FilamentSpool>
        get() =
            if (selectedMaterialFilter == null) {
                spools
            } else {
                spools.filter { it.material == selectedMaterialFilter }
            }

    val totalRemainingKg: Double get() = spools.sumOf { it.remainingGrams } / 1000.0

    val lowSpoolCount: Int get() = spools.count { it.isLow }
}

sealed interface SpoolAction {
    data class SelectMaterial(val material: FilamentMaterial?) : SpoolAction

    data class UpdateQuote(val transform: (QuoteDraft) -> QuoteDraft) : SpoolAction

    data class SaveSpool(val spool: FilamentSpool) : SpoolAction

    data class DeleteSpool(val spoolId: Long) : SpoolAction

    data class ApplyScaleWeight(val spoolId: Long, val newRemainingGrams: Double) : SpoolAction

    data class DeductPrintJob(
        val spoolId: Long,
        val jobName: String,
        val gramsUsed: Double,
        val durationHours: Double,
        val estimatedCost: Double,
    ) : SpoolAction

    data object SaveCurrentQuote : SpoolAction

    data class LogDrying(
        val spoolId: Long,
        val tempC: Int,
        val durationHours: Double,
        val humidityPct: Int,
        val notes: String,
    ) : SpoolAction

    data class UpdateAdvisorPrompt(val prompt: String) : SpoolAction

    data object RunAiAdvisor : SpoolAction

    data class SetTier(val tier: AppTier) : SpoolAction

    data class SetDarkTheme(val mode: String) : SpoolAction

    data class SetDynamicColor(val enabled: Boolean) : SpoolAction

    data object DismissOnboarding : SpoolAction

    data class SaveWorkshopDefaults(
        val kwhRate: Double,
        val watts: Double,
        val studioName: String,
    ) : SpoolAction

    data class ExportBackup(val asCsv: Boolean) : SpoolAction

    data class ImportBackup(val rawJson: String) : SpoolAction

    data class ToggleSignIn(val activity: Activity?) : SpoolAction

    data object ClearStatus : SpoolAction
}

private data class LocalUiState(
    val materialFilter: FilamentMaterial? = null,
    val quoteDraft: QuoteDraft = QuoteDraft(),
    val advisor: AdvisorUiState = AdvisorUiState(),
    val statusMessage: String? = null,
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
    val prefs: AppPreferences,
)

class SpoolLedgerViewModel(
    private val spoolRepository: SpoolRepository,
    private val preferencesRepository: AppPreferencesRepository,
    private val entitlementRepository: EntitlementRepository,
    private val accountAuthRepository: AccountAuthRepository,
    private val aiAdvisorRepository: AiAdvisorRepository,
) : ViewModel() {
    private val localState = MutableStateFlow(LocalUiState())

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
            preferencesRepository.preferences,
        ) { tier, source, account, prefs ->
            PlatformSnapshot(tier, source, account, prefs)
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
            initialValue = SpoolLedgerUiState(advisorEngineDescription = aiAdvisorRepository.engineDescription),
        )

    init {
        viewModelScope.launch { spoolRepository.seedIfEmpty() }
    }

    fun onAction(action: SpoolAction) {
        when (action) {
            is SpoolAction.SelectMaterial -> localState.update { it.copy(materialFilter = action.material) }
            is SpoolAction.UpdateQuote -> localState.update { it.copy(quoteDraft = action.transform(it.quoteDraft)) }
            is SpoolAction.UpdateAdvisorPrompt ->
                localState.update { it.copy(advisor = it.advisor.copy(prompt = action.prompt)) }
            is SpoolAction.ClearStatus ->
                localState.update { it.copy(statusMessage = null, exportedBackupPayload = null) }
            is SpoolAction.RunAiAdvisor -> runAiAdvisor()
            is SpoolAction.SaveCurrentQuote -> saveCurrentQuote()
            else -> handleAsyncAction(action)
        }
    }

    fun currentCostInput(): PrintCostInput {
        val state = uiState.value
        return buildCostInput(state.quoteDraft, state.spools, state.isPro)
    }

    private fun handleAsyncAction(action: SpoolAction) {
        viewModelScope.launch {
            when (action) {
                is SpoolAction.SaveSpool -> {
                    spoolRepository.upsertSpool(action.spool)
                    postStatus("Saved ${action.spool.brand} ${action.spool.colorName}")
                }
                is SpoolAction.DeleteSpool -> {
                    spoolRepository.deleteSpool(action.spoolId)
                    postStatus("Spool removed from vault")
                }
                is SpoolAction.ApplyScaleWeight -> {
                    spoolRepository.updateSpoolRemainingGrams(action.spoolId, action.newRemainingGrams)
                    postStatus("Updated spool weight to ${action.newRemainingGrams.toInt()} g")
                }
                is SpoolAction.DeductPrintJob -> {
                    val ok =
                        spoolRepository.logPrintJobAndDeduct(
                            action.spoolId,
                            action.jobName,
                            action.gramsUsed,
                            action.durationHours,
                            action.estimatedCost,
                        )
                    postStatus(
                        if (ok) "Deducted ${action.gramsUsed.toInt()} g for ${action.jobName}" else "Select a spool",
                    )
                }
                is SpoolAction.LogDrying -> {
                    if (!uiState.value.isPro) {
                        postStatus("Enable Pro Preview to log drying cycles")
                    } else {
                        spoolRepository.logDryingSession(
                            action.spoolId,
                            action.tempC,
                            action.durationHours,
                            action.humidityPct,
                            action.notes,
                        )
                        postStatus("Logged ${action.tempC}C drying cycle (${action.humidityPct}% RH)")
                    }
                }
                else -> handleSettingsAction(action)
            }
        }
    }

    private suspend fun handleSettingsAction(action: SpoolAction) {
        when (action) {
            is SpoolAction.SetTier -> {
                entitlementRepository.setPreviewTier(action.tier)
                if (action.tier == AppTier.FREE) {
                    localState.update {
                        it.copy(
                            quoteDraft = it.quoteDraft.copy(commercialMode = false, extraAllocations = emptyList()),
                            advisor = AdvisorUiState(),
                        )
                    }
                }
                postStatus(if (action.tier == AppTier.PRO) "Pro Preview enabled" else "Switched to Free tier")
            }
            is SpoolAction.SetDarkTheme -> preferencesRepository.setDarkThemeOverride(action.mode)
            is SpoolAction.SetDynamicColor -> preferencesRepository.setDynamicColor(action.enabled)
            is SpoolAction.DismissOnboarding -> preferencesRepository.dismissOnboarding()
            is SpoolAction.SaveWorkshopDefaults -> {
                preferencesRepository.updateWorkshopDefaults(action.kwhRate, action.watts, action.studioName)
                postStatus("Workshop defaults updated")
            }
            is SpoolAction.ExportBackup -> {
                val payload =
                    if (action.asCsv) spoolRepository.exportSpoolsToCsv() else spoolRepository.exportSpoolsToJson()
                localState.update {
                    it.copy(
                        exportedBackupPayload = payload,
                        statusMessage = if (action.asCsv) "CSV inventory ready" else "JSON backup ready",
                    )
                }
            }
            is SpoolAction.ImportBackup -> {
                spoolRepository.importSpoolsFromJson(action.rawJson).fold(
                    onSuccess = { count -> postStatus("Imported $count spool(s) into vault") },
                    onFailure = { postStatus("Invalid JSON backup format") },
                )
            }
            is SpoolAction.ToggleSignIn -> {
                if (uiState.value.accountState is AccountState.SignedIn) {
                    accountAuthRepository.signOut()
                    postStatus("Signed out")
                } else {
                    accountAuthRepository.signIn(action.activity)
                    postStatus("Signed in")
                }
            }
            else -> Unit
        }
    }

    private fun saveCurrentQuote() {
        val state = uiState.value
        val draft = state.quoteDraft
        val b = state.quoteBreakdown
        val spool = resolvePrimarySpool(draft, state.spools)
        val summary = spool?.let { "${it.material.displayName} · ${it.colorName}" } ?: "Custom Filament"
        viewModelScope.launch {
            spoolRepository.saveQuote(
                SavedQuote(
                    jobName = draft.jobName.trim().ifEmpty { "3D Print Quote" },
                    customerName = draft.customerName.trim(),
                    materialSummary = summary,
                    totalGrams = b.totalGrams,
                    durationHours = draft.durationHoursText.toDoubleOrNull() ?: 0.0,
                    baseProductionCost = b.baseProductionCost,
                    suggestedPrice = b.suggestedUnitPrice,
                    marginPercent = b.effectiveMarginPercent,
                    commercialMode = draft.commercialMode && state.isPro,
                    createdAtEpochMs = System.currentTimeMillis(),
                ),
            )
            postStatus("Saved quote for ${draft.jobName.ifBlank { "print job" }}")
        }
    }

    private fun runAiAdvisor() {
        val state = uiState.value
        if (!state.isPro) {
            postStatus("Enable Pro Preview in Settings to run the AI Print Advisor")
            return
        }
        val spool = resolvePrimarySpool(state.quoteDraft, state.spools)
        val request =
            AiAdvisorRequest(
                jobName = state.quoteDraft.jobName.ifBlank { "Current Print Quote" },
                breakdown = state.quoteBreakdown,
                commercialMode = state.quoteDraft.commercialMode,
                spools = state.spools,
                selectedMaterial = spool?.material ?: FilamentMaterial.PLA,
                userPrompt = state.advisor.prompt,
            )
        localState.update { it.copy(advisor = it.advisor.copy(isLoading = true, error = null)) }
        viewModelScope.launch {
            aiAdvisorRepository.analyzeQuoteAndSpools(request).fold(
                onSuccess = { resp ->
                    if (uiState.value.isPro) {
                        localState.update {
                            it.copy(advisor = it.advisor.copy(isLoading = false, response = resp, error = null))
                        }
                    }
                },
                onFailure = { err ->
                    localState.update {
                        it.copy(advisor = it.advisor.copy(isLoading = false, error = err.message ?: "Advisor error"))
                    }
                },
            )
        }
    }

    private fun postStatus(message: String) {
        localState.update { it.copy(statusMessage = message) }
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
                        aiAdvisorRepository = container.aiAdvisorRepository,
                    ) as T
            }
    }
}

private fun resolvePrimarySpool(
    draft: QuoteDraft,
    spools: List<FilamentSpool>,
): FilamentSpool? = spools.firstOrNull { it.id == draft.primarySpoolId } ?: spools.firstOrNull()

private fun parseDoubleOr(
    raw: String,
    fallback: Double,
): Double {
    val parsed = raw.toDoubleOrNull()
    return if (parsed != null && parsed.isFinite()) parsed else fallback
}

private fun buildCostInput(
    draft: QuoteDraft,
    spools: List<FilamentSpool>,
    isPro: Boolean,
): PrintCostInput {
    val primary = resolvePrimarySpool(draft, spools)
    val primaryAlloc =
        SpoolAllocation(
            spoolId = primary?.id ?: 0L,
            spoolName = primary?.let { "${it.brand} ${it.colorName}" } ?: "Generic PLA",
            material = primary?.material ?: FilamentMaterial.PLA,
            gramsUsed = parseDoubleOr(draft.gramsUsedText, 0.0),
            costPerKg = primary?.costPerKg ?: 24.99,
        )
    val allocations = if (isPro) listOf(primaryAlloc) + draft.extraAllocations else listOf(primaryAlloc)
    return PrintCostInput(
        jobName = draft.jobName.ifBlank { "Untitled Print" },
        allocations = allocations,
        printDurationHours = parseDoubleOr(draft.durationHoursText, 0.0),
        printerWatts = parseDoubleOr(draft.printerWattsText, 180.0),
        electricityRatePerKwh = parseDoubleOr(draft.kwhRateText, 0.16),
        failureBufferPercent = parseDoubleOr(draft.failureBufferText, 10.0),
        commercialMode = isPro && draft.commercialMode,
        printerDepreciationPerHour = parseDoubleOr(draft.depreciationPerHourText, 0.45),
        laborMinutes = parseDoubleOr(draft.laborMinutesText, 0.0),
        laborHourlyRate = parseDoubleOr(draft.laborHourlyRateText, 25.0),
        hardwareInsertsCost = parseDoubleOr(draft.hardwareCostText, 0.0),
        packagingCost = parseDoubleOr(draft.packagingCostText, 0.0),
        marketplaceFeePercent = parseDoubleOr(draft.marketplaceFeeText, 0.0),
        profitMarginPercent = parseDoubleOr(draft.profitMarginText, 35.0),
    )
}
