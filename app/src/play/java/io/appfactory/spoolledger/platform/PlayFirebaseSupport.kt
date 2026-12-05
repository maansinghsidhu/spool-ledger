package io.appfactory.spoolledger.platform

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import io.appfactory.spoolledger.BuildConfig
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal object PlayFirebaseEnv {
    const val DEFAULT_TENANT_ID = "spool-ledger-lpzp8"
    const val DEFAULT_DATABASE_ID = "spool-ledger"

    fun isRobolectricHost(): Boolean =
        Build.FINGERPRINT.contains("robolectric", ignoreCase = true) ||
            Build.HARDWARE.contains("robolectric", ignoreCase = true) ||
            runCatching { Class.forName("org.robolectric.Robolectric") }.isSuccess

    fun configuredTenantId(): String =
        BuildConfig.FIREBASE_TENANT_ID.trim().ifEmpty { DEFAULT_TENANT_ID }

    fun configuredFirestoreDbId(): String =
        BuildConfig.FIRESTORE_DATABASE_ID.trim().ifEmpty { DEFAULT_DATABASE_ID }

    fun ensureFirebaseInitialized(context: Context): Boolean =
        when {
            isRobolectricHost() -> false
            FirebaseApp.getApps(context).isNotEmpty() -> true
            else ->
                runCatching { FirebaseApp.initializeApp(context) != null }
                    .getOrDefault(false)
        }

    fun isFirebaseAuthReady(context: Context): Boolean =
        configuredTenantId().isNotEmpty() && ensureFirebaseInitialized(context)

    fun tenantAuth(): FirebaseAuth =
        FirebaseAuth.getInstance().apply {
            val tenant = configuredTenantId()
            if (tenant.isNotEmpty() && tenantId != tenant) {
                setTenantId(tenant)
            }
        }

    fun isolatedFirestore(): FirebaseFirestore =
        FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(),
            configuredFirestoreDbId(),
        )

    fun resolveWebClientId(context: Context): String {
        val explicit = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
        return if (explicit.isNotEmpty()) {
            explicit
        } else {
            listOf(
                context.packageName,
                BuildConfig.APPLICATION_ID,
                BuildConfig.APPLICATION_ID.removeSuffix(".debug"),
            ).distinct().firstNotNullOfOrNull { pkg ->
                val resId = context.resources.getIdentifier("default_web_client_id", "string", pkg)
                if (resId != 0) context.getString(resId).trim().ifEmpty { null } else null
            }.orEmpty()
        }
    }

    tailrec fun unwrapActivity(context: Context): Activity? =
        when (context) {
            is Activity -> context
            is ContextWrapper -> unwrapActivity(context.baseContext)
            else -> null
        }

    suspend fun <T> awaitTask(task: Task<T>): T =
        suspendCancellableCoroutine { cont ->
            task
                .addOnSuccessListener { res -> if (cont.isActive) cont.resume(res) }
                .addOnFailureListener { err -> if (cont.isActive) cont.resumeWithException(err) }
                .addOnCanceledListener { if (cont.isActive) cont.cancel() }
        }
}

internal class SyncPayloadTooLargeException(
    message: String,
) : IllegalStateException(message)

internal object PlayAuthErrorMapper {
    fun map(error: Throwable): String =
        when (error) {
            is SyncPayloadTooLargeException ->
                error.message ?: "Your vault backup exceeds the 500 KB cloud sync limit."
            is GetCredentialCancellationException -> "Google Sign-In was canceled."
            is NoCredentialException ->
                "No Google account was found on this device. Try Email Sign-In or continue offline."
            is GetCredentialException ->
                "Unable to sign in with Google right now. Try Email Sign-In or continue offline."
            is FirebaseAuthWeakPasswordException ->
                "Choose a stronger password with at least 6 characters."
            is FirebaseAuthUserCollisionException ->
                "An account with this email already exists. Try signing in instead."
            is FirebaseAuthInvalidUserException ->
                "No SpoolLedger account was found for that email address."
            is FirebaseAuthInvalidCredentialsException ->
                "That email or password didn't match. Please double-check and try again."
            is FirebaseAuthRecentLoginRequiredException ->
                "For your security, please verify your sign-in again before deleting your account."
            is FirebaseAuthException -> mapAuthCode(error.errorCode)
            is FirebaseNetworkException ->
                "You appear to be offline. Connect to the internet or continue offline."
            is FirebaseTooManyRequestsException ->
                "Too many attempts right now. Please wait a minute and try again."
            is FirebaseFirestoreException -> mapFirestoreCode(error.code)
            is FirebaseException ->
                "Cloud service is temporarily unavailable. Your local vault remains safe on-device."
            else -> "Unable to complete request right now. Please try again or continue offline."
        }

    private fun mapAuthCode(code: String): String =
        when (code) {
            "ERROR_INVALID_EMAIL" -> "Please enter a valid email address."
            "ERROR_WRONG_PASSWORD" -> "That password didn't match. Try again or reset your password."
            "ERROR_USER_NOT_FOUND" -> "No account was found for that email address."
            "ERROR_USER_DISABLED" -> "This account has been disabled."
            "ERROR_EMAIL_ALREADY_IN_USE" -> "An account with this email already exists. Try signing in instead."
            "ERROR_REQUIRES_RECENT_LOGIN" ->
                "For your security, please verify your sign-in again before deleting your account."
            "ERROR_NETWORK_REQUEST_FAILED" ->
                "You appear to be offline. Connect to the internet or continue offline."
            else -> "Authentication could not be completed. Please try again."
        }

    private fun mapFirestoreCode(code: FirebaseFirestoreException.Code): String =
        when (code) {
            FirebaseFirestoreException.Code.UNAVAILABLE ->
                "Cloud sync is unreachable while offline. Your local vault is safe on-device."
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Cloud sync permission check failed. Please sign out and sign back in."
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                "Cloud sync timed out. Please try again on a stronger connection."
            else -> "Cloud sync couldn't finish right now. Please try again shortly."
        }
}
