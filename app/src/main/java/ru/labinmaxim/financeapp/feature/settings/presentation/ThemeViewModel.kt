package ru.labinmaxim.financeapp.feature.settings.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import ru.labinmaxim.financeapp.core.data.preferences.ThemeModeStore
import ru.labinmaxim.financeapp.ui.theme.ThemeMode
import javax.inject.Inject

/** Exposes the persisted [ThemeMode] to the UI and lets the user change it. */
@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val store: ThemeModeStore,
) : ViewModel() {
    val themeMode: StateFlow<ThemeMode> = store.themeMode

    fun setThemeMode(mode: ThemeMode) = store.setThemeMode(mode)
}
