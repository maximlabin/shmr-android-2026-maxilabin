package ru.labinmaxim.financeapp.feature.security.presentation

/** Steps of the set-PIN flow: type a new PIN, then repeat it to confirm. */
enum class PinStage { CREATE, CONFIRM }

/**
 * Immutable view of the PIN entry screen: the current [stage], how many digits
 * are typed so far ([enteredCount]) to drive the dots, whether the last confirm
 * mismatched ([isError]), and whether the PIN was saved ([isDone]).
 */
data class PinUiState(
    val stage: PinStage,
    val enteredCount: Int = 0,
    val isError: Boolean = false,
    val isDone: Boolean = false,
)
