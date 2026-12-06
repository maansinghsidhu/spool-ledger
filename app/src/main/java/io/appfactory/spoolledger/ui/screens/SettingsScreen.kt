package io.appfactory.spoolledger.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.appfactory.spoolledger.BuildConfig
import io.appfactory.spoolledger.R
import io.appfactory.spoolledger.platform.AccountState
import io.appfactory.spoolledger.platform.AppTier
import io.appfactory.spoolledger.platform.CloudSyncState
import io.appfactory.spoolledger.platform.CloudSyncStatus
import io.appfactory.spoolledger.platform.DistributionInfo
import io.appfactory.spoolledger.ui.SpoolLedgerUiState
import io.appfactory.spoolledger.ui.StudioHubLinks
import io.appfactory.spoolledger.ui.UiText
import io.appfactory.spoolledger.ui.components.IndustrialCard
import io.appfactory.spoolledger.ui.components.ProBadge
import io.appfactory.spoolledger.ui.components.TestTags
import io.appfactory.spoolledger.ui.openExternalUrl
import java.text.DateFormat
import java.util.Date

private enum class SettingsDialogKind {
    NONE,
    IMPORT,
    LOGOUT,
    DELETE_STEP_1,
    DELETE_STEP_2,
    CLEAR_CACHE,
    LANGUAGE,
    PRIVACY,
    TERMS,
    LICENSES,
}

@Composable
fun SettingsScreen(
    state: SpoolLedgerUiState,
    onOpenAuth: () -> Unit,
    onOpenSubscription: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onRequestDeleteAccount: () -> Unit,
    onSetTier: (AppTier) -> Unit,
    onSetDarkTheme: (String) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSaveWorkshopDefaults: (kwhRate: Double, watts: Double, studioName: String) -> Unit,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onImportJson: (String) -> Unit,
    onClearCache: () -> Unit,
    onRateApp: () -> Unit,
    onShareApp: () -> Unit,
    onSendFeedback: () -> Unit,
    onPostStatus: (UiText) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var activeDialog by rememberSaveable { mutableStateOf(SettingsDialogKind.NONE) }

    SettingsListBody(
        state = state,
        onOpenAuth = onOpenAuth,
        onOpenSubscription = onOpenSubscription,
        onSyncNow = onSyncNow,
        onSetTier = onSetTier,
        onSetDarkTheme = onSetDarkTheme,
        onSetDynamicColor = onSetDynamicColor,
        onSetHapticsEnabled = onSetHapticsEnabled,
        onSaveWorkshopDefaults = onSaveWorkshopDefaults,
        onExportJson = onExportJson,
        onExportCsv = onExportCsv,
        onRateApp = onRateApp,
        onShareApp = onShareApp,
        onSendFeedback = onSendFeedback,
        onOpenDialog = { activeDialog = it },
        onOpenDeleteWeb = {
            openExternalUrl(context, StudioHubLinks.DELETE_ACCOUNT_URL, onFallback = onPostStatus)
        },
        onOpenPrivacyWeb = {
            openExternalUrl(context, StudioHubLinks.PRIVACY_POLICY_URL, onFallback = onPostStatus)
        },
        modifier = modifier,
    )

    SettingsDialogsHost(
        activeDialog = activeDialog,
        accountState = state.accountState,
        onChangeDialog = { activeDialog = it },
        onImportJson = onImportJson,
        onSignOut = onSignOut,
        onRequestDeleteAccount = onRequestDeleteAccount,
        onClearCache = onClearCache,
        onPostStatus = onPostStatus,
    )
}

