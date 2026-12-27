package io.appfactory.spoolledger.ui

import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.data.AppPreferencesRepository
import io.appfactory.spoolledger.data.SpoolRepository
import io.appfactory.spoolledger.domain.AiAdvisorRepository
import io.appfactory.spoolledger.domain.AiAdvisorRequest
import io.appfactory.spoolledger.domain.FilamentMaterial
import io.appfactory.spoolledger.domain.FilamentSpool
import io.appfactory.spoolledger.domain.PrintCostInput
import io.appfactory.spoolledger.domain.SavedQuote
import io.appfactory.spoolledger.domain.SpoolAllocation
import io.appfactory.spoolledger.platform.AccountAuthRepository
import io.appfactory.spoolledger.platform.AccountState
import io.appfactory.spoolledger.platform.AppTier
import io.appfactory.spoolledger.platform.CloudSyncRepository
import io.appfactory.spoolledger.platform.DeleteAccountResult
import io.appfactory.spoolledger.platform.EntitlementRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class SpoolAccountCoordinator(
    private val accountAuthRepository: AccountAuthRepository,
    private val cloudSyncRepository: CloudSyncRepository,
    private val localState: MutableStateFlow<LocalUiState>,
) {
    suspend fun handle(
        action: SpoolAction,
        currentState: SpoolLedgerUiState,
    ) {
        when (action) {
            is SpoolAction.SignInWithGoogle -> performSignIn { accountAuthRepository.signInWithGoogle(action.activity) }
            is SpoolAction.SignInWithEmail ->
                performSignIn { accountAuthRepository.signInWithEmail(action.email, action.password) }
            is SpoolAction.CreateAccountWithEmail ->
                performSignIn {
                    accountAuthRepository.createAccountWithEmail(action.displayName, action.email, action.password)
                }
            is SpoolAction.SendPasswordReset -> sendReset(action.email)
            is SpoolAction.SignOut -> {
                accountAuthRepository.signOut()
                cloudSyncRepository.resetLocalSyncMetadata()
                localState.update { it.copy(statusMessage = UiText.Resource(R.string.status_signed_out)) }
            }
            is SpoolAction.SyncNow -> syncNow(currentState)
            is SpoolAction.RequestDeleteAccount -> executeAccountDeletion()
            is SpoolAction.ReauthWithGoogleForDelete ->
                performReauthAndDelete { accountAuthRepository.reauthenticateWithGoogle(action.activity) }
            is SpoolAction.ReauthWithEmailForDelete ->
                performReauthAndDelete { accountAuthRepository.reauthenticateWithEmail(action.password) }
            else -> Unit
        }
    }

    private suspend fun performSignIn(block: suspend () -> Result<AccountState.SignedIn>) {
        localState.update {
            it.copy(authFlow = it.authFlow.copy(isBusy = true, errorMessage = null, infoMessage = null))
        }
        block().fold(
            onSuccess = { account ->
                localState.update {
                    it.copy(
                        authFlow = AuthUiState(),
                        statusMessage = UiText.Resource(R.string.status_signed_in_as, listOf(account.displayName)),
                    )
                }
                if (accountAuthRepository.capabilities.isCloudSyncSupported) {
                    cloudSyncRepository.syncNow(account.uid)
                }
            },
            onFailure = { err ->
                localState.update {
                    it.copy(
                        authFlow =
                        it.authFlow.copy(
                            isBusy = false,
                            errorMessage =
                            err.message?.let { msg -> UiText.Dynamic(msg) }
                                ?: UiText.Resource(R.string.err_sign_in_failed),
                            infoMessage = null,
                        ),
                    )
                }
            },
        )
    }

    private suspend fun sendReset(email: String) {
        localState.update {
            it.copy(authFlow = it.authFlow.copy(isBusy = true, errorMessage = null, infoMessage = null))
        }
        accountAuthRepository.sendPasswordReset(email).fold(
            onSuccess = {
                localState.update {
                    it.copy(
                        authFlow =
                        it.authFlow.copy(
                            isBusy = false,
                            errorMessage = null,
                            infoMessage = UiText.Resource(R.string.info_reset_sent, listOf(email.trim())),
                        ),
                    )
                }
            },
            onFailure = { err ->
                localState.update {
                    it.copy(
                        authFlow =
                        it.authFlow.copy(
                            isBusy = false,
                            errorMessage =
                            err.message?.let { msg -> UiText.Dynamic(msg) }
                                ?: UiText.Resource(R.string.err_reset_failed),
                            infoMessage = null,
                        ),
                    )
                }
            },
        )
    }

    private suspend fun syncNow(currentState: SpoolLedgerUiState) {
        val signedIn = currentState.accountState as? AccountState.SignedIn
        if (signedIn == null) {
            localState.update { it.copy(statusMessage = UiText.Resource(R.string.status_sign_in_to_sync)) }
        } else {
            cloudSyncRepository.syncNow(signedIn.uid).fold(
                onSuccess = { synced ->
                    localState.update {
                        it.copy(
                            statusMessage =
                            UiText.Resource(
                                R.string.status_synced_counts,
                                listOf(synced.syncedSpoolsCount, synced.syncedQuotesCount),
                            ),
                        )
                    }
                },
                onFailure = { err ->
                    localState.update {
                        it.copy(
                            statusMessage =
                            err.message?.let { msg -> UiText.Dynamic(msg) }
                                ?: UiText.Resource(R.string.err_cloud_sync_failed),
                        )
                    }
                },
            )
        }
    }

    private suspend fun executeAccountDeletion() {
        localState.update { it.copy(authFlow = it.authFlow.copy(isBusy = true, errorMessage = null)) }
        val result =
            accountAuthRepository.deleteAccount { uid ->
                cloudSyncRepository.deleteUserCloudData(uid)
            }
        when (result) {
            is DeleteAccountResult.Success -> {
                cloudSyncRepository.resetLocalSyncMetadata()
                localState.update {
                    it.copy(
                        authFlow = AuthUiState(),
                        statusMessage = UiText.Resource(R.string.status_cloud_deleted),
                    )
                }
            }
            is DeleteAccountResult.RequiresRecentLogin -> {
                localState.update {
                    it.copy(
                        authFlow =
                        it.authFlow.copy(
                            isBusy = false,
                            requiresReauthForDelete = true,
                            reauthPromptMessage = UiText.Dynamic(result.message),
                            reauthErrorMessage = null,
                        ),
                    )
                }
            }
            is DeleteAccountResult.Failure -> {
                localState.update {
                    it.copy(
                        authFlow = it.authFlow.copy(isBusy = false),
                        statusMessage = UiText.Dynamic(result.message),
                    )
                }
            }
        }
    }

    private suspend fun performReauthAndDelete(reauth: suspend () -> Result<Unit>) {
        localState.update { it.copy(authFlow = it.authFlow.copy(isBusy = true, reauthErrorMessage = null)) }
        reauth().fold(
            onSuccess = { executeAccountDeletion() },
            onFailure = { err ->
                localState.update {
                    it.copy(
                        authFlow =
                        it.authFlow.copy(
                            isBusy = false,
                            reauthErrorMessage =
                            err.message?.let { msg -> UiText.Dynamic(msg) }
                                ?: UiText.Resource(R.string.err_verification_failed),
                        ),
                    )
                }
            },
        )
    }
}

