package ru.labinmaxim.financeapp.feature.security.presentation

/**
 * State of the app-lock gate: whether the app is still [isLocked], how many
 * digits are typed ([enteredCount]) to drive the dots, and whether the last full
 * entry was the wrong PIN ([isError]).
 */
data class LockUiState(
    val isLocked: Boolean,
    val enteredCount: Int = 0,
    val isError: Boolean = false,
)
