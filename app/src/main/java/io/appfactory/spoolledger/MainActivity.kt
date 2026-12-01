package io.appfactory.spoolledger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.appfactory.spoolledger.ui.AppRoot
import io.appfactory.spoolledger.ui.SpoolLedgerViewModel
import io.appfactory.spoolledger.ui.theme.SpoolLedgerTheme

class MainActivity : ComponentActivity() {
    private val container by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val shortcutAction = intent?.getStringExtra("shortcut_action")
        setContent {
            val vm: SpoolLedgerViewModel = viewModel(factory = SpoolLedgerViewModel.factory(container))
            val state by vm.uiState.collectAsStateWithLifecycle()
            val darkTheme =
                when (state.preferences.darkThemeOverride) {
                    "DARK" -> true
                    "LIGHT" -> false
                    else -> isSystemInDarkTheme()
                }
            SpoolLedgerTheme(
                darkTheme = darkTheme,
                dynamicColor = state.preferences.dynamicColor,
            ) {
                AppRoot(
                    viewModel = vm,
                    initialShortcutAction = shortcutAction,
                )
            }
        }
    }
}
