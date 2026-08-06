package ru.labinmaxim.financeapp.feature.security.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import ru.labinmaxim.financeapp.core.data.preferences.BiometricStore
import javax.inject.Inject

/** Exposes the persisted biometric-unlock toggle to the UI and lets the user flip it. */
@HiltViewModel
class BiometricViewModel @Inject constructor(
    private val store: BiometricStore,
) : ViewModel() {
    val enabled: StateFlow<Boolean> = store.enabled

    fun setEnabled(value: Boolean) = store.setEnabled(value)
}
