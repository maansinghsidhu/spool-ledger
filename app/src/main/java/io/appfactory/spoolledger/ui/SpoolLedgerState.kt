package io.appfactory.spoolledger.ui

import android.app.Activity
import io.appfactory.spoolledger.data.AppPreferences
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
import io.appfactory.spoolledger.platform.AccountState
import io.appfactory.spoolledger.platform.AppTier
import io.appfactory.spoolledger.platform.AuthCapabilities
import io.appfactory.spoolledger.platform.BillingCatalogState
import io.appfactory.spoolledger.platform.BillingPlanOption
import io.appfactory.spoolledger.platform.CloudSyncState
import io.appfactory.spoolledger.platform.EntitlementSource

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
    val error: UiText? = null,
)

data class AuthUiState(
    val isBusy: Boolean = false,
    val errorMessage: UiText? = null,
    val infoMessage: UiText? = null,
    val requiresReauthForDelete: Boolean = false,
    val reauthPromptMessage: UiText? = null,
    val reauthErrorMessage: UiText? = null,
)

data class SpoolLedgerUiState(
    val spools: List<FilamentSpool> = emptyList(),
    val recentPrintJobs: List<PrintJobRecord> = emptyList(),
    val recentQuotes: List<SavedQuote> = emptyList(),
    val recentDryingLogs: List<DryingLogEntry> = emptyList(),
    val selectedMaterialFilter: FilamentMaterial? = null,
    val tier: AppTier = AppTier.FREE,
    val entitlementSource: EntitlementSource = EntitlementSource.DEFAULT_FREE,
    val selectedPlan: BillingPlanOption = BillingPlanOption.YEARLY,
    val billingCatalog: BillingCatalogState = BillingCatalogState(),
    val isBillingLive: Boolean = false,
    val accountState: AccountState = AccountState.SignedOut,
    val authCapabilities: AuthCapabilities =
        AuthCapabilities(
            isSignInSupported = false,
            isEmailAuthSupported = false,
            isCloudSyncSupported = false,
            isLiveFirebaseConfigured = false,
        ),
    val cloudSyncState: CloudSyncState = CloudSyncState(),
    val authFlow: AuthUiState = AuthUiState(),
    val preferences: AppPreferences = AppPreferences(),
    val quoteDraft: QuoteDraft = QuoteDraft(),
    val quoteBreakdown: PrintCostBreakdown =
        PrintCostEngine.calculate(PrintCostInput(allocations = emptyList(), printDurationHours = 0.0)),
    val advisor: AdvisorUiState = AdvisorUiState(),
    val advisorEngineDescription: String = "",
    val statusMessage: UiText? = null,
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
    data class SelectMaterial(
        val material: FilamentMaterial?,
    ) : SpoolAction

    data class UpdateQuote(
        val transform: (QuoteDraft) -> QuoteDraft,
    ) : SpoolAction

    data class SaveSpool(
        val spool: FilamentSpool,
    ) : SpoolAction

    data class DeleteSpool(
        val spoolId: Long,
    ) : SpoolAction

    data class ApplyScaleWeight(
        val spoolId: Long,
        val newRemainingGrams: Double,
    ) : SpoolAction

    data class DeductPrintJob(
        val spoolId: Long,
        val jobName: String,
        val gramsUsed: Double,
        val durationHours: Double,
        val estimatedCost: Double,
    ) : SpoolAction

    data object SaveCurrentQuote : SpoolAction

    data class DeleteSavedQuote(
        val quoteId: Long,
    ) : SpoolAction

    data class LoadSavedQuote(
        val quote: SavedQuote,
    ) : SpoolAction

    data class LogDrying(
        val spoolId: Long,
        val tempC: Int,
        val durationHours: Double,
        val humidityPct: Int,
        val notes: String,
    ) : SpoolAction

    data class UpdateAdvisorPrompt(
        val prompt: String,
    ) : SpoolAction

    data object RunAiAdvisor : SpoolAction

    data object ClearAdvisorCache : SpoolAction

    data class SetTier(
        val tier: AppTier,
    ) : SpoolAction

    data class SelectPlan(
        val plan: BillingPlanOption,
    ) : SpoolAction

    data class PurchasePlan(
        val plan: BillingPlanOption,
        val activity: Activity?,
    ) : SpoolAction

    data object RefreshEntitlements : SpoolAction

    data object RestorePurchases : SpoolAction

    data class SetDarkTheme(
        val mode: String,
    ) : SpoolAction

    data class SetDynamicColor(
        val enabled: Boolean,
    ) : SpoolAction

    data class SetHapticsEnabled(
        val enabled: Boolean,
    ) : SpoolAction

    data object DismissOnboarding : SpoolAction

    data class SaveWorkshopDefaults(
        val kwhRate: Double,
        val watts: Double,
        val studioName: String,
    ) : SpoolAction

    data class ExportBackup(
        val asCsv: Boolean,
    ) : SpoolAction

    data class ImportBackup(
        val rawJson: String,
    ) : SpoolAction

    data class SignInWithGoogle(
        val activity: Activity?,
    ) : SpoolAction

    data class SignInWithEmail(
        val email: String,
        val password: String,
    ) : SpoolAction

    data class CreateAccountWithEmail(
        val displayName: String,
        val email: String,
        val password: String,
    ) : SpoolAction

    data class SendPasswordReset(
        val email: String,
    ) : SpoolAction

    data object SignOut : SpoolAction

    data object SyncNow : SpoolAction

    data object RequestDeleteAccount : SpoolAction

    data class ReauthWithGoogleForDelete(
        val activity: Activity?,
    ) : SpoolAction

    data class ReauthWithEmailForDelete(
        val password: String,
    ) : SpoolAction

    data object DismissReauthPrompt : SpoolAction

    data object ClearAuthMessages : SpoolAction

    data class PostStatus(
        val message: UiText,
    ) : SpoolAction

    data object ClearStatus : SpoolAction

    data class ClearHandledStatus(
        val message: UiText?,
        val payload: String?,
    ) : SpoolAction
}
