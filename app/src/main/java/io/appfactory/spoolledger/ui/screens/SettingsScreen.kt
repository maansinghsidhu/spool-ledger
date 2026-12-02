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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.spoolledger.BuildConfig
import io.appfactory.spoolledger.platform.AccountState
import io.appfactory.spoolledger.platform.AppTier
import io.appfactory.spoolledger.platform.CloudSyncState
import io.appfactory.spoolledger.platform.CloudSyncStatus
import io.appfactory.spoolledger.platform.DistributionInfo
import io.appfactory.spoolledger.ui.SpoolLedgerUiState
import io.appfactory.spoolledger.ui.components.IndustrialCard
import io.appfactory.spoolledger.ui.components.ProBadge
import io.appfactory.spoolledger.ui.components.TestTags
import java.text.DateFormat
import java.util.Date

private enum class SettingsDialogKind {
    NONE,
    IMPORT,
    LOGOUT,
    DELETE_STEP_1,
    DELETE_STEP_2,
    CLEAR_CACHE,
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
    modifier: Modifier = Modifier,
) {
    var activeDialog by rememberSaveable { mutableStateOf(SettingsDialogKind.NONE) }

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
                onLogoutClick = { activeDialog = SettingsDialogKind.LOGOUT },
                onDeleteClick = { activeDialog = SettingsDialogKind.DELETE_STEP_1 },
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
                onOpenImport = { activeDialog = SettingsDialogKind.IMPORT },
                onOpenClearCache = { activeDialog = SettingsDialogKind.CLEAR_CACHE },
                onOpenPrivacy = { activeDialog = SettingsDialogKind.PRIVACY },
                onOpenTerms = { activeDialog = SettingsDialogKind.TERMS },
            )
        }
        item(key = "about_growth") {
            AboutGrowthCard(
                onRateApp = onRateApp,
                onShareApp = onShareApp,
                onSendFeedback = onSendFeedback,
                onOpenLicenses = { activeDialog = SettingsDialogKind.LICENSES },
            )
        }
        item(key = "developer_preview") {
            DeveloperPreviewSection(tier = state.tier, onSetTier = onSetTier)
        }
    }

    SettingsDialogsHost(
        activeDialog = activeDialog,
        accountState = state.accountState,
        onChangeDialog = { activeDialog = it },
        onImportJson = onImportJson,
        onSignOut = onSignOut,
        onRequestDeleteAccount = onRequestDeleteAccount,
        onClearCache = onClearCache,
    )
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
        SettingsDialogKind.PRIVACY -> PrivacyPolicyDialog { onChangeDialog(SettingsDialogKind.NONE) }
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
            Text("100% Offline Vault", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "FOSS Edition · Zero network permissions, zero trackers.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Text(
        text =
        "All spools, print deductions, and quotes stay strictly on your device. " +
            "Use JSON/CSV backup below anytime.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun SignedOutAccountContent(onOpenAuth: () -> Unit) {
    Text("Account & Cloud Sync", style = MaterialTheme.typography.titleMedium)
    Text(
        text =
        "Optional cloud backup keeps your filament spools, saved quotes, and studio defaults synced across devices.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Button(
        onClick = onOpenAuth,
        modifier = Modifier.fillMaxWidth().testTag(TestTags.BTN_OPEN_AUTH),
    ) {
        Icon(Icons.Outlined.CloudSync, contentDescription = null)
        Spacer(Modifier.size(8.dp))
        Text("Sign In / Create Account", maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SignedInAccountContent(
    account: AccountState.SignedIn,
    syncState: CloudSyncState,
    onSyncNow: () -> Unit,
    onLogoutClick: () -> Unit,
    onDeleteClick: () -> Unit,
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
                Text("Sync Now", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        OutlinedButton(
            onClick = onLogoutClick,
            modifier = Modifier.weight(1f).testTag(TestTags.BTN_LOGOUT),
        ) {
            Text("Log Out", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    TextButton(
        onClick = onDeleteClick,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth().testTag(TestTags.BTN_DELETE_ACCOUNT),
    ) {
        Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(6.dp))
        Text("Delete Account", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
            CloudSyncStatus.IDLE -> "Ready to sync"
            CloudSyncStatus.SYNCING -> "Syncing your vault..."
            CloudSyncStatus.SYNCED -> {
                val time =
                    syncState.lastSyncedAtMs?.let {
                        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(it))
                    } ?: "just now"
                "Synced at $time · ${syncState.syncedSpoolsCount} spools"
            }
            CloudSyncStatus.ERROR -> syncState.lastError ?: "Sync failed"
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
                    text = "Subscription & Plan",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                ProBadge(label = if (isPro) "PRO" else "FREE")
            }
            Text(
                text =
                if (isPro) {
                    "Pro Workshop active — Commercial Quotes, Multi-Spool allocations, " +
                        "Drying Logs, PDF Invoices, and AI Advisor enabled."
                } else {
                    "Free Bench active — upgrade anytime for Commercial Quotes, " +
                        "Drying Logs, PDF Invoices, and AI Advisor."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FilledTonalButton(
                onClick = onOpenSubscription,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.BTN_OPEN_SUBSCRIPTION),
            ) {
                Text("View Plans & Compare Features", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
            Text("App Preferences", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf("SYSTEM" to "System", "LIGHT" to "Light", "DARK" to "Dark").forEach { (key, label) ->
                    FilterChip(
                        selected = darkTheme == key,
                        onClick = { onSetDarkTheme(key) },
                        label = { Text(label) },
                    )
                }
            }
            PreferenceSwitchRow(
                title = "Material You Dynamic Color",
                subtitle = "Off by default to keep Extruder Industrial colors",
                checked = dynamicColor,
                onCheckedChange = onSetDynamicColor,
            )
            PreferenceSwitchRow(
                title = "Tactile Haptics",
                subtitle = "Subtle vibration on spool deduction & gauge taps",
                checked = hapticsEnabled,
                onCheckedChange = onSetHapticsEnabled,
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
        Switch(checked = checked, onCheckedChange = onCheckedChange)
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
            Text("Workshop & Quote Branding", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it },
                label = { Text("Studio Name (for PDF Quotes)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = kwh,
                    onValueChange = { kwh = it },
                    label = { Text("Rate ($/kWh)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = watts,
                    onValueChange = { watts = it },
                    label = { Text("Printer (W)") },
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
            ) {
                Text("Save Defaults")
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
    onOpenTerms: () -> Unit,
) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Data & Privacy", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Your inventory belongs to you. Export or restore your spool vault as open JSON or CSV anytime.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onExportJson, modifier = Modifier.weight(1f)) {
                    Text("Export JSON", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(onClick = onExportCsv, modifier = Modifier.weight(1f)) {
                    Text("Export CSV", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = onOpenImport, modifier = Modifier.weight(1f)) {
                    Text("Import JSON", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onOpenClearCache,
                    modifier = Modifier.weight(1f).testTag(TestTags.BTN_CLEAR_CACHE),
                ) {
                    Text("Clear Cache", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            HorizontalDivider()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = onOpenPrivacy,
                    modifier = Modifier.weight(1f).testTag(TestTags.BTN_PRIVACY_POLICY),
                ) {
                    Text("Privacy Policy", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                TextButton(
                    onClick = onOpenTerms,
                    modifier = Modifier.weight(1f).testTag(TestTags.BTN_TERMS_OF_SERVICE),
                ) {
                    Text("Terms of Service", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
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
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("About & Community", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = onRateApp) {
                    Icon(Icons.Outlined.StarOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Rate", maxLines = 1)
                }
                OutlinedButton(onClick = onShareApp) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Share", maxLines = 1)
                }
                OutlinedButton(onClick = onSendFeedback) {
                    Icon(Icons.Outlined.Feedback, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text("Feedback", maxLines = 1)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "v${BuildConfig.VERSION_NAME} · ${DistributionInfo.CHANNEL}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                TextButton(onClick = onOpenLicenses) { Text("Open-Source Licenses") }
            }
        }
    }
}

@Composable
private fun DeveloperPreviewSection(
    tier: AppTier,
    onSetTier: (AppTier) -> Unit,
) {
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
                    Text("Developer & Preview Options", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Test Free & Pro Workshop modes locally",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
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
                        label = { Text("Free Bench", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.weight(1f).testTag(TestTags.TOGGLE_TIER_FREE),
                    )
                    FilterChip(
                        selected = tier == AppTier.PRO,
                        onClick = { onSetTier(AppTier.PRO) },
                        label = { Text("Pro Preview", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.weight(1f).testTag(TestTags.TOGGLE_TIER_PRO),
                    )
                }
            }
        }
    }
}

@Composable
private fun ImportBackupDialog(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit,
) {
    var rawJson by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Paste JSON Backup", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = rawJson,
                    onValueChange = { rawJson = it },
                    label = { Text("SpoolLedger Backup JSON") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = { Button(onClick = { onImport(rawJson) }) { Text("Import") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