internal class SpoolDataActionExecutor(
    private val spoolRepository: SpoolRepository,
    private val preferencesRepository: AppPreferencesRepository,
    private val entitlementRepository: EntitlementRepository,
    private val aiAdvisorRepository: AiAdvisorRepository,
    private val localState: MutableStateFlow<LocalUiState>,
) {
    suspend fun handleDataAndPrefs(
        action: SpoolAction,
        currentState: SpoolLedgerUiState,
    ) {
        when (action) {
            is SpoolAction.SaveSpool -> {
                spoolRepository.upsertSpool(action.spool)
                postStatus(
                    UiText.Resource(
                        R.string.status_saved_spool,
                        listOf(action.spool.brand, action.spool.colorName),
                    ),
                )
            }
            is SpoolAction.DeleteSpool -> {
                spoolRepository.deleteSpool(action.spoolId)
                postStatus(UiText.Resource(R.string.status_removed_spool))
            }
            is SpoolAction.DeleteSavedQuote -> {
                spoolRepository.syncStore.deleteQuote(action.quoteId)
                postStatus(UiText.Resource(R.string.status_deleted_quote))
            }
            is SpoolAction.ApplyScaleWeight -> {
                spoolRepository.updateSpoolRemainingGrams(action.spoolId, action.newRemainingGrams)
                postStatus(UiText.Resource(R.string.status_updated_weight, listOf(action.newRemainingGrams.toInt())))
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
                    if (ok) {
                        UiText.Resource(
                            R.string.status_deducted_grams,
                            listOf(action.gramsUsed.toInt(), action.jobName),
                        )
                    } else {
                        UiText.Resource(R.string.status_select_spool)
                    },
                )
            }
            is SpoolAction.LogDrying -> handleLogDrying(action, currentState.isPro)
            is SpoolAction.SaveCurrentQuote -> saveQuote(currentState)
            is SpoolAction.RunAiAdvisor -> runAdvisor(currentState)
            else -> handleSettings(action)
        }
    }

    private suspend fun handleLogDrying(
        action: SpoolAction.LogDrying,
        isPro: Boolean,
    ) {
        if (!isPro) {
            postStatus(UiText.Resource(R.string.status_pro_for_drying))
        } else {
            spoolRepository.logDryingSession(
                action.spoolId,
                action.tempC,
                action.durationHours,
                action.humidityPct,
                action.notes,
            )
            postStatus(
                UiText.Resource(R.string.status_logged_drying, listOf(action.tempC, action.humidityPct)),
            )
        }
    }

    private suspend fun handleSettings(action: SpoolAction) {
        when (action) {
            is SpoolAction.SetTier -> applyTier(action.tier)
            is SpoolAction.SelectPlan -> entitlementRepository.selectPlan(action.plan)
            is SpoolAction.PurchasePlan -> handlePurchasePlan(action)
            is SpoolAction.RefreshEntitlements -> entitlementRepository.refreshEntitlements()
            is SpoolAction.RestorePurchases -> handleRestorePurchases()
            is SpoolAction.SetDarkTheme -> preferencesRepository.setDarkThemeOverride(action.mode)
            is SpoolAction.SetDynamicColor -> preferencesRepository.setDynamicColor(action.enabled)
            is SpoolAction.SetHapticsEnabled -> preferencesRepository.setHapticsEnabled(action.enabled)
            is SpoolAction.DismissOnboarding -> preferencesRepository.dismissOnboarding()
            else -> handleWorkshopAndBackup(action)
        }
    }

    private suspend fun handlePurchasePlan(action: SpoolAction.PurchasePlan) {
        entitlementRepository
            .purchaseOrPreviewUpgrade(action.plan, action.activity)
            .onSuccess { resolvedTier ->
                if (resolvedTier == AppTier.PRO) {
                    postStatus(UiText.Resource(R.string.status_pro_active))
                }
            }.onFailure { err ->
                val msg = err.message
                postStatus(
                    if (!msg.isNullOrBlank()) {
                        UiText.Dynamic(msg)
                    } else {
                        UiText.Resource(R.string.status_action_failed)
                    },
                )
            }
    }

    private suspend fun handleRestorePurchases() {
        entitlementRepository
            .restorePurchases()
            .onSuccess {
                postStatus(
                    if (entitlementRepository.isBillingLive) {
                        UiText.Resource(R.string.status_checked_play_purchases)
                    } else {
                        UiText.Resource(R.string.status_no_play_purchases)
                    },
                )
            }.onFailure { err ->
                val msg = err.message
                postStatus(
                    if (!msg.isNullOrBlank()) {
                        UiText.Dynamic(msg)
                    } else {
                        UiText.Resource(R.string.status_action_failed)
                    },
                )
            }
    }

    private suspend fun applyTier(tier: AppTier) {
        entitlementRepository.setPreviewTier(tier)
        if (tier == AppTier.FREE) {
            localState.update {
                it.copy(
                    quoteDraft = it.quoteDraft.copy(commercialMode = false, extraAllocations = emptyList()),
                    advisor = AdvisorUiState(),
                )
            }
        }
        postStatus(
            if (tier == AppTier.PRO) {
                UiText.Resource(R.string.status_pro_active)
            } else {
                UiText.Resource(R.string.status_free_bench)
            },
        )
    }

    private suspend fun handleWorkshopAndBackup(action: SpoolAction) {
        when (action) {
            is SpoolAction.SaveWorkshopDefaults -> {
                preferencesRepository.updateWorkshopDefaults(action.kwhRate, action.watts, action.studioName)
                localState.update { state ->
                    state.copy(
                        quoteDraft =
                        state.quoteDraft.copy(
                            kwhRateText = action.kwhRate.toString(),
                            printerWattsText = action.watts.toInt().toString(),
                        ),
                        statusMessage = UiText.Resource(R.string.status_defaults_updated),
                    )
                }
            }
            is SpoolAction.ExportBackup -> {
                val payload =
                    if (action.asCsv) spoolRepository.exportSpoolsToCsv() else spoolRepository.exportSpoolsToJson()
                localState.update {
                    it.copy(
                        exportedBackupPayload = payload,
                        statusMessage =
                        if (action.asCsv) {
                            UiText.Resource(R.string.status_csv_ready)
                        } else {
                            UiText.Resource(R.string.status_json_ready)
                        },
                    )
                }
            }
            is SpoolAction.ImportBackup ->
                spoolRepository.importSpoolsFromJson(action.rawJson).fold(
                    onSuccess = { count ->
                        postStatus(UiText.Resource(R.string.status_imported_spools, listOf(count)))
                    },
                    onFailure = { postStatus(UiText.Resource(R.string.status_invalid_json)) },
                )
            else -> Unit
        }
    }

    private suspend fun saveQuote(state: SpoolLedgerUiState) {
        val draft = state.quoteDraft
        val b = state.quoteBreakdown
        val spool = resolvePrimarySpool(draft, state.spools)
        val summary = spool?.let { "${it.material.displayName} · ${it.colorName}" } ?: "Custom Filament"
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
        postStatus(
            UiText.Resource(
                R.string.status_saved_quote,
                listOf(
                    draft.jobName.ifBlank { UiText.Resource(R.string.status_fallback_print_job) },
                ),
            ),
        )
    }

    private suspend fun runAdvisor(state: SpoolLedgerUiState) {
        if (!state.isPro) {
            postStatus(UiText.Resource(R.string.status_pro_for_advisor))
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
        aiAdvisorRepository.analyzeQuoteAndSpools(request).fold(
            onSuccess = { resp ->
                localState.update {
                    it.copy(advisor = it.advisor.copy(isLoading = false, response = resp, error = null))
                }
            },
            onFailure = { err ->
                localState.update {
                    it.copy(
                        advisor =
                        it.advisor.copy(
                            isLoading = false,
                            error =
                            err.message?.let { msg -> UiText.Dynamic(msg) }
                                ?: UiText.Resource(R.string.err_advisor_generic),
                        ),
                    )
                }
            },
        )
    }

    private fun postStatus(message: UiText) {
        localState.update { it.copy(statusMessage = message) }
    }
}

internal fun resolvePrimarySpool(
    draft: QuoteDraft,
    spools: List<FilamentSpool>,
): FilamentSpool? = spools.firstOrNull { it.id == draft.primarySpoolId } ?: spools.firstOrNull()

internal fun parseDoubleOr(
    raw: String,
    fallback: Double,
): Double {
    val parsed = raw.toDoubleOrNull()
    return if (parsed != null && parsed.isFinite()) parsed else fallback
}

internal fun buildCostInput(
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
