package ru.labinmaxim.financeapp.feature.accounts.presentation.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import ru.labinmaxim.financeapp.core.util.toErrorText
import ru.labinmaxim.financeapp.feature.accounts.data.repository.AccountsRepository

/**
 * Drives the shared add/edit account screen. The optional [accountLocalId] nav
 * argument (edit mode) arrives through the assisted [Factory] wired via
 * `hiltViewModel(creationCallback = …)`.
 */
@HiltViewModel(assistedFactory = AccountEditViewModel.Factory::class)
class AccountEditViewModel @AssistedInject constructor(
    @Assisted private val accountLocalId: Long?,
    private val accountsRepository: AccountsRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(accountLocalId: Long?): AccountEditViewModel
    }

    private val _uiState = MutableStateFlow<AccountEditUiState>(AccountEditUiState.Loading)
    val uiState: StateFlow<AccountEditUiState> = _uiState.asStateFlow()

    private val doneChannel = Channel<Unit>(Channel.BUFFERED)
    val done = doneChannel.receiveAsFlow()

    init {
        load()
    }

    fun retry() = load()

    private fun load() {
        viewModelScope.launch {
            _uiState.value = AccountEditUiState.Loading
            try {
                _uiState.value = if (accountLocalId != null) {
                    val account = accountsRepository.getAccountDetails(accountLocalId)
                        ?: return@launch run { _uiState.value = AccountEditUiState.Error() }
                    AccountEditUiState.Content(
                        isEdit = true,
                        name = account.name,
                        emoji = account.emoji,
                        balance = account.balance,
                        currency = account.currency,
                    )
                } else {
                    AccountEditUiState.Content(
                        isEdit = false,
                        name = "",
                        emoji = DEFAULT_EMOJI,
                        balance = "0",
                        currency = DEFAULT_CURRENCY,
                    )
                }
            } catch (e: Exception) {
                _uiState.value = AccountEditUiState.Error(e.toErrorText())
            }
        }
    }

    fun onNameChange(value: String) = updateContent { it.copy(name = value) }
    fun onEmojiChange(value: String) = updateContent { it.copy(emoji = value) }
    fun onBalanceChange(value: String) = updateContent { it.copy(balance = value) }
    fun onCurrencySelected(value: String) = updateContent { it.copy(currency = value) }

    fun onSave() {
        val content = _uiState.value as? AccountEditUiState.Content ?: return
        if (!content.canSave) return
        viewModelScope.launch {
            _uiState.value = AccountEditUiState.Saving
            try {
                val emoji = content.emoji.ifBlank { DEFAULT_EMOJI }
                if (accountLocalId == null) {
                    accountsRepository.createAccount(
                        name = content.name,
                        emoji = emoji,
                        balance = content.balance,
                        currency = content.currency,
                    )
                } else {
                    accountsRepository.updateAccount(
                        localId = accountLocalId,
                        name = content.name,
                        emoji = emoji,
                        balance = content.balance,
                        currency = content.currency,
                    )
                }
                doneChannel.send(Unit)
            } catch (e: Exception) {
                _uiState.value = AccountEditUiState.Error(e.toErrorText())
            }
        }
    }

    fun onDelete() {
        val localId = accountLocalId ?: return
        viewModelScope.launch {
            _uiState.value = AccountEditUiState.Saving
            try {
                accountsRepository.deleteAccount(localId)
                doneChannel.send(Unit)
            } catch (e: Exception) {
                _uiState.value = AccountEditUiState.Error(e.toErrorText())
            }
        }
    }

    private inline fun updateContent(
        transform: (AccountEditUiState.Content) -> AccountEditUiState.Content,
    ) {
        val content = _uiState.value as? AccountEditUiState.Content ?: return
        _uiState.value = transform(content)
    }

    private companion object {
        const val DEFAULT_CURRENCY = "RUB"
        const val DEFAULT_EMOJI = "💰"
    }
}
