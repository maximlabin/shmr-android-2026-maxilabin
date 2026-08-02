package ru.labinmaxim.financeapp.feature.security.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.labinmaxim.financeapp.core.data.preferences.PinStore
import javax.inject.Inject

/**
 * Drives the "set / change PIN" flow: the user types a new 4-digit PIN
 * ([PinStage.CREATE]) then repeats it ([PinStage.CONFIRM]); on a match the PIN is
 * persisted via [PinStore]. Keeps the typed digits private and exposes only
 * progress through [PinUiState].
 */
@HiltViewModel
class PinViewModel @Inject constructor(
    private val store: PinStore,
) : ViewModel() {

    private var firstEntry = ""
    private var current = ""

    private val _uiState = MutableStateFlow(PinUiState(stage = PinStage.CREATE))
    val uiState: StateFlow<PinUiState> = _uiState.asStateFlow()

    fun onDigit(digit: Int) {
        if (current.length >= PIN_LENGTH) return
        current += digit
        if (current.length == PIN_LENGTH) advance() else emitProgress()
    }

    fun onDelete() {
        if (current.isEmpty()) return
        current = current.dropLast(1)
        emitProgress()
    }

    private fun advance() {
        when (_uiState.value.stage) {
            PinStage.CREATE -> {
                firstEntry = current
                current = ""
                _uiState.value = PinUiState(stage = PinStage.CONFIRM)
            }
            PinStage.CONFIRM -> confirm()
        }
    }

    private fun confirm() {
        if (current == firstEntry) {
            store.setPin(current)
            _uiState.value = PinUiState(stage = PinStage.CONFIRM, enteredCount = PIN_LENGTH, isDone = true)
        } else {
            firstEntry = ""
            current = ""
            _uiState.value = PinUiState(stage = PinStage.CREATE, isError = true)
        }
    }

    private fun emitProgress() {
        _uiState.value = _uiState.value.copy(enteredCount = current.length, isError = false)
    }

    private companion object {
        const val PIN_LENGTH = 4
    }
}
