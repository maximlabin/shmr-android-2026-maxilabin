package ru.labinmaxim.financeapp.feature.security.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.labinmaxim.financeapp.core.data.preferences.PinStore
import javax.inject.Inject

/**
 * Guards app entry with the saved PIN. The app starts locked whenever a PIN
 * exists; the user types digits until 4 are entered, then the guess is checked
 * against [PinStore]. A correct PIN unlocks; a wrong one clears the input and
 * flags an error. Survives configuration changes, so rotation does not re-lock.
 */
@HiltViewModel
class LockViewModel @Inject constructor(
    private val store: PinStore,
) : ViewModel() {

    private var current = ""

    private val _uiState = MutableStateFlow(LockUiState(isLocked = store.isPinSet.value))
    val uiState: StateFlow<LockUiState> = _uiState.asStateFlow()

    fun onDigit(digit: Int) {
        if (current.length >= PIN_LENGTH) return
        current += digit
        if (current.length == PIN_LENGTH) verify() else emitProgress()
    }

    fun onDelete() {
        if (current.isEmpty()) return
        current = current.dropLast(1)
        emitProgress()
    }

    private fun verify() {
        if (store.verify(current)) {
            _uiState.value = LockUiState(isLocked = false)
        } else {
            current = ""
            _uiState.value = _uiState.value.copy(enteredCount = 0, isError = true)
        }
    }

    private fun emitProgress() {
        _uiState.value = _uiState.value.copy(enteredCount = current.length, isError = false)
    }

    private companion object {
        const val PIN_LENGTH = 4
    }
}
