package ru.labinmaxim.financeapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** Background tray and key fill for the custom numeric keypads, resolved for the active theme. */
data class KeyboardColors(val background: Color, val key: Color)

/**
 * The keypad palette is a bespoke surface (not a Material role), so it can't be read off
 * [MaterialTheme.colorScheme] directly. We pick the light or dark variant from the luminance
 * of the current surface — that follows the app's actual theme, including a manually forced
 * dark mode, which `isSystemInDarkTheme()` would miss.
 */
val keyboardColors: KeyboardColors
    @Composable
    @ReadOnlyComposable
    get() = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
        KeyboardColors(background = KeyboardBackgroundDark, key = KeyboardKeyDark)
    } else {
        KeyboardColors(background = KeyboardBackground, key = KeyboardKey)
    }
