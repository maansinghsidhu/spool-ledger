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

private data class LocalUiState(
    val materialFilter: FilamentMaterial? = null,
    val quoteDraft: QuoteDraft = QuoteDraft(),
    val advisor: AdvisorUiState = AdvisorUiState(),
    val statusMessage: String? = null,
    val exportedBackupPayload: String? = null,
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
            val effectiveDraft =
                if (platform.tier == AppTier.FREE && local.quoteDraft.commercialMode) {
                    local.quoteDraft.copy(commercialMode = false, extraAllocations = emptyList())
                } else {
                    local.quoteDraft
                }
            val input = buildCostInput(effectiveDraft, data.spools, platform.tier == AppTier.PRO)
            val breakdown = PrintCostEngine.calculate(input)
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
                quoteBreakdown = breakdown,
                advisor = local.advisor,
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
        viewModelScope.launch {
            spoolRepository.seedIfEmpty()
        }
    }

    fun selectMaterialFilter(material: FilamentMaterial?) {
        localState.update { it.copy(materialFilter = material) }
    }

    fun updateQuoteDraft(transform: (QuoteDraft) -> QuoteDraft) {
        localState.update { it.copy(quoteDraft = transform(it.quoteDraft)) }
    }

    fun saveSpool(spool: FilamentSpool) {
        viewModelScope.launch {
            spoolRepository.upsertSpool(spool)
            postStatus("Saved ${spool.brand} ${spool.colorName}")
        }
    }

    fun deleteSpool(spoolId: Long) {
        viewModelScope.launch {
            spoolRepository.deleteSpool(spoolId)
            postStatus("Spool removed from vault")
        }
    }

    fun applyScaleWeight(
        spoolId: Long,
        newRemainingGrams: Double,
    ) {
        viewModelScope.launch {
            spoolRepository.updateSpoolRemainingGrams(spoolId, newRemainingGrams)
            postStatus("Updated spool weight to ${newRemainingGrams.toInt()} g")
        }
    }

    fun deductPrintJob(
        spoolId: Long,
        jobName: String,
        gramsUsed: Double,
        durationHours: Double,
        estimatedCost: Double,
    ) {
        viewModelScope.launch {
            val ok = spoolRepository.logPrintJobAndDeduct(spoolId, jobName, gramsUsed, durationHours, estimatedCost)
            postStatus(if (ok) "Deducted ${gramsUsed.toInt()} g for $jobName" else "Select a spool first")
        }
    }

    fun saveCurrentQuote() {
        val state = uiState.value
        val draft = state.quoteDraft
        val b = state.quoteBreakdown
        val spool = resolvePrimarySpool(draft, state.spools)
        val summary =
            if (spool != null) "${spool.material.displayName} · ${spool.colorName}" else "Custom Filament"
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

    fun logDryingSession(
        spoolId: Long,
        tempC: Int,
        durationHours: Double,
        humidityPct: Int,
        notes: String,
    ) {
        viewModelScope.launch {
            spoolRepository.logDryingSession(spoolId, tempC, durationHours, humidityPct, notes)
            postStatus("Logged ${tempC}C drying cycle ($humidityPct% RH)")
        }
    }

    fun updateAdvisorPrompt(prompt: String) {
        localState.update { it.copy(advisor = it.advisor.copy(prompt = prompt)) }
    }

    fun runAiAdvisor() {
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
            val result = aiAdvisorRepository.analyzeQuoteAndSpools(request)
            result.fold(
                onSuccess = { resp ->
                    localState.update {
                        it.copy(advisor = it.advisor.copy(isLoading = false, response = resp, error = null))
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

    fun setPreviewTier(tier: AppTier) {
        viewModelScope.launch {
            entitlementRepository.setPreviewTier(tier)
            postStatus(if (tier == AppTier.PRO) "Pro Preview enabled" else "Switched to Free tier")
        }
    }

    fun updatePreferences(
        darkTheme: String? = null,
        dynamicColor: Boolean? = null,
        dismissOnboarding: Boolean = false,
        kwhRate: Double? = null,
        watts: Double? = null,
        studioName: String? = null,
    ) {
        viewModelScope.launch {
            darkTheme?.let { preferencesRepository.setDarkThemeOverride(it) }
            dynamicColor?.let { preferencesRepository.setDynamicColor(it) }
            if (dismissOnboarding) preferencesRepository.dismissOnboarding()
            if (kwhRate != null || watts != null || studioName != null) {
                val cur = uiState.value.preferences
                preferencesRepository.updateWorkshopDefaults(
                    kwhRate = kwhRate ?: cur.defaultKwhRate,
                    printerWatts = watts ?: cur.defaultPrinterWatts,
                    studioBrandName = studioName ?: cur.studioBrandName,
                )
                postStatus("Workshop defaults updated")
            }
        }
    }

    fun triggerBackupExport(asCsv: Boolean) {
        viewModelScope.launch {
            val payload = if (asCsv) spoolRepository.exportSpoolsToCsv() else spoolRepository.exportSpoolsToJson()
            localState.update {
                it.copy(
                    exportedBackupPayload = payload,
                    statusMessage = if (asCsv) "CSV inventory ready" else "JSON backup ready",
                )
            }
        }
    }

    fun importJsonBackup(rawJson: String) {
        viewModelScope.launch {
            val result = spoolRepository.importSpoolsFromJson(rawJson)
            result.fold(
                onSuccess = { count -> postStatus("Imported $count spool(s) into vault") },
                onFailure = { postStatus("Invalid JSON backup format") },
            )
        }
    }

    fun toggleAccountSignIn(activity: Activity?) {
        viewModelScope.launch {
            if (uiState.value.accountState is AccountState.SignedIn) {
                accountAuthRepository.signOut()
                postStatus("Signed out")
            } else {
                accountAuthRepository.signIn(activity)
                postStatus("Signed in")
            }
        }
    }

    fun clearStatusAndPayload() {
        localState.update { it.copy(statusMessage = null, exportedBackupPayload = null) }
    }

    fun currentCostInput(): PrintCostInput {
        val state = uiState.value
        return buildCostInput(state.quoteDraft, state.spools, state.isPro)
    }

    private fun postStatus(message: String) {
        localState.update { it.copy(statusMessage = message) }
    }

    private fun resolvePrimarySpool(
        draft: QuoteDraft,
        spools: List<FilamentSpool>,
    ): FilamentSpool? = spools.firstOrNull { it.id == draft.primarySpoolId } ?: spools.firstOrNull()

    private fun buildCostInput(
        draft: QuoteDraft,
        spools: List<FilamentSpool>,
        isPro: Boolean,
    ): PrintCostInput {
        val primary = resolvePrimarySpool(draft, spools)
        val primaryGrams = draft.gramsUsedText.toDoubleOrNull() ?: 0.0
        val primaryAlloc =
            SpoolAllocation(
                spoolId = primary?.id ?: 0L,
                spoolName = primary?.let { "${it.brand} ${it.colorName}" } ?: "Generic PLA",
                material = primary?.material ?: FilamentMaterial.PLA,
                gramsUsed = primaryGrams,
                costPerKg = primary?.costPerKg ?: 24.99,
            )
        val allocations = if (isPro) listOf(primaryAlloc) + draft.extraAllocations else listOf(primaryAlloc)
        return PrintCostInput(
            jobName = draft.jobName.ifBlank { "Untitled Print" },
            allocations = allocations,
            printDurationHours = draft.durationHoursText.toDoubleOrNull() ?: 0.0,
            printerWatts = draft.printerWattsText.toDoubleOrNull() ?: 180.0,
            electricityRatePerKwh = draft.kwhRateText.toDoubleOrNull() ?: 0.16,
            failureBufferPercent = draft.failureBufferText.toDoubleOrNull() ?: 10.0,
            commercialMode = isPro && draft.commercialMode,
            printerDepreciationPerHour = draft.depreciationPerHourText.toDoubleOrNull() ?: 0.45,
            laborMinutes = draft.laborMinutesText.toDoubleOrNull() ?: 0.0,
            laborHourlyRate = draft.laborHourlyRateText.toDoubleOrNull() ?: 25.0,
            hardwareInsertsCost = draft.hardwareCostText.toDoubleOrNull() ?: 0.0,
            packagingCost = draft.packagingCostText.toDoubleOrNull() ?: 0.0,
            marketplaceFeePercent = draft.marketplaceFeeText.toDoubleOrNull() ?: 0.0,
            profitMarginPercent = draft.profitMarginText.toDoubleOrNull() ?: 35.0,
        )
    }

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
