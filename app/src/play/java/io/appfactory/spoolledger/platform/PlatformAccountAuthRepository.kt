package io.appfactory.spoolledger.platform

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val MIN_PASSWORD_LENGTH = 6
private const val RECENT_AUTH_WINDOW_MS = 4 * 60 * 1000L
private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

/**
 * Play-flavor Google OAuth (Credential Manager) + Email/Password + Tenant-isolated Firebase Auth.
 * Automatically falls back to Local Preview mode when `google-services.json` is absent
 * in public CI or Robolectric tests.
 */
class PlatformAccountAuthRepository(
    private val context: Context,
) : AccountAuthRepository {
    private val _accountState = MutableStateFlow<AccountState>(AccountState.SignedOut)
    override val accountState: StateFlow<AccountState> = _accountState.asStateFlow()

    private var lastReauthenticatedAtMs: Long = 0L

    override val isFirebaseConfigured: Boolean
        get() = PlayFirebaseEnv.isFirebaseAuthReady(context)

    override val capabilities: AuthCapabilities
        get() =
            AuthCapabilities(
                isSignInSupported = true,
                isEmailAuthSupported = true,
                isCloudSyncSupported = true,
                isLiveFirebaseConfigured = isFirebaseConfigured,
            )

    init {
        if (isFirebaseConfigured) {
            PlayFirebaseEnv.tenantAuth().currentUser?.let { user ->
                val provider =
                    if (user.providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }) {
                        AuthProvider.GOOGLE
                    } else {
                        AuthProvider.EMAIL
                    }
                _accountState.value = user.toSignedInState(provider)
            }
        }
    }

    override suspend fun signInWithGoogle(activity: Activity?): Result<AccountState.SignedIn> {
        val webClientId = PlayFirebaseEnv.resolveWebClientId(context)
        val resolvedActivity = activity ?: PlayFirebaseEnv.unwrapActivity(context)
        return if (!isFirebaseConfigured) {
            previewSignedIn(
                uid = "preview-google-maker",
                displayName = "Maker Bench (Preview)",
                email = "maker.preview@spoolledger.app",
            )
        } else if (webClientId.isBlank() || resolvedActivity == null) {
            Result.failure(
                IllegalStateException(
                    "Google Sign-In is unavailable right now. Try Email Sign-In or continue offline.",
                ),
            )
        } else {
            runCatching {
                val googleCred = requestGoogleIdCredential(resolvedActivity, webClientId)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val authTask = PlayFirebaseEnv.tenantAuth().signInWithCredential(firebaseCred)
                val authResult = PlayFirebaseEnv.awaitTask(authTask)
                val user = checkNotNull(authResult.user) { "Authentication returned no user." }
                lastReauthenticatedAtMs = System.currentTimeMillis()
                val signedIn =
                    AccountState.SignedIn(
                        uid = user.uid,
                        displayName = user.displayName ?: googleCred.displayName ?: "Maker Bench User",
                        email = user.email ?: googleCred.id,
                        provider = AuthProvider.GOOGLE,
                        isPreviewSession = false,
                    )
                _accountState.value = signedIn
                signedIn
            }.recoverCatching { err ->
                if (err is CancellationException) throw err
                throw IllegalStateException(PlayAuthErrorMapper.map(err), err)
            }
        }
    }

    override suspend fun signInWithEmail(
        email: String,
        password: String,
    ): Result<AccountState.SignedIn> {
        val cleanEmail = email.trim()
        val validationError = validateCredentials(cleanEmail, password)
        return if (validationError != null) {
            Result.failure(IllegalArgumentException(validationError))
        } else if (!isFirebaseConfigured) {
            val previewName = cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
            previewSignedIn(
                uid = "preview-email-${cleanEmail.hashCode().toUInt()}",
                displayName = previewName.ifBlank { "Maker Bench User" },
                email = cleanEmail,
            )
        } else {
            runCatching {
                val task = PlayFirebaseEnv.tenantAuth().signInWithEmailAndPassword(cleanEmail, password)
                val authResult = PlayFirebaseEnv.awaitTask(task)
                val user = checkNotNull(authResult.user) { "Authentication returned no user." }
                lastReauthenticatedAtMs = System.currentTimeMillis()
                val signedIn = user.toSignedInState(AuthProvider.EMAIL)
                _accountState.value = signedIn
                signedIn
            }.recoverCatching { err ->
                if (err is CancellationException) throw err
                throw IllegalStateException(PlayAuthErrorMapper.map(err), err)
            }
        }
    }

    override suspend fun createAccountWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): Result<AccountState.SignedIn> {
        val cleanEmail = email.trim()
        val cleanName = displayName.trim().ifBlank { cleanEmail.substringBefore("@") }
        val validationError = validateCredentials(cleanEmail, password)
        return if (validationError != null) {
            Result.failure(IllegalArgumentException(validationError))
        } else if (!isFirebaseConfigured) {
            previewSignedIn(
                uid = "preview-email-${cleanEmail.hashCode().toUInt()}",
                displayName = cleanName.ifBlank { "Maker Bench User" },
                email = cleanEmail,
            )
        } else {
            runCatching {
                val task = PlayFirebaseEnv.tenantAuth().createUserWithEmailAndPassword(cleanEmail, password)
                val authResult = PlayFirebaseEnv.awaitTask(task)
                val user = checkNotNull(authResult.user) { "Account creation returned no user." }
                if (cleanName.isNotBlank()) {
                    val profile = UserProfileChangeRequest.Builder().setDisplayName(cleanName).build()
                    PlayFirebaseEnv.awaitTask(user.updateProfile(profile))
                }
                lastReauthenticatedAtMs = System.currentTimeMillis()
                val signedIn = user.toSignedInState(AuthProvider.EMAIL, fallbackName = cleanName)
                _accountState.value = signedIn
                signedIn
            }.recoverCatching { err ->
                if (err is CancellationException) throw err
                throw IllegalStateException(PlayAuthErrorMapper.map(err), err)
            }
        }
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> {
        val cleanEmail = email.trim()
        return if (!EMAIL_REGEX.matches(cleanEmail)) {
            Result.failure(IllegalArgumentException("Please enter a valid email address."))
        } else if (!isFirebaseConfigured) {
            Result.success(Unit)
        } else {
            runCatching {
                PlayFirebaseEnv.awaitTask(PlayFirebaseEnv.tenantAuth().sendPasswordResetEmail(cleanEmail))
                Unit
            }.recoverCatching { err ->
                if (err is CancellationException) throw err
                throw IllegalStateException(PlayAuthErrorMapper.map(err), err)
            }
        }
    }

    override suspend fun reauthenticateWithGoogle(activity: Activity?): Result<Unit> {
        val currentSession = _accountState.value as? AccountState.SignedIn
        val webClientId = PlayFirebaseEnv.resolveWebClientId(context)
        val resolvedActivity = activity ?: PlayFirebaseEnv.unwrapActivity(context)
        return if (!isFirebaseConfigured || currentSession?.isPreviewSession == true) {
            lastReauthenticatedAtMs = System.currentTimeMillis()
            Result.success(Unit)
        } else if (webClientId.isBlank() || resolvedActivity == null) {
            Result.failure(
                IllegalStateException("Google verification unavailable. Please sign out and sign in again."),
            )
        } else {
            runCatching {
                val user =
                    PlayFirebaseEnv.tenantAuth().currentUser
                        ?: error("Please sign in first before verifying your account.")
                val googleCred = requestGoogleIdCredential(resolvedActivity, webClientId)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                PlayFirebaseEnv.awaitTask(user.reauthenticate(firebaseCred))
                lastReauthenticatedAtMs = System.currentTimeMillis()
                Unit
            }.recoverCatching { err ->
                if (err is CancellationException) throw err
                throw IllegalStateException(PlayAuthErrorMapper.map(err), err)
            }
        }
    }

    override suspend fun reauthenticateWithEmail(password: String): Result<Unit> =
        when {
            password.length < MIN_PASSWORD_LENGTH ->
                Result.failure(
                    IllegalArgumentException("Enter your password (at least $MIN_PASSWORD_LENGTH characters)."),
                )
            !isFirebaseConfigured -> {
                lastReauthenticatedAtMs = System.currentTimeMillis()
                Result.success(Unit)
            }
            else ->
                runCatching {
                    val user =
                        PlayFirebaseEnv.tenantAuth().currentUser
                            ?: error("Please sign in first before verifying your account.")
                    val email = user.email?.takeIf { it.isNotBlank() } ?: error("No email is linked to this account.")
                    val cred = EmailAuthProvider.getCredential(email, password)
                    PlayFirebaseEnv.awaitTask(user.reauthenticate(cred))
                    lastReauthenticatedAtMs = System.currentTimeMillis()
                    Unit
                }.recoverCatching { err ->
                    if (err is CancellationException) throw err
                    throw IllegalStateException(PlayAuthErrorMapper.map(err), err)
                }
        }

    override suspend fun deleteAccount(onDeleteCloudData: suspend (uid: String) -> Result<Unit>): DeleteAccountResult {
        val currentAccount = _accountState.value as? AccountState.SignedIn
        return when {
            currentAccount == null ->
                DeleteAccountResult.Failure("No active account session was found.")
            !isFirebaseConfigured || currentAccount.isPreviewSession ->
                onDeleteCloudData(currentAccount.uid).fold(
                    onSuccess = {
                        _accountState.value = AccountState.SignedOut
                        DeleteAccountResult.Success
                    },
                    onFailure = { err -> DeleteAccountResult.Failure(PlayAuthErrorMapper.map(err)) },
                )
            else -> deleteLiveFirebaseAccount(onDeleteCloudData)
        }
    }

    override suspend fun signOut() {
        if (isFirebaseConfigured) {
            PlayFirebaseEnv.tenantAuth().signOut()
        }
        lastReauthenticatedAtMs = 0L
        _accountState.value = AccountState.SignedOut
    }

    private suspend fun deleteLiveFirebaseAccount(
        onDeleteCloudData: suspend (uid: String) -> Result<Unit>,
    ): DeleteAccountResult {
        val user = PlayFirebaseEnv.tenantAuth().currentUser
        return if (user == null) {
            _accountState.value = AccountState.SignedOut
            DeleteAccountResult.Failure("Your session expired. Sign in again to delete your account.")
        } else if (!isRecentlyAuthenticated(user, lastReauthenticatedAtMs)) {
            DeleteAccountResult.RequiresRecentLogin(
                "For your security, please verify your sign-in before deleting your cloud account.",
            )
        } else {
            val cloudDelete = onDeleteCloudData(user.uid)
            if (cloudDelete.isFailure) {
                DeleteAccountResult.Failure(
                    PlayAuthErrorMapper.map(cloudDelete.exceptionOrNull() ?: IllegalStateException()),
                )
            } else {
                runCatching {
                    PlayFirebaseEnv.awaitTask(user.delete())
                    _accountState.value = AccountState.SignedOut
                    DeleteAccountResult.Success
                }.getOrElse { err ->
                    if (err is CancellationException) throw err
                    if (err is FirebaseAuthRecentLoginRequiredException) {
                        DeleteAccountResult.RequiresRecentLogin(PlayAuthErrorMapper.map(err))
                    } else {
                        DeleteAccountResult.Failure(PlayAuthErrorMapper.map(err))
                    }
                }
            }
        }
    }

    private fun previewSignedIn(
        uid: String,
        displayName: String,
        email: String,
    ): Result<AccountState.SignedIn> {
        val preview =
            AccountState.SignedIn(
                uid = uid,
                displayName = displayName,
                email = email,
                provider = AuthProvider.LOCAL_PREVIEW,
                isPreviewSession = true,
            )
        lastReauthenticatedAtMs = System.currentTimeMillis()
        _accountState.value = preview
        return Result.success(preview)
    }

    private suspend fun requestGoogleIdCredential(
        activity: Activity,
        webClientId: String,
    ): GoogleIdTokenCredential {
        val googleIdOption =
            GetGoogleIdOption
                .Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
        val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
        val response = CredentialManager.create(activity).getCredential(activity, request)
        return GoogleIdTokenCredential.createFrom(response.credential.data)
    }
}

private fun validateCredentials(
    email: String,
    password: String,
): String? =
    when {
        !EMAIL_REGEX.matches(email) -> "Please enter a valid email address."
        password.length < MIN_PASSWORD_LENGTH ->
            "Password must be at least $MIN_PASSWORD_LENGTH characters."
        else -> null
    }

private fun isRecentlyAuthenticated(
    user: FirebaseUser,
    lastReauthMs: Long,
): Boolean {
    val now = System.currentTimeMillis()
    val lastSignInMs = user.metadata?.lastSignInTimestamp ?: 0L
    val recentSignIn = lastSignInMs > 0L && (now - lastSignInMs) <= RECENT_AUTH_WINDOW_MS
    val recentReauth = lastReauthMs > 0L && (now - lastReauthMs) <= RECENT_AUTH_WINDOW_MS
    return recentSignIn || recentReauth
}

private fun FirebaseUser.toSignedInState(
    provider: AuthProvider,
    fallbackName: String = "Maker Bench User",
): AccountState.SignedIn =
    AccountState.SignedIn(
        uid = uid,
        displayName = displayName?.takeIf { it.isNotBlank() } ?: fallbackName,
        email = email.orEmpty(),
        provider = provider,
        isPreviewSession = false,
    )