@Composable
private fun SettingsListBody(
    state: SpoolLedgerUiState,
    onOpenAuth: () -> Unit,
    onOpenSubscription: () -> Unit,
    onSyncNow: () -> Unit,
    onSetTier: (AppTier) -> Unit,
    onSetDarkTheme: (String) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSaveWorkshopDefaults: (kwhRate: Double, watts: Double, studioName: String) -> Unit,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onRateApp: () -> Unit,
    onShareApp: () -> Unit,
    onSendFeedback: () -> Unit,
    onOpenDialog: (SettingsDialogKind) -> Unit,
    onOpenDeleteWeb: () -> Unit,
    onOpenPrivacyWeb: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "account_sync") {
            AccountSyncCard(
                state = state,
                onOpenAuth = onOpenAuth,
                onSyncNow = onSyncNow,
                onLogoutClick = { onOpenDialog(SettingsDialogKind.LOGOUT) },
                onDeleteClick = { onOpenDialog(SettingsDialogKind.DELETE_STEP_1) },
                onOpenDeleteWeb = onOpenDeleteWeb,
            )
        }
        item(key = "plan_card") {
            PlanOverviewCard(isPro = state.isPro, onOpenSubscription = onOpenSubscription)
        }
        item(key = "appearance") {
            AppearanceAndPrefsCard(
                darkTheme = state.preferences.darkThemeOverride,
                dynamicColor = state.preferences.dynamicColor,
                hapticsEnabled = state.preferences.hapticsEnabled,
                onSetDarkTheme = onSetDarkTheme,
                onSetDynamicColor = onSetDynamicColor,
                onSetHapticsEnabled = onSetHapticsEnabled,
            )
        }
        item(key = "language") {
            LanguageSectionCard(onOpenLanguagePicker = { onOpenDialog(SettingsDialogKind.LANGUAGE) })
        }
        item(key = "workshop_defaults") {
            WorkshopDefaultsCard(
                defaultKwh = state.preferences.defaultKwhRate,
                defaultWatts = state.preferences.defaultPrinterWatts,
                defaultBrand = state.preferences.studioBrandName,
                onSave = onSaveWorkshopDefaults,
            )
        }
        item(key = "data_privacy") {
            DataPrivacyCard(
                onExportJson = onExportJson,
                onExportCsv = onExportCsv,
                onOpenImport = { onOpenDialog(SettingsDialogKind.IMPORT) },
                onOpenClearCache = { onOpenDialog(SettingsDialogKind.CLEAR_CACHE) },
                onOpenPrivacy = { onOpenDialog(SettingsDialogKind.PRIVACY) },
                onOpenPrivacyWeb = onOpenPrivacyWeb,
                onOpenTerms = { onOpenDialog(SettingsDialogKind.TERMS) },
            )
        }
        item(key = "about_growth") {
            AboutGrowthCard(
                onRateApp = onRateApp,
                onShareApp = onShareApp,
                onSendFeedback = onSendFeedback,
                onOpenLicenses = { onOpenDialog(SettingsDialogKind.LICENSES) },
            )
        }
        item(key = "developer_preview") {
            DeveloperPreviewSection(tier = state.tier, onSetTier = onSetTier)
        }
    }
}

@Composable
private fun SettingsDialogsHost(
    activeDialog: SettingsDialogKind,
    accountState: AccountState,
    onChangeDialog: (SettingsDialogKind) -> Unit,
    onImportJson: (String) -> Unit,
    onSignOut: () -> Unit,
    onRequestDeleteAccount: () -> Unit,
    onClearCache: () -> Unit,
    onPostStatus: (UiText) -> Unit,
) {
    when (activeDialog) {
        SettingsDialogKind.NONE -> Unit
        SettingsDialogKind.IMPORT ->
            ImportBackupDialog(
                onDismiss = { onChangeDialog(SettingsDialogKind.NONE) },
                onImport = { raw ->
                    onImportJson(raw)
                    onChangeDialog(SettingsDialogKind.NONE)
                },
            )
        SettingsDialogKind.LOGOUT ->
            LogoutConfirmDialog(
                onDismiss = { onChangeDialog(SettingsDialogKind.NONE) },
                onConfirmLogout = {
                    onChangeDialog(SettingsDialogKind.NONE)
                    onSignOut()
                },
            )
        SettingsDialogKind.DELETE_STEP_1 ->
            DeleteAccountStepOneDialog(
                onDismiss = { onChangeDialog(SettingsDialogKind.NONE) },
                onContinueToFinalConfirm = { onChangeDialog(SettingsDialogKind.DELETE_STEP_2) },
                onPostStatus = onPostStatus,
            )
        SettingsDialogKind.DELETE_STEP_2 -> {
            val email = (accountState as? AccountState.SignedIn)?.email.orEmpty()
            DeleteAccountStepTwoDialog(
                accountEmail = email,
                onDismiss = { onChangeDialog(SettingsDialogKind.NONE) },
                onPermanentDelete = {
                    onChangeDialog(SettingsDialogKind.NONE)
                    onRequestDeleteAccount()
                },
            )
        }
        SettingsDialogKind.CLEAR_CACHE ->
            ClearCacheConfirmDialog(
                onDismiss = { onChangeDialog(SettingsDialogKind.NONE) },
                onConfirm = {
                    onChangeDialog(SettingsDialogKind.NONE)
                    onClearCache()
                },
            )
        SettingsDialogKind.LANGUAGE -> LanguagePickerDialog { onChangeDialog(SettingsDialogKind.NONE) }
        SettingsDialogKind.PRIVACY ->
            PrivacyPolicyDialog(
                onPostStatus = onPostStatus,
                onDismiss = { onChangeDialog(SettingsDialogKind.NONE) },
            )
        SettingsDialogKind.TERMS -> TermsOfServiceDialog { onChangeDialog(SettingsDialogKind.NONE) }
        SettingsDialogKind.LICENSES -> OpenSourceLicensesDialog { onChangeDialog(SettingsDialogKind.NONE) }
    }
}

