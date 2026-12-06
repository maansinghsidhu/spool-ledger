package io.appfactory.spoolledger.ui

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

sealed interface UiText {
    data class Dynamic(
        val value: String,
    ) : UiText

    data class Resource(
        @StringRes val resId: Int,
        val formatArgs: List<Any> = emptyList(),
    ) : UiText

    @Suppress("SpreadOperator")
    fun asString(context: Context): String =
        when (this) {
            is Dynamic -> value
            is Resource ->
                if (formatArgs.isEmpty()) {
                    context.getString(resId)
                } else {
                    val resolved = formatArgs.map { if (it is UiText) it.asString(context) else it }.toTypedArray()
                    context.getString(resId, *resolved)
                }
        }

    @Suppress("SpreadOperator")
    @Composable
    fun asString(): String =
        when (this) {
            is Dynamic -> value
            is Resource ->
                if (formatArgs.isEmpty()) {
                    stringResource(resId)
                } else {
                    val resolved = formatArgs.map { if (it is UiText) it.asString() else it }.toTypedArray()
                    stringResource(resId, *resolved)
                }
        }
}
