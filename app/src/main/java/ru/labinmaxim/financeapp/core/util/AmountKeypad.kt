package ru.labinmaxim.financeapp.core.util

/** Max fractional digits accepted for a money amount entered on the keypad. */
private const val MAX_DECIMALS = 2

/**
 * Appends a digit typed on the numeric keypad, keeping the value money-shaped:
 * a lone leading "0" is replaced by the digit, and no more than [MAX_DECIMALS]
 * fractional digits are accepted.
 */
fun appendAmountDigit(current: String, digit: Int): String {
    val fraction = current.substringAfter('.', "")
    if ('.' in current && fraction.length >= MAX_DECIMALS) return current
    if (current == "0") return digit.toString()
    return current + digit
}

/**
 * Appends a single decimal separator so fractional amounts can be entered; a
 * no-op once the value already has one. An empty value becomes "0." so the dot
 * always follows a digit.
 */
fun appendAmountSeparator(current: String): String = when {
    '.' in current -> current
    current.isEmpty() -> "0."
    else -> "$current."
}
