package ru.labinmaxim.financeapp.feature.settings.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import ru.labinmaxim.financeapp.core.data.preferences.CurrencyStore
import javax.inject.Inject

/** Exposes the persisted display-currency code to the UI and lets the user change it. */
@HiltViewModel
class CurrencyViewModel @Inject constructor(
    private val store: CurrencyStore,
) : ViewModel() {
    val currency: StateFlow<String> = store.currency

    fun setCurrency(code: String) = store.setCurrency(code)
}
