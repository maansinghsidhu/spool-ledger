package io.appfactory.spoolledger.ui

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
                localState.update { it.copy(statusMessage = "Signed out — local spools remain safe on device") }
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
                    it.copy(authFlow = AuthUiState(), statusMessage = "Signed in as ${account.displayName}")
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
                            errorMessage = err.message ?: "Sign-in failed. Please try again.",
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
                            infoMessage = "Password reset email sent to ${email.trim()}.",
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
                            errorMessage = err.message ?: "Unable to send reset email.",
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
            localState.update { it.copy(statusMessage = "Sign in first to sync your spool vault") }
        } else {
            cloudSyncRepository.syncNow(signedIn.uid).fold(
                onSuccess = { synced ->
                    localState.update {
                        it.copy(
                            statusMessage =
                            "Synced ${synced.syncedSpoolsCount} spools & ${synced.syncedQuotesCount} quotes",
                        )
                    }
                },
                onFailure = { err ->
                    localState.update { it.copy(statusMessage = err.message ?: "Cloud sync failed") }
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
                        statusMessage = "Cloud account deleted. Local on-device spools preserved.",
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
                            reauthPromptMessage = result.message,
                            reauthErrorMessage = null,
                        ),
                    )
                }
            }
            is DeleteAccountResult.Failure -> {
                localState.update {
                    it.copy(authFlow = it.authFlow.copy(isBusy = false), statusMessage = result.message)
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
                            reauthErrorMessage = err.message ?: "Verification failed. Please try again.",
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
                postStatus("Saved ${action.spool.brand} ${action.spool.colorName}")
            }
            is SpoolAction.DeleteSpool -> {
                spoolRepository.deleteSpool(action.spoolId)
                postStatus("Spool removed from vault")
            }
            is SpoolAction.DeleteSavedQuote -> {
                spoolRepository.syncStore.deleteQuote(action.quoteId)
                postStatus("Saved quote deleted")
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
                postStatus(if (ok) "Deducted ${action.gramsUsed.toInt()} g for ${action.jobName}" else "Select a spool")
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
            postStatus("Upgrade or enable Pro to log drying cycles")
        } else {
            spoolRepository.logDryingSession(
                action.spoolId,
                action.tempC,
                action.durationHours,
                action.humidityPct,
                action.notes,
            )
            postStatus("Logged ${action.tempC}°C drying cycle (${action.humidityPct}% RH)")
        }
    }

    private suspend fun handleSettings(action: SpoolAction) {
        when (action) {
            is SpoolAction.SetTier -> applyTier(action.tier)
            is SpoolAction.RestorePurchases -> {
                entitlementRepository.refreshEntitlements()
                postStatus(
                    if (entitlementRepository.isBillingLive) {
                        "Checked Google Play purchases"
                    } else {
                        "No prior Play Store purchases found on this build"
                    },
                )
            }
            is SpoolAction.SetDarkTheme -> preferencesRepository.setDarkThemeOverride(action.mode)
            is SpoolAction.SetDynamicColor -> preferencesRepository.setDynamicColor(action.enabled)
            is SpoolAction.SetHapticsEnabled -> preferencesRepository.setHapticsEnabled(action.enabled)
            is SpoolAction.DismissOnboarding -> preferencesRepository.dismissOnboarding()
            else -> handleWorkshopAndBackup(action)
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
        postStatus(if (tier == AppTier.PRO) "SpoolLedger Pro active" else "Switched to Free Bench")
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
                        statusMessage = "Workshop defaults updated",
                    )
                }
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
            is SpoolAction.ImportBackup ->
                spoolRepository.importSpoolsFromJson(action.rawJson).fold(
                    onSuccess = { count -> postStatus("Imported $count spool(s) into vault") },
                    onFailure = { postStatus("Invalid JSON backup format") },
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
        postStatus("Saved quote for ${draft.jobName.ifBlank { "print job" }}")
    }

    private suspend fun runAdvisor(state: SpoolLedgerUiState) {
        if (!state.isPro) {
            postStatus("Enable Pro to run the AI Print Advisor")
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
                    it.copy(advisor = it.advisor.copy(isLoading = false, error = err.message ?: "Advisor error"))
                }
            },
        )
    }

    private fun postStatus(message: String) {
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
