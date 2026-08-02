package ru.labinmaxim.financeapp.feature.settings.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import ru.labinmaxim.financeapp.core.data.preferences.LanguageStore
import ru.labinmaxim.financeapp.core.locale.AppLanguage
import javax.inject.Inject

/** Exposes the persisted [AppLanguage] to the UI and lets the user change it. */
@HiltViewModel
class LanguageViewModel @Inject constructor(
    private val store: LanguageStore,
) : ViewModel() {
    val language: StateFlow<AppLanguage> = store.language

    fun setLanguage(language: AppLanguage) = store.setLanguage(language)
}
