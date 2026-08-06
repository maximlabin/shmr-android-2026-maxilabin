package ru.labinmaxim.financeapp.core.util

/** Max fractional digits accepted for a money amount entered on the keypad. */
private const val MAX_DECIMALS = 2

/**
 * Result of a cursor-aware keypad edit: the new amount [text] and where the caret
 * should sit afterwards ([cursor], a UTF-16 offset into [text]).
 */
data class AmountEdit(val text: String, val cursor: Int)

/**
 * Inserts [digit] at the caret (replacing any selection `selStart..selEnd`), keeping the
 * value money-shaped: at most one dot, at most [MAX_DECIMALS] fractional digits, and no
 * redundant leading zeros. A no-op (caret collapsed to the selection end) when the edit
 * would break that shape.
 */
fun amountInsertDigit(text: String, selStart: Int, selEnd: Int, digit: Int): AmountEdit {
    val (lo, hi) = orderedSelection(text, selStart, selEnd)
    val candidate = text.substring(0, lo) + digit + text.substring(hi)
    return if (isMoneyShaped(candidate)) normalizeLeadingZeros(candidate, lo + 1) else AmountEdit(text, hi)
}

/**
 * Inserts a decimal separator at the caret (replacing any selection). A leading dot gets a
 * "0" prefix so the dot always follows a digit; rejected if it would add a second dot or
 * leave more than [MAX_DECIMALS] fractional digits.
 */
fun amountInsertSeparator(text: String, selStart: Int, selEnd: Int): AmountEdit {
    val (lo, hi) = orderedSelection(text, selStart, selEnd)
    var candidate = text.substring(0, lo) + "." + text.substring(hi)
    var cursor = lo + 1
    if (candidate.startsWith(".")) {
        candidate = "0$candidate"
        cursor += 1
    }
    return if (isMoneyShaped(candidate)) normalizeLeadingZeros(candidate, cursor) else AmountEdit(text, hi)
}

/**
 * Backspace at the caret: deletes the selection if any, otherwise the character before the
 * caret. Deleting everything collapses to "0" so the amount is never empty.
 */
fun amountBackspace(text: String, selStart: Int, selEnd: Int): AmountEdit {
    val (lo, hi) = orderedSelection(text, selStart, selEnd)
    val (candidate, cursor) = when {
        lo != hi -> text.substring(0, lo) + text.substring(hi) to lo
        lo > 0 -> text.substring(0, lo - 1) + text.substring(lo) to (lo - 1)
        else -> return AmountEdit(text, 0)
    }
    if (candidate.isEmpty()) return AmountEdit("0", 1)
    return normalizeLeadingZeros(candidate, cursor)
}

private fun orderedSelection(text: String, a: Int, b: Int): Pair<Int, Int> {
    val lo = minOf(a, b).coerceIn(0, text.length)
    val hi = maxOf(a, b).coerceIn(0, text.length)
    return lo to hi
}

/** Only digits and at most one dot, with no more than [MAX_DECIMALS] fractional digits. */
private fun isMoneyShaped(s: String): Boolean {
    if (s.count { it == '.' } > 1) return false
    if (s.any { !it.isDigit() && it != '.' }) return false
    return !('.' in s && s.substringAfter('.').length > MAX_DECIMALS)
}

/**
 * Drops redundant leading zeros in the integer part (keeping a single "0"), shifting the
 * caret left by however many were removed so it stays over the same digit.
 */
private fun normalizeLeadingZeros(candidate: String, cursor: Int): AmountEdit {
    val dot = candidate.indexOf('.')
    val intEnd = if (dot >= 0) dot else candidate.length
    val intPart = candidate.substring(0, intEnd)
    val rest = candidate.substring(intEnd)
    val stripped = intPart.trimStart('0').ifEmpty { "0" }
    val removed = intPart.length - stripped.length
    val newText = stripped + rest
    return AmountEdit(newText, (cursor - removed).coerceIn(0, newText.length))
}
