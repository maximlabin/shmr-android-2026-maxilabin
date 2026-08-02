package ru.labinmaxim.financeapp.core.data.preferences

import android.content.Context
import androidx.core.content.edit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persists the app-lock PIN in [EncryptedSharedPreferences] (AES-256, master key
 * held in the Android Keystore). Exposes only whether a PIN is set plus
 * set/verify/clear — the raw PIN never leaves this class.
 */
@Singleton
class PinStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = EncryptedSharedPreferences.create(
        context,
        PREFS_NAME,
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    private val _isPinSet = MutableStateFlow(prefs.contains(KEY_PIN))

    /** True once a PIN has been saved; lets the UI reflect the security state. */
    val isPinSet: StateFlow<Boolean> = _isPinSet.asStateFlow()

    fun setPin(pin: String) {
        prefs.edit { putString(KEY_PIN, pin) }
        _isPinSet.value = true
    }

    fun verify(pin: String): Boolean = prefs.getString(KEY_PIN, null) == pin

    fun clearPin() {
        prefs.edit { remove(KEY_PIN) }
        _isPinSet.value = false
    }

    private companion object {
        const val PREFS_NAME = "secure_prefs"
        const val KEY_PIN = "pin_code"
    }
}
