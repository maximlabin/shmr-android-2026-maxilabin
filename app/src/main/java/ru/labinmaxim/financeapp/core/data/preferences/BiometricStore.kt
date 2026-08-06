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
 * Persists whether biometric (Face ID / Touch ID) unlock is enabled, in
 * [android.content.SharedPreferences], and mirrors it as a [StateFlow] for the UI.
 * Only the on/off preference lives here — no biometric data ever touches the app,
 * the OS keeps it on-device.
 */
@Singleton
class BiometricStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _enabled = MutableStateFlow(prefs.getBoolean(KEY_ENABLED, false))
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    fun setEnabled(value: Boolean) {
        prefs.edit { putBoolean(KEY_ENABLED, value) }
        _enabled.value = value
    }

    private companion object {
        const val PREFS_NAME = "app_settings"
        const val KEY_ENABLED = "biometric_enabled"
    }
}
