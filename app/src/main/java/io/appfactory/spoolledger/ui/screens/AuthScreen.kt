package io.appfactory.spoolledger.ui.screens

import android.app.Activity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.platform.AccountState
import io.appfactory.spoolledger.ui.AuthUiState
import io.appfactory.spoolledger.ui.components.IndustrialCard
import io.appfactory.spoolledger.ui.components.TestTags
import io.appfactory.spoolledger.ui.findActivity
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    accountState: AccountState,
    authFlow: AuthUiState,
    isLiveFirebaseConfigured: Boolean,
    onSignInWithGoogle: (Activity?) -> Unit,
    onSignInWithEmail: (email: String, password: String) -> Unit,
    onCreateAccountWithEmail: (displayName: String, email: String, password: String) -> Unit,
    onSendPasswordReset: (email: String) -> Unit,
    onClearMessages: () -> Unit,
    onContinueOffline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activity = LocalContext.current.findActivity()
    var isCreateAccount by rememberSaveable { mutableStateOf(false) }
    var displayName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var showForgotDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(accountState) {
        if (accountState is AccountState.SignedIn) onContinueOffline()
    }

    Scaffold(
        modifier = modifier.semantics { testTagsAsResourceId = true },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.auth_title), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onContinueOffline) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        AuthScrollBody(
            isCreateAccount = isCreateAccount,
            displayName = displayName,
            email = email,
            password = password,
            passwordVisible = passwordVisible,
            authFlow = authFlow,
            isLiveFirebaseConfigured = isLiveFirebaseConfigured,
            onSignInGoogle = { onSignInWithGoogle(activity) },
            onToggleMode = { create ->
                isCreateAccount = create
                onClearMessages()
            },
            onDisplayNameChange = { displayName = it },
            onEmailChange = { email = it },
            onPasswordChange = { password = it },
            onTogglePasswordVisible = { passwordVisible = !passwordVisible },
            onForgotPassword = { showForgotDialog = true },
            onSubmit = {
                if (isCreateAccount) {
                    onCreateAccountWithEmail(displayName, email, password)
                } else {
                    onSignInWithEmail(email, password)
                }
            },
            onContinueOffline = onContinueOffline,
            modifier =
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding(),
        )
    }

    if (showForgotDialog) {
        ForgotPasswordDialog(
            initialEmail = email,
            onDismiss = { showForgotDialog = false },
            onSend = { targetEmail ->
                onSendPasswordReset(targetEmail)
                showForgotDialog = false
            },
        )
    }
}

