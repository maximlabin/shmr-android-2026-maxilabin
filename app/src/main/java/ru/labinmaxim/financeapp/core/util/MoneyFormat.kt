package ru.labinmaxim.financeapp.core.util

import java.math.BigDecimal
import java.math.RoundingMode

private val CURRENCY_SYMBOLS = mapOf(
    "RUB" to "₽",
    "USD" to "$",
    "EUR" to "€",
    "GBP" to "£",
    "CNY" to "¥",
)

fun currencySymbol(currency: String): String = CURRENCY_SYMBOLS[currency] ?: currency

fun formatMoney(amount: BigDecimal, currency: String): String {
    val noDecimals = amount.stripTrailingZeros().scale() <= 0
    // Round rather than throw: converted amounts (multi-currency) can carry a long
    // fractional tail, and setScale without a mode uses UNNECESSARY → ArithmeticException.
    val normalized = if (noDecimals) {
        amount.setScale(0, RoundingMode.HALF_UP)
    } else {
        amount.setScale(2, RoundingMode.HALF_UP)
    }
    val plain = normalized.toPlainString()
    val sign = if (plain.startsWith("-")) "-" else ""
    val digits = plain.removePrefix("-")
    val intPart = digits.substringBefore('.')
    val fracPart = digits.substringAfter('.', "")
    val grouped = intPart.reversed().chunked(3).joinToString(" ").reversed()
    val number = if (fracPart.isEmpty()) grouped else "$grouped,$fracPart"
    return "$sign$number ${currencySymbol(currency)}"
}

fun formatMoney(amount: String, currency: String): String =
    formatMoney(amount.toBigDecimalOrNull() ?: BigDecimal.ZERO, currency)
