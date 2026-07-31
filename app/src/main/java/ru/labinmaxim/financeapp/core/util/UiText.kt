package ru.labinmaxim.financeapp.core.util

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/**
 * Text that a ViewModel can produce without a `Context`: either a string
 * resource (localized in the UI layer) or a raw, already-resolved string.
 */
sealed interface UiText {
    data class Res(@StringRes val id: Int) : UiText
    data class Raw(val value: String) : UiText

    @Composable
    fun asString(): String = when (this) {
        is Res -> stringResource(id)
        is Raw -> value
    }
}
