package ru.labinmaxim.financeapp.core.data.preferences

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persists the user's chosen display currency code (e.g. "RUB") in
 * [android.content.SharedPreferences] and mirrors it as a [StateFlow] for the UI.
 * Single writer (this app), so the in-memory flow and the store never diverge.
 */
@Singleton
class CurrencyStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _currency = MutableStateFlow(prefs.getString(KEY_CURRENCY, DEFAULT) ?: DEFAULT)
    val currency: StateFlow<String> = _currency.asStateFlow()

    fun setCurrency(code: String) {
        prefs.edit { putString(KEY_CURRENCY, code) }
        _currency.value = code
    }

    private companion object {
        const val PREFS_NAME = "app_settings"
        const val KEY_CURRENCY = "display_currency"
        const val DEFAULT = "RUB"
    }
}
