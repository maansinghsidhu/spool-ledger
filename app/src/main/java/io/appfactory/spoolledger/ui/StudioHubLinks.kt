package io.appfactory.spoolledger.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import io.appfactory.spoolledger.R

internal object StudioHubLinks {
    const val PRIVACY_POLICY_URL =
        "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#spool-ledger"
    const val DELETE_ACCOUNT_URL =
        "https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#spool-ledger"
}

internal tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

internal fun openExternalUrl(
    context: Context,
    url: String,
    fallbackMessage: UiText = UiText.Resource(R.string.err_no_browser_app),
    onFallback: (UiText) -> Unit,
) {
    runCatching {
        val intent =
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                if (context.findActivity() == null) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
        context.startActivity(intent)
    }.onFailure {
        onFallback(fallbackMessage)
    }
}
