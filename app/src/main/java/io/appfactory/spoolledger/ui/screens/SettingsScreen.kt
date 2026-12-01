package io.appfactory.spoolledger.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.spoolledger.platform.AccountState
import io.appfactory.spoolledger.platform.AppTier
import io.appfactory.spoolledger.platform.DistributionInfo
import io.appfactory.spoolledger.ui.SpoolLedgerUiState
import io.appfactory.spoolledger.ui.components.IndustrialCard
import io.appfactory.spoolledger.ui.components.ProBadge
import io.appfactory.spoolledger.ui.components.TestTags

@Composable
fun SettingsScreen(
    state: SpoolLedgerUiState,
    onSetTier: (AppTier) -> Unit,
    onSetDarkTheme: (String) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSaveWorkshopDefaults: (kwhRate: Double, watts: Double, studioName: String) -> Unit,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onImportJson: (String) -> Unit,
    onToggleAccount: (Activity?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activity = LocalContext.current as? Activity
    var showImportDialog by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "tier_switcher") {
            TierPreviewCard(state = state, onSetTier = onSetTier)
        }
        item(key = "appearance") {
            AppearanceCard(
                darkTheme = state.preferences.darkThemeOverride,
                dynamicColor = state.preferences.dynamicColor,
                onSetDarkTheme = onSetDarkTheme,
                onSetDynamicColor = onSetDynamicColor,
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
        item(key = "backup_card") {
            BackupExportCard(
                onExportJson = onExportJson,
                onExportCsv = onExportCsv,
                onOpenImport = { showImportDialog = true },
            )
        }
        item(key = "account_card") {
            AccountDistributionCard(
                accountState = state.accountState,
                onToggleSignIn = { onToggleAccount(activity) },
            )
        }
    }

    if (showImportDialog) {
        ImportBackupDialog(
            onDismiss = { showImportDialog = false },
            onImport = { raw ->
                onImportJson(raw)
                showImportDialog = false
            },
        )
    }
}

@Composable
private fun TierPreviewCard(
    state: SpoolLedgerUiState,
    onSetTier: (AppTier) -> Unit,
) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Plan & Pro Preview", style = MaterialTheme.typography.titleMedium)
                ProBadge(label = if (state.isPro) "PRO PREVIEW" else "FREE TIER")
            }
            Text(
                text =
                "Billing is disabled in this build (zero paywalls). Switch freely between " +
                    "Free and Pro Preview to test Commercial Quotes, Humidity Logs, and the AI Advisor.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.tier == AppTier.FREE,
                    onClick = { onSetTier(AppTier.FREE) },
                    label = { Text("Free Tier", maxLines = 1) },
                    modifier = Modifier.weight(1f).testTag(TestTags.TOGGLE_TIER_FREE),
                )
                FilterChip(
                    selected = state.tier == AppTier.PRO,
                    onClick = { onSetTier(AppTier.PRO) },
                    label = { Text("Pro Preview", maxLines = 1) },
                    modifier = Modifier.weight(1f).testTag(TestTags.TOGGLE_TIER_PRO),
                )
            }
            Text(
                text = "Source: ${state.entitlementSource.name} · Billing live: ${state.isBillingLive}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceCard(
    darkTheme: String,
    dynamicColor: Boolean,
    onSetDarkTheme: (String) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Appearance", style = MaterialTheme.typography.titleMedium)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Material You Dynamic Color", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "Off by default to keep Extruder Industrial colors",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = dynamicColor, onCheckedChange = onSetDynamicColor)
            }
        }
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
private fun BackupExportCard(
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenImport: () -> Unit,
) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Offline Spool Inventory Backup", style = MaterialTheme.typography.titleMedium)
            Text(
                text =
                "Your data stays 100% on-device. Export or restore your spool vault " +
                    "as open JSON or CSV anytime.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = onExportJson, modifier = Modifier.weight(1f)) {
                    Text("Export JSON", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(onClick = onExportCsv, modifier = Modifier.weight(1f)) {
                    Text("Export CSV", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            FilledTonalButton(onClick = onOpenImport, modifier = Modifier.fillMaxWidth()) {
                Text("Import JSON Backup")
            }
        }
    }
}

@Composable
private fun AccountDistributionCard(
    accountState: AccountState,
    onToggleSignIn: () -> Unit,
) {
    IndustrialCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Distribution & Optional Profile", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Channel: ${DistributionInfo.CHANNEL}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val statusLine =
                when (accountState) {
                    is AccountState.SignedOut -> "Working 100% offline (no account required)"
                    is AccountState.SignedIn -> "${accountState.displayName} · ${accountState.provider}"
                }
            Text(text = statusLine, style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = onToggleSignIn) {
                Text(if (accountState is AccountState.SignedIn) "Sign Out" else "Optional Profile Sign-In")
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
                    label = { Text("SpoolVaultBackup JSON") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(onClick = { onImport(rawJson) }, enabled = rawJson.isNotBlank()) {
                Text("Import")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
