package io.appfactory.spoolledger

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.appfactory.spoolledger.platform.AppLocaleManager
import io.appfactory.spoolledger.ui.AppRoot
import io.appfactory.spoolledger.ui.SpoolLedgerViewModel
import io.appfactory.spoolledger.ui.theme.SpoolLedgerTheme

class MainActivity : ComponentActivity() {
    private val container: AppContainer
        get() = (application as SpoolLedgerApplication).container
    private var shortcutActionState by mutableStateOf<String?>(null)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocaleManager.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        shortcutActionState = intent?.getStringExtra("shortcut_action")
        setContent {
            val vm: SpoolLedgerViewModel = viewModel(factory = SpoolLedgerViewModel.factory(container))
            val state by vm.uiState.collectAsStateWithLifecycle()
            val darkTheme =
                when (state.preferences.darkThemeOverride) {
                    "DARK" -> true
                    "LIGHT" -> false
                    else -> isSystemInDarkTheme()
                }
            LaunchedEffect(darkTheme) {
                val style =
                    if (darkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.argb(0x80, 0x1B, 0x1B, 0x1B),
                        )
                    }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            SpoolLedgerTheme(
                darkTheme = darkTheme,
                dynamicColor = state.preferences.dynamicColor,
            ) {
                AppRoot(
                    viewModel = vm,
                    initialShortcutAction = shortcutActionState,
                    onConsumeShortcutAction = {
                        shortcutActionState = null
                        intent?.removeExtra("shortcut_action")
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        shortcutActionState = intent.getStringExtra("shortcut_action")
    }
}
