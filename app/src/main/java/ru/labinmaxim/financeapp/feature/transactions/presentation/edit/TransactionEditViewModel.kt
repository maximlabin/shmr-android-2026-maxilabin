package ru.labinmaxim.financeapp.feature.transactions.presentation.edit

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
import ru.labinmaxim.financeapp.core.data.repository.CategoriesRepository
import ru.labinmaxim.financeapp.core.data.repository.TransactionsRepository
import ru.labinmaxim.financeapp.core.domain.model.AccountDetails
import ru.labinmaxim.financeapp.core.domain.model.Category
import ru.labinmaxim.financeapp.core.util.toErrorText
import ru.labinmaxim.financeapp.feature.accounts.data.repository.AccountsRepository
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * Drives the shared add/edit transaction screen. Nav arguments ([isIncome] and an
 * optional [transactionLocalId] for edit mode) arrive through the assisted
 * [Factory] wired via `hiltViewModel(creationCallback = …)`.
 */
@HiltViewModel(assistedFactory = TransactionEditViewModel.Factory::class)
class TransactionEditViewModel @AssistedInject constructor(
    @Assisted private val isIncome: Boolean,
    @Assisted private val transactionLocalId: Long?,
    private val transactionsRepository: TransactionsRepository,
    private val categoriesRepository: CategoriesRepository,
    private val accountsRepository: AccountsRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(isIncome: Boolean, transactionLocalId: Long?): TransactionEditViewModel
    }

    private val _uiState = MutableStateFlow<TransactionEditUiState>(TransactionEditUiState.Loading)
    val uiState: StateFlow<TransactionEditUiState> = _uiState.asStateFlow()

    // Fires once the optimistic write completes so the screen can navigate back.
    private val doneChannel = Channel<Unit>(Channel.BUFFERED)
    val done = doneChannel.receiveAsFlow()

    init {
        load()
    }

    fun retry() = load()

    private fun load() {
        viewModelScope.launch {
            _uiState.value = TransactionEditUiState.Loading
            try {
                val categories = categoriesRepository.getCategories(isIncome)
                val accounts = accountsRepository.getAllAccounts()
                _uiState.value = if (transactionLocalId != null) {
                    val tx = transactionsRepository.getTransaction(transactionLocalId)
                        ?: return@launch run { _uiState.value = TransactionEditUiState.Error() }
                    val dateTime = parseDateTime(tx.transactionDate)
                    TransactionEditUiState.Content(
                        isEdit = true,
                        amount = tx.amount,
                        comment = tx.comment.orEmpty(),
                        date = dateTime.toLocalDate(),
                        time = dateTime.toLocalTime(),
                        selectedCategory = categories.firstOrNull { it.id == tx.categoryId },
                        selectedAccount = accounts.firstOrNull { it.localId == tx.accountLocalId }
                            ?: accounts.firstOrNull { it.serverId == tx.accountId }
                            ?: accounts.firstOrNull(),
                        categories = categories,
                        accounts = accounts,
                    )
                } else {
                    TransactionEditUiState.Content(
                        isEdit = false,
                        amount = "",
                        comment = "",
                        date = LocalDate.now(),
                        time = LocalTime.now(),
                        selectedCategory = categories.firstOrNull(),
                        selectedAccount = accounts.firstOrNull(),
                        categories = categories,
                        accounts = accounts,
                    )
                }
            } catch (e: Exception) {
                _uiState.value = TransactionEditUiState.Error(e.toErrorText())
            }
        }
    }

    fun onAmountChange(value: String) = updateContent { it.copy(amount = value) }
    fun onCommentChange(value: String) = updateContent { it.copy(comment = value) }
    fun onDateChange(value: LocalDate) = updateContent { it.copy(date = value) }
    fun onTimeChange(value: LocalTime) = updateContent { it.copy(time = value) }
    fun onCategorySelected(category: Category) = updateContent { it.copy(selectedCategory = category) }
    fun onAccountSelected(account: AccountDetails) = updateContent { it.copy(selectedAccount = account) }

    fun onSave() {
        val content = _uiState.value as? TransactionEditUiState.Content ?: return
        val category = content.selectedCategory ?: return
        val account = content.selectedAccount ?: return
        if (!content.canSave) return
        viewModelScope.launch {
            _uiState.value = TransactionEditUiState.Saving
            try {
                val transactionDate = LocalDateTime.of(content.date, content.time)
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toString()
                val comment = content.comment.ifBlank { null }
                // accountLocalId is the stable link to the account row; sync resolves
                // the real server id from it (0 is only a placeholder for offline-only
                // accounts whose serverId is assigned when their CREATE op is pushed).
                val accountId = account.serverId ?: 0
                if (transactionLocalId == null) {
                    transactionsRepository.createTransaction(
                        accountId = accountId,
                        accountLocalId = account.localId,
                        categoryId = category.id,
                        amount = content.amount,
                        transactionDate = transactionDate,
                        comment = comment,
                    )
                } else {
                    transactionsRepository.updateTransaction(
                        localId = transactionLocalId,
                        accountId = accountId,
                        accountLocalId = account.localId,
                        categoryId = category.id,
                        amount = content.amount,
                        transactionDate = transactionDate,
                        comment = comment,
                    )
                }
                doneChannel.send(Unit)
            } catch (e: Exception) {
                _uiState.value = TransactionEditUiState.Error(e.toErrorText())
            }
        }
    }

    fun onDelete() {
        val localId = transactionLocalId ?: return
        viewModelScope.launch {
            _uiState.value = TransactionEditUiState.Saving
            try {
                transactionsRepository.deleteTransaction(localId)
                doneChannel.send(Unit)
            } catch (e: Exception) {
                _uiState.value = TransactionEditUiState.Error(e.toErrorText())
            }
        }
    }

    private inline fun updateContent(
        transform: (TransactionEditUiState.Content) -> TransactionEditUiState.Content,
    ) {
        val content = _uiState.value as? TransactionEditUiState.Content ?: return
        _uiState.value = transform(content)
    }

    private fun parseDateTime(iso: String): LocalDateTime = try {
        Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDateTime()
    } catch (e: Exception) {
        try {
            LocalDateTime.parse(iso)
        } catch (e2: Exception) {
            LocalDateTime.now()
        }
    }
}
