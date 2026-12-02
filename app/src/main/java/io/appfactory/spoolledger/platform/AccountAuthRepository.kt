package io.appfactory.spoolledger.platform

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

enum class AuthProvider(
    val displayLabel: String,
) {
    GOOGLE("Google"),
    EMAIL("Email"),
    LOCAL_ONLY("Local Offline"),
    LOCAL_PREVIEW("Local Preview"),
}

data class AuthCapabilities(
    val isSignInSupported: Boolean,
    val isEmailAuthSupported: Boolean,
    val isCloudSyncSupported: Boolean,
    val isLiveFirebaseConfigured: Boolean,
)

sealed interface AccountState {
    data object SignedOut : AccountState

    data class SignedIn(
        val uid: String,
        val displayName: String,
        val email: String,
        val provider: AuthProvider,
        val providerLabel: String = provider.displayLabel,
        val isPreviewSession: Boolean = false,
    ) : AccountState {
        val initials: String
            get() {
                val parts =
                    displayName
                        .trim()
                        .split(Regex("\\s+"))
                        .filter { it.isNotBlank() }
                return when {
                    parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                    parts.size == 1 -> parts.first().take(2).uppercase()
                    email.isNotBlank() -> email.take(2).uppercase()
                    else -> "SL"
                }
            }
    }
}

sealed interface DeleteAccountResult {
    data object Success : DeleteAccountResult

    data class RequiresRecentLogin(
        val message: String,
    ) : DeleteAccountResult

    data class Failure(
        val message: String,
    ) : DeleteAccountResult
}

/**
 * Optional Google OAuth + Email/Password Firebase Auth abstraction.
 * Never blocks offline-first launch; `foss` uses local-only profile storage and
 * `play` uses Credential Manager + tenant-isolated Firebase Auth (with preview fallback until configured).
 */
interface AccountAuthRepository {
    val accountState: StateFlow<AccountState>
    val isFirebaseConfigured: Boolean
    val capabilities: AuthCapabilities

    suspend fun signInWithGoogle(activity: Activity? = null): Result<AccountState.SignedIn>

    suspend fun signInWithEmail(
        email: String,
        password: String,
    ): Result<AccountState.SignedIn>

    suspend fun createAccountWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): Result<AccountState.SignedIn>

    suspend fun sendPasswordReset(email: String): Result<Unit>

    suspend fun reauthenticateWithGoogle(activity: Activity? = null): Result<Unit>

    suspend fun reauthenticateWithEmail(password: String): Result<Unit>

    suspend fun deleteAccount(onDeleteCloudData: suspend (uid: String) -> Result<Unit>): DeleteAccountResult

    suspend fun signOut()
}
