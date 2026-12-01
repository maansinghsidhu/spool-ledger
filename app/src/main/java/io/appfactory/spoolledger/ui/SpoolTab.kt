package io.appfactory.spoolledger.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import io.appfactory.spoolledger.ui.components.TestTags

enum class SpoolTab(
    val label: String,
    val icon: ImageVector,
    val testTag: String,
) {
    VAULT("Vault", Icons.Outlined.Inventory2, TestTags.NAV_VAULT),
    QUOTE("Quote", Icons.Outlined.Calculate, TestTags.NAV_QUOTE),
    DRY_AI("Dry & AI", Icons.Outlined.AutoAwesome, TestTags.NAV_DRY_AI),
    SETTINGS("Settings", Icons.Outlined.Settings, TestTags.NAV_SETTINGS),
}
