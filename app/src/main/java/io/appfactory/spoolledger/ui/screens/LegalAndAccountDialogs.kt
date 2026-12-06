package io.appfactory.spoolledger.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.platform.AccountState
import io.appfactory.spoolledger.platform.AuthProvider
import io.appfactory.spoolledger.platform.DistributionInfo
import io.appfactory.spoolledger.ui.AuthUiState
import io.appfactory.spoolledger.ui.StudioHubLinks
import io.appfactory.spoolledger.ui.UiText
import io.appfactory.spoolledger.ui.components.TestTags
import io.appfactory.spoolledger.ui.findActivity
import io.appfactory.spoolledger.ui.openExternalUrl

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LogoutConfirmDialog(
    onDismiss: () -> Unit,
    onConfirmLogout: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_logout_title), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = stringResource(R.string.dialog_logout_body),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmLogout,
                modifier = Modifier.testTag(TestTags.BTN_CONFIRM_LOGOUT),
            ) {
                Text(stringResource(R.string.settings_btn_log_out))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DeleteAccountStepOneDialog(
    onDismiss: () -> Unit,
    onContinueToFinalConfirm: () -> Unit,
    onPostStatus: (UiText) -> Unit = {},
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_delete1_title), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.dialog_delete1_body),
                    style = MaterialTheme.typography.bodyMedium,
                )
                TextButton(
                    onClick = {
                        openExternalUrl(
                            context = context,
                            url = StudioHubLinks.DELETE_ACCOUNT_URL,
                            onFallback = onPostStatus,
                        )
                    },
                    modifier = Modifier.testTag(TestTags.BTN_DELETE_ACCOUNT_WEB),
                ) {
                    Text(stringResource(R.string.settings_btn_delete_account_web))
                }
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
                Text(stringResource(R.string.action_continue))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.dialog_delete1_keep)) }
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
    val accountLabel = accountEmail.ifBlank { stringResource(R.string.dialog_delete2_fallback_profile) }
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_delete2_title), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.dialog_delete2_account_label, accountLabel),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = stringResource(R.string.dialog_delete2_warning),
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
                Text(stringResource(R.string.dialog_delete2_btn_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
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
    val activity = LocalContext.current.findActivity()
    val signedIn = accountState as? AccountState.SignedIn
    val isGoogleProvider = signedIn?.provider == AuthProvider.GOOGLE
    var password by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 520.dp).semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_reauth_title), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text =
                    authFlow.reauthPromptMessage?.asString()
                        ?: stringResource(R.string.dialog_reauth_default_msg),
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (!isGoogleProvider) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(stringResource(R.string.dialog_reauth_label_password)) },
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
                            text = err.asString(),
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
                    val btnRes =
                        if (isGoogleProvider) {
                            R.string.dialog_reauth_btn_google
                        } else {
                            R.string.dialog_reauth_btn_email
                        }
                    Text(stringResource(btnRes))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ClearCacheConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(
                stringResource(R.string.dialog_clear_cache_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = stringResource(R.string.dialog_clear_cache_body),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag(TestTags.BTN_CONFIRM_CLEAR_CACHE),
            ) { Text(stringResource(R.string.settings_btn_clear_cache)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun PrivacyPolicyDialog(
    onPostStatus: (UiText) -> Unit = {},
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val body =
        stringResource(
            if (DistributionInfo.IS_FOSS) R.string.legal_privacy_foss else R.string.legal_privacy_play,
        )
    ScrollableDocumentDialog(
        title = stringResource(R.string.settings_btn_privacy_policy),
        body = body,
        onDismiss = onDismiss,
        footerContent = {
            TextButton(
                onClick = {
                    openExternalUrl(
                        context = context,
                        url = StudioHubLinks.PRIVACY_POLICY_URL,
                        onFallback = onPostStatus,
                    )
                },
                modifier = Modifier.testTag(TestTags.BTN_PRIVACY_POLICY_WEB),
            ) {
                Text(stringResource(R.string.settings_btn_privacy_policy_web))
            }
        },
    )
}

@Composable
fun TermsOfServiceDialog(onDismiss: () -> Unit) {
    ScrollableDocumentDialog(
        title = stringResource(R.string.settings_btn_terms),
        body = stringResource(R.string.legal_terms_body),
        onDismiss = onDismiss,
    )
}

@Composable
fun OpenSourceLicensesDialog(onDismiss: () -> Unit) {
    ScrollableDocumentDialog(
        title = stringResource(R.string.settings_btn_licenses),
        body = stringResource(R.string.legal_licenses_body),
        onDismiss = onDismiss,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ScrollableDocumentDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit,
    footerContent: (@Composable () -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(text = body, style = MaterialTheme.typography.bodyMedium)
                footerContent?.invoke()
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag(TestTags.BTN_CLOSE_DOC_DIALOG),
            ) { Text(stringResource(R.string.action_close)) }
        },
    )
}