@Composable
private fun AuthScrollBody(
    isCreateAccount: Boolean,
    displayName: String,
    email: String,
    password: String,
    passwordVisible: Boolean,
    authFlow: AuthUiState,
    isLiveFirebaseConfigured: Boolean,
    onSignInGoogle: () -> Unit,
    onToggleMode: (Boolean) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onForgotPassword: () -> Unit,
    onSubmit: () -> Unit,
    onContinueOffline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AuthHeroCard(isCreateAccount = isCreateAccount, isLiveFirebaseConfigured = isLiveFirebaseConfigured)
        AuthGoogleButtonCard(isBusy = authFlow.isBusy, onClick = onSignInGoogle)
        AuthEmailFormCard(
            isCreateAccount = isCreateAccount,
            displayName = displayName,
            email = email,
            password = password,
            passwordVisible = passwordVisible,
            authFlow = authFlow,
            onToggleMode = onToggleMode,
            onDisplayNameChange = onDisplayNameChange,
            onEmailChange = onEmailChange,
            onPasswordChange = onPasswordChange,
            onTogglePasswordVisible = onTogglePasswordVisible,
            onForgotPassword = onForgotPassword,
            onSubmit = onSubmit,
        )
        OutlinedButton(
            onClick = onContinueOffline,
            modifier = Modifier.fillMaxWidth().testTag(TestTags.BTN_AUTH_CONTINUE_OFFLINE),
        ) {
            Text(
                stringResource(R.string.auth_btn_continue_offline),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun AuthHeroCard(
    isCreateAccount: Boolean,
    isLiveFirebaseConfigured: Boolean,
) {
    IndustrialCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpoolSyncEmblemCanvas(modifier = Modifier.size(72.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text =
                    stringResource(
                        if (isCreateAccount) R.string.auth_hero_title_create else R.string.auth_hero_title_signin,
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.auth_hero_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!isLiveFirebaseConfigured) {
                    Text(
                        text = stringResource(R.string.auth_hero_demo_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthGoogleButtonCard(
    isBusy: Boolean,
    onClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = onClick,
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag(TestTags.BTN_AUTH_GOOGLE),
        ) {
            if (isBusy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Icon(Icons.Outlined.CloudSync, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.auth_btn_google), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.auth_or_email),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun AuthEmailFormCard(
    isCreateAccount: Boolean,
    displayName: String,
    email: String,
    password: String,
    passwordVisible: Boolean,
    authFlow: AuthUiState,
    onToggleMode: (Boolean) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onForgotPassword: () -> Unit,
    onSubmit: () -> Unit,
) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AuthModeChips(isCreateAccount = isCreateAccount, onToggleMode = onToggleMode)
            AuthEmailInputs(
                isCreateAccount = isCreateAccount,
                displayName = displayName,
                email = email,
                password = password,
                passwordVisible = passwordVisible,
                onDisplayNameChange = onDisplayNameChange,
                onEmailChange = onEmailChange,
                onPasswordChange = onPasswordChange,
                onTogglePasswordVisible = onTogglePasswordVisible,
            )
            AuthFeedbackBanners(authFlow = authFlow)
            Button(
                onClick = onSubmit,
                enabled = !authFlow.isBusy,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.BTN_AUTH_SUBMIT_EMAIL),
            ) {
                Text(
                    text =
                    stringResource(
                        if (isCreateAccount) R.string.auth_btn_create_submit else R.string.auth_btn_email_submit,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!isCreateAccount) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    TextButton(
                        onClick = onForgotPassword,
                        modifier = Modifier.testTag(TestTags.BTN_AUTH_FORGOT_PASSWORD),
                    ) {
                        Text(stringResource(R.string.auth_btn_forgot))
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthModeChips(
    isCreateAccount: Boolean,
    onToggleMode: (Boolean) -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = !isCreateAccount,
            onClick = { onToggleMode(false) },
            label = { Text(stringResource(R.string.auth_tab_sign_in), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.weight(1f).testTag(TestTags.TAB_AUTH_SIGN_IN),
        )
        FilterChip(
            selected = isCreateAccount,
            onClick = { onToggleMode(true) },
            label = { Text(stringResource(R.string.auth_tab_create), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.weight(1f).testTag(TestTags.TAB_AUTH_CREATE),
        )
    }
}

@Composable
private fun AuthEmailInputs(
    isCreateAccount: Boolean,
    displayName: String,
    email: String,
    password: String,
    passwordVisible: Boolean,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
) {
    if (isCreateAccount) {
        OutlinedTextField(
            value = displayName,
            onValueChange = onDisplayNameChange,
            label = { Text(stringResource(R.string.auth_label_studio_name)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_AUTH_NAME),
        )
    }
    OutlinedTextField(
        value = email,
        onValueChange = onEmailChange,
        label = { Text(stringResource(R.string.auth_label_email)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_AUTH_EMAIL),
    )
    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        label = { Text(stringResource(R.string.auth_label_password)) },
        singleLine = true,
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = onTogglePasswordVisible) {
                Icon(
                    imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription =
                    stringResource(
                        if (passwordVisible) R.string.cd_hide_password else R.string.cd_show_password,
                    ),
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_AUTH_PASSWORD),
    )
}

@Composable
private fun AuthFeedbackBanners(authFlow: AuthUiState) {
    authFlow.errorMessage?.let { err ->
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = err.asString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(10.dp),
            )
        }
    }
    authFlow.infoMessage?.let { info ->
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = info.asString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(10.dp),
            )
        }
    }
}

@Composable
private fun ForgotPasswordDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onSend: (String) -> Unit,
) {
    var resetEmail by rememberSaveable(initialEmail) { mutableStateOf(initialEmail) }
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 520.dp),
        title = { Text(stringResource(R.string.auth_reset_title), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.auth_reset_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = resetEmail,
                    onValueChange = { resetEmail = it },
                    label = { Text(stringResource(R.string.auth_label_email)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSend(resetEmail) }) { Text(stringResource(R.string.auth_reset_btn_send)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
fun SpoolSyncEmblemCanvas(modifier: Modifier = Modifier) {
    val orange = MaterialTheme.colorScheme.primary
    val violet = MaterialTheme.colorScheme.secondary
    val flange = MaterialTheme.colorScheme.surfaceContainerHigh
    val hub = MaterialTheme.colorScheme.surfaceContainerLowest
    val outline = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = modifier.clearAndSetSemantics {}) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.44f
        drawCircle(color = flange, radius = r, center = c)
        drawCircle(color = outline, radius = r, center = c, style = Stroke(width = 1.5.dp.toPx()))
        drawArc(
            color = orange,
            startAngle = -110f,
            sweepAngle = 250f,
            useCenter = false,
            topLeft = Offset(c.x - r * 0.7f, c.y - r * 0.7f),
            size = Size(r * 1.4f, r * 1.4f),
            style = Stroke(width = r * 0.28f, cap = StrokeCap.Round),
        )
        drawArc(
            color = violet,
            startAngle = 155f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = Offset(c.x - r * 0.7f, c.y - r * 0.7f),
            size = Size(r * 1.4f, r * 1.4f),
            style = Stroke(width = r * 0.22f, cap = StrokeCap.Round),
        )
        drawCircle(color = hub, radius = r * 0.42f, center = c)
        drawCircle(color = outline, radius = r * 0.42f, center = c, style = Stroke(width = 1.25.dp.toPx()))
        for (i in 0 until 3) {
            val rad = (i * 120.0 - 30.0) * PI / 180.0
            drawLine(
                color = violet,
                start = Offset(c.x + (r * 0.16f * cos(rad)).toFloat(), c.y + (r * 0.16f * sin(rad)).toFloat()),
                end = Offset(c.x + (r * 0.34f * cos(rad)).toFloat(), c.y + (r * 0.34f * sin(rad)).toFloat()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}
