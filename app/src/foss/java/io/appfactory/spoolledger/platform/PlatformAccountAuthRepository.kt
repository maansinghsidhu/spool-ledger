package io.appfactory.spoolledger.platform

import android.app.Activity
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val FOSS_UNSUPPORTED_MSG =
    "Cloud accounts are disabled in the 100% offline FOSS build. Use JSON/CSV export to back up your vault."

/**
 * Zero-GMS, 100% FOSS local account repository for F-Droid and GitHub Releases.
 */
class PlatformAccountAuthRepository(
    @Suppress("UNUSED_PARAMETER") context: Context? = null,
) : AccountAuthRepository {
    private val _accountState = MutableStateFlow<AccountState>(AccountState.SignedOut)
    override val accountState: StateFlow<AccountState> = _accountState.asStateFlow()
    override val isFirebaseConfigured: Boolean = false
    override val capabilities: AuthCapabilities =
        AuthCapabilities(
            isSignInSupported = false,
            isEmailAuthSupported = false,
            isCloudSyncSupported = false,
            isLiveFirebaseConfigured = false,
        )

    override suspend fun signInWithGoogle(activity: Activity?): Result<AccountState.SignedIn> =
        Result.failure(UnsupportedOperationException(FOSS_UNSUPPORTED_MSG))

    override suspend fun signInWithEmail(
        email: String,
        password: String,
    ): Result<AccountState.SignedIn> =
        Result.failure(UnsupportedOperationException(FOSS_UNSUPPORTED_MSG))

    override suspend fun createAccountWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): Result<AccountState.SignedIn> =
        Result.failure(UnsupportedOperationException(FOSS_UNSUPPORTED_MSG))

    override suspend fun sendPasswordReset(email: String): Result<Unit> =
        Result.failure(UnsupportedOperationException(FOSS_UNSUPPORTED_MSG))

    override suspend fun reauthenticateWithGoogle(activity: Activity?): Result<Unit> =
        Result.failure(UnsupportedOperationException(FOSS_UNSUPPORTED_MSG))

    override suspend fun reauthenticateWithEmail(password: String): Result<Unit> =
        Result.failure(UnsupportedOperationException(FOSS_UNSUPPORTED_MSG))

    override suspend fun deleteAccount(onDeleteCloudData: suspend (uid: String) -> Result<Unit>): DeleteAccountResult {
        _accountState.value = AccountState.SignedOut
        return DeleteAccountResult.Success
    }

    override suspend fun signOut() {
        _accountState.value = AccountState.SignedOut
    }
}