@Composable
private fun AccountSyncCard(
    state: SpoolLedgerUiState,
    onOpenAuth: () -> Unit,
    onSyncNow: () -> Unit,
    onLogoutClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onOpenDeleteWeb: () -> Unit,
) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!state.authCapabilities.isSignInSupported) {
                FossOfflineAccountContent()
            } else {
                when (val account = state.accountState) {
                    is AccountState.SignedOut -> SignedOutAccountContent(onOpenAuth = onOpenAuth)
                    is AccountState.SignedIn ->
                        SignedInAccountContent(
                            account = account,
                            syncState = state.cloudSyncState,
                            onSyncNow = onSyncNow,
                            onLogoutClick = onLogoutClick,
                            onDeleteClick = onDeleteClick,
                            onOpenDeleteWeb = onOpenDeleteWeb,
                        )
                }
            }
        }
    }
}

@Composable
private fun FossOfflineAccountContent() {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.settings_foss_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.settings_foss_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Text(
        text = stringResource(R.string.settings_foss_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun SignedOutAccountContent(onOpenAuth: () -> Unit) {
    Text(stringResource(R.string.settings_account_title), style = MaterialTheme.typography.titleMedium)
    Text(
        text = stringResource(R.string.settings_account_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Button(
        onClick = onOpenAuth,
        modifier = Modifier.fillMaxWidth().testTag(TestTags.BTN_OPEN_AUTH),
    ) {
        Icon(Icons.Outlined.CloudSync, contentDescription = null)
        Spacer(Modifier.size(8.dp))
        Text(stringResource(R.string.settings_btn_sign_in), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SignedInAccountContent(
    account: AccountState.SignedIn,
    syncState: CloudSyncState,
    onSyncNow: () -> Unit,
    onLogoutClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onOpenDeleteWeb: () -> Unit,
) {
    SignedInProfileHeader(account = account)
    SignedInSyncStatusRow(syncState = syncState)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton(
            onClick = onSyncNow,
            enabled = syncState.status != CloudSyncStatus.SYNCING,
            modifier = Modifier.weight(1f).testTag(TestTags.BTN_SYNC_NOW),
        ) {
            if (syncState.status == CloudSyncStatus.SYNCING) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.settings_btn_sync_now), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        OutlinedButton(
            onClick = onLogoutClick,
            modifier = Modifier.weight(1f).testTag(TestTags.BTN_LOGOUT),
        ) {
            Text(stringResource(R.string.settings_btn_log_out), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    TextButton(
        onClick = onDeleteClick,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth().testTag(TestTags.BTN_DELETE_ACCOUNT),
    ) {
        Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(6.dp))
        Text(stringResource(R.string.settings_btn_delete_account), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    TextButton(
        onClick = onOpenDeleteWeb,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.settings_btn_delete_account_web), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SignedInProfileHeader(account: AccountState.SignedIn) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
            Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = account.initials,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = account.displayName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = account.email.ifBlank { account.providerLabel },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        ProBadge(label = account.providerLabel.uppercase())
    }
}

@Composable
private fun SignedInSyncStatusRow(syncState: CloudSyncState) {
    val syncText =
        when (syncState.status) {
            CloudSyncStatus.IDLE -> stringResource(R.string.settings_sync_idle)
            CloudSyncStatus.SYNCING -> stringResource(R.string.settings_sync_syncing)
            CloudSyncStatus.SYNCED -> {
                val time =
                    syncState.lastSyncedAtMs?.let {
                        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(it))
                    } ?: stringResource(R.string.settings_sync_just_now)
                stringResource(R.string.settings_sync_synced, time, syncState.syncedSpoolsCount)
            }
            CloudSyncStatus.ERROR -> syncState.lastError ?: stringResource(R.string.settings_sync_failed)
        }
    val tint =
        if (syncState.status == CloudSyncStatus.ERROR) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.tertiary
        }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.CloudDone, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(
            text = syncText,
            style = MaterialTheme.typography.bodySmall,
            color =
            if (syncState.status == CloudSyncStatus.ERROR) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PlanOverviewCard(
    isPro: Boolean,
    onOpenSubscription: () -> Unit,
) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_plan_title),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                ProBadge(label = stringResource(if (isPro) R.string.badge_pro else R.string.badge_free))
            }
            Text(
                text =
                stringResource(
                    if (isPro) R.string.settings_plan_pro_body else R.string.settings_plan_free_body,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FilledTonalButton(
                onClick = onOpenSubscription,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.BTN_OPEN_SUBSCRIPTION),
            ) {
                Text(stringResource(R.string.settings_btn_view_plans), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceAndPrefsCard(
    darkTheme: String,
    dynamicColor: Boolean,
    hapticsEnabled: Boolean,
    onSetDarkTheme: (String) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.settings_prefs_title), style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    Triple("SYSTEM", R.string.theme_system, TestTags.CHIP_THEME_SYSTEM),
                    Triple("LIGHT", R.string.theme_light, TestTags.CHIP_THEME_LIGHT),
                    Triple("DARK", R.string.theme_dark, TestTags.CHIP_THEME_DARK),
                ).forEach { (key, labelRes, tag) ->
                    FilterChip(
                        selected = darkTheme == key,
                        onClick = { onSetDarkTheme(key) },
                        label = { Text(stringResource(labelRes)) },
                        modifier = Modifier.testTag(tag),
                    )
                }
            }
            PreferenceSwitchRow(
                title = stringResource(R.string.settings_dynamic_color_title),
                subtitle = stringResource(R.string.settings_dynamic_color_subtitle),
                checked = dynamicColor,
                onCheckedChange = onSetDynamicColor,
                switchTag = TestTags.SWITCH_DYNAMIC_COLOR,
            )
            PreferenceSwitchRow(
                title = stringResource(R.string.settings_haptics_title),
                subtitle = stringResource(R.string.settings_haptics_subtitle),
                checked = hapticsEnabled,
                onCheckedChange = onSetHapticsEnabled,
                switchTag = TestTags.SWITCH_HAPTICS,
            )
        }
    }
}

@Composable
private fun PreferenceSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(switchTag),
        )
    }
}

@Composable
private fun WorkshopDefaultsCard(
    defaultKwh: Double,
    defaultWatts: Double,
    defaultBrand: String,
    onSave: (Double, Double, String) -> Unit,
) {
    var kwh by rememberSaveable(defaultKwh) { mutableStateOf(defaultKwh.toString()) }
    var watts by rememberSaveable(defaultWatts) { mutableStateOf(defaultWatts.toInt().toString()) }
    var brand by rememberSaveable(defaultBrand) { mutableStateOf(defaultBrand) }

    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.settings_workshop_title), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it },
                label = { Text(stringResource(R.string.settings_workshop_studio_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_WORKSHOP_STUDIO),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = kwh,
                    onValueChange = { kwh = it },
                    label = { Text(stringResource(R.string.settings_workshop_rate_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = watts,
                    onValueChange = { watts = it },
                    label = { Text(stringResource(R.string.settings_workshop_watts_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
            }
            FilledTonalButton(
                onClick = {
                    onSave(
                        kwh.toDoubleOrNull() ?: defaultKwh,
                        watts.toDoubleOrNull() ?: defaultWatts,
                        brand,
                    )
                },
                modifier = Modifier.testTag(TestTags.BTN_SAVE_WORKSHOP_DEFAULTS),
            ) {
                Text(stringResource(R.string.settings_workshop_btn_save))
            }
        }
    }
}

@Composable
private fun DataPrivacyCard(
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenImport: () -> Unit,
    onOpenClearCache: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenPrivacyWeb: () -> Unit,
    onOpenTerms: () -> Unit,
) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.settings_data_privacy_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.settings_data_privacy_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onExportJson,
                    modifier = Modifier.weight(1f).testTag(TestTags.BTN_EXPORT_JSON),
                ) {
                    Text(
                        stringResource(R.string.settings_btn_export_json),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier.weight(1f).testTag(TestTags.BTN_EXPORT_CSV),
                ) {
                    Text(
                        stringResource(R.string.settings_btn_export_csv),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = onOpenImport,
                    modifier = Modifier.weight(1f).testTag(TestTags.BTN_IMPORT_JSON),
                ) {
                    Text(
                        stringResource(R.string.settings_btn_import_json),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onOpenClearCache,
                    modifier = Modifier.weight(1f).testTag(TestTags.BTN_CLEAR_CACHE),
                ) {
                    Text(
                        stringResource(R.string.settings_btn_clear_cache),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            HorizontalDivider()
            DataPrivacyLegalRow(
                onOpenPrivacy = onOpenPrivacy,
                onOpenPrivacyWeb = onOpenPrivacyWeb,
                onOpenTerms = onOpenTerms,
            )
        }
    }
}

@Composable
private fun DataPrivacyLegalRow(
    onOpenPrivacy: () -> Unit,
    onOpenPrivacyWeb: () -> Unit,
    onOpenTerms: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(
            onClick = onOpenPrivacy,
            modifier = Modifier.weight(1f).testTag(TestTags.BTN_PRIVACY_POLICY),
        ) {
            Text(
                stringResource(R.string.settings_btn_privacy_policy),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        TextButton(
            onClick = onOpenTerms,
            modifier = Modifier.weight(1f).testTag(TestTags.BTN_TERMS_OF_SERVICE),
        ) {
            Text(
                stringResource(R.string.settings_btn_terms),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    TextButton(
        onClick = onOpenPrivacyWeb,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            stringResource(R.string.settings_btn_privacy_policy_web),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutGrowthCard(
    onRateApp: () -> Unit,
    onShareApp: () -> Unit,
    onSendFeedback: () -> Unit,
    onOpenLicenses: () -> Unit,
) {
    val channelLabel =
        stringResource(if (DistributionInfo.IS_FOSS) R.string.dist_channel_foss else R.string.dist_channel_play)
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.settings_about_title), style = MaterialTheme.typography.titleMedium)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onRateApp,
                    modifier = Modifier.testTag(TestTags.BTN_RATE_APP),
                ) {
                    Icon(Icons.Outlined.StarOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(stringResource(R.string.action_rate), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onShareApp,
                    modifier = Modifier.testTag(TestTags.BTN_SHARE_APP),
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(stringResource(R.string.action_share), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onSendFeedback,
                    modifier = Modifier.testTag(TestTags.BTN_SEND_FEEDBACK),
                ) {
                    Icon(Icons.Outlined.Feedback, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(stringResource(R.string.action_feedback), maxLines = 1)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_version_channel, BuildConfig.VERSION_NAME, channelLabel),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                TextButton(
                    onClick = onOpenLicenses,
                    modifier = Modifier.testTag(TestTags.BTN_LICENSES),
                ) { Text(stringResource(R.string.settings_btn_licenses)) }
            }
        }
    }
}

@Composable
private fun DeveloperPreviewSection(
    tier: AppTier,
    onSetTier: (AppTier) -> Unit,
) {
    if (!BuildConfig.DEBUG && BuildConfig.FLAVOR != "foss") return
    var expanded by rememberSaveable { mutableStateOf(false) }
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { expanded = !expanded }
                    .testTag(TestTags.BTN_TOGGLE_DEV_SECTION),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.settings_dev_title), style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = stringResource(R.string.settings_dev_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription =
                    stringResource(if (expanded) R.string.action_collapse else R.string.action_expand),
                )
            }
            if (expanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = tier == AppTier.FREE,
                        onClick = { onSetTier(AppTier.FREE) },
                        label = {
                            Text(
                                stringResource(R.string.settings_dev_free),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        modifier = Modifier.weight(1f).testTag(TestTags.TOGGLE_TIER_FREE),
                    )
                    FilterChip(
                        selected = tier == AppTier.PRO,
                        onClick = { onSetTier(AppTier.PRO) },
                        label = {
                            Text(
                                stringResource(R.string.settings_dev_pro),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        modifier = Modifier.weight(1f).testTag(TestTags.TOGGLE_TIER_PRO),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ImportBackupDialog(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit,
) {
    var rawJson by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 520.dp).semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_import_title), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = rawJson,
                    onValueChange = { rawJson = it },
                    label = { Text(stringResource(R.string.dialog_import_label)) },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth().testTag(TestTags.INPUT_IMPORT_JSON),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onImport(rawJson) },
                modifier = Modifier.testTag(TestTags.BTN_CONFIRM_IMPORT),
            ) { Text(stringResource(R.string.action_import)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
