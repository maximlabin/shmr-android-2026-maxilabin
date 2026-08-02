package ru.labinmaxim.financeapp.core.data.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.labinmaxim.financeapp.core.locale.AppLanguage
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persists the chosen [AppLanguage] in [SharedPreferences] and mirrors it as a
 * [StateFlow]. The [Companion.read] helper lets `attachBaseContext` resolve the
 * language before Hilt is available.
 */
@Singleton
class LanguageStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _language = MutableStateFlow(read(prefs))
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    fun setLanguage(language: AppLanguage) {
        prefs.edit { putString(KEY_LANGUAGE, language.tag) }
        _language.value = language
    }

    companion object {
        private const val PREFS_NAME = "app_settings"
        private const val KEY_LANGUAGE = "language"

        /** Reads the persisted language directly, for use before DI is ready. */
        fun read(context: Context): AppLanguage =
            read(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE))

        private fun read(prefs: SharedPreferences): AppLanguage =
            AppLanguage.fromTag(prefs.getString(KEY_LANGUAGE, null))
    }
}
