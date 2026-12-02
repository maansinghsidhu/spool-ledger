package io.appfactory.spoolledger.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import io.appfactory.spoolledger.platform.AccountState
import io.appfactory.spoolledger.platform.AuthProvider
import io.appfactory.spoolledger.platform.DistributionInfo
import io.appfactory.spoolledger.ui.AuthUiState
import io.appfactory.spoolledger.ui.components.TestTags

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LogoutConfirmDialog(
    onDismiss: () -> Unit,
    onConfirmLogout: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text("Log Out of Cloud Account?", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text =
                    "Your local on-device spool vault, print logs, and saved quotes stay safe on this device. " +
                        "Cloud backup will pause until you sign back in.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmLogout,
                modifier = Modifier.testTag(TestTags.BTN_CONFIRM_LOGOUT),
            ) {
                Text("Log Out")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DeleteAccountStepOneDialog(
    onDismiss: () -> Unit,
    onContinueToFinalConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text("Delete Cloud Account?", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text =
                    "This permanently removes your SpoolLedger cloud account and all synced cloud backups " +
                        "and preferences. Local spools stored on your device stay unless you uninstall the app.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onContinueToFinalConfirm,
                colors =
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier.testTag(TestTags.BTN_DELETE_STEP1_CONFIRM),
            ) {
                Text("Continue")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Keep Account") }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DeleteAccountStepTwoDialog(
    accountEmail: String,
    onDismiss: () -> Unit,
    onPermanentDelete: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text("Confirm Permanent Deletion", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Account: ${accountEmail.ifBlank { "Signed-in Bench Profile" }}",
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = "This action cannot be undone. Your cloud data and login credentials will be erased.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onPermanentDelete,
                colors =
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier.testTag(TestTags.BTN_DELETE_STEP2_CONFIRM),
            ) {
                Text("Delete Account Forever")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ReauthenticateForDeleteDialog(
    accountState: AccountState,
    authFlow: AuthUiState,
    onReauthGoogle: (Activity?) -> Unit,
    onReauthEmail: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val activity = LocalContext.current as? Activity
    val signedIn = accountState as? AccountState.SignedIn
    val isGoogleProvider = signedIn?.provider == AuthProvider.GOOGLE
    var password by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text("Verify Your Sign-In", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text =
                    authFlow.reauthPromptMessage
                        ?: "For your security, verify your sign-in before deleting your cloud account.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (!isGoogleProvider) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Current Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                authFlow.reauthErrorMessage?.let { err ->
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !authFlow.isBusy,
                onClick = {
                    if (isGoogleProvider) onReauthGoogle(activity) else onReauthEmail(password)
                },
                colors =
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) {
                if (authFlow.isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (isGoogleProvider) "Verify with Google" else "Verify & Delete")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun ClearCacheConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clear Local Cache?", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text =
                    "Clears temporary exported quote PDFs and cached advisor responses. " +
                        "Your spools and saved quotes stay untouched.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) { Text("Clear Cache") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
    val body =
        if (DistributionInfo.IS_FOSS) {
            "SpoolLedger (FOSS Edition) operates 100% offline with zero network permissions, zero ads, and " +
                "zero analytics or telemetry.\n\n" +
                "All filament spools, print job deductions, drying cycles, and cost quotes are stored exclusively " +
                "in your device's local database and preferences. You can export or delete your data anytime."
        } else {
            "SpoolLedger stores your spool vault, print logs, and cost quotes locally on your device first.\n\n" +
                "Optional Account & Cloud Sync: If you choose to sign in with Google or Email/Password, " +
                "SpoolLedger stores your encrypted vault snapshot and workshop preferences in a dedicated, " +
                "isolated cloud workspace for SpoolLedger.\n\n" +
                "Zero Ads & Zero Data Selling: SpoolLedger contains no ad SDKs and never sells your data. " +
                "You can export JSON/CSV backups or permanently delete your cloud account and synced data " +
                "anytime in Settings -> Account."
        }
    ScrollableDocumentDialog(title = "Privacy Policy", body = body, onDismiss = onDismiss)
}

@Composable
fun TermsOfServiceDialog(onDismiss: () -> Unit) {
    val body =
        "SpoolLedger is provided as a workshop utility for tracking 3D printing filament inventory, " +
            "estimating print material and power costs, and logging drying cycles.\n\n" +
            "Cost quotes and smart material suggestions are estimates — always verify nozzle/bed " +
            "temperatures, spool weights, and customer pricing before commercial production.\n\n" +
            "SpoolLedger is open-source software licensed under the MIT License. Optional Google Play " +
            "subscriptions or upgrades are governed by Google Play's billing and refund terms."
    ScrollableDocumentDialog(title = "Terms of Service", body = body, onDismiss = onDismiss)
}

@Composable
fun OpenSourceLicensesDialog(onDismiss: () -> Unit) {
    val body =
        "SpoolLedger — MIT License\n\n" +
            "Bundled Fonts (SIL Open Font License 1.1):\n" +
            "• Space Grotesk\n• IBM Plex Sans\n• JetBrains Mono\n\n" +
            "Libraries (Apache License 2.0):\n" +
            "• Kotlin & kotlinx.coroutines & kotlinx.serialization\n" +
            "• AndroidX Jetpack Compose, Material 3, Room, DataStore, Glance, Navigation"
    ScrollableDocumentDialog(title = "Open-Source Licenses", body = body, onDismiss = onDismiss)
}

@Composable
private fun ScrollableDocumentDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(text = body, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}
