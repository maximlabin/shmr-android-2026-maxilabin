package ru.labinmaxim.financeapp.core.util

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Converts amounts between currencies using a static rate table. The SHMR API has no
 * exchange-rate endpoint, so rates are hardcoded and edited by hand — good enough for an
 * offline-first consolidated balance, and pure/side-effect-free so it stays unit-testable.
 *
 * Rates are expressed as the value of one unit of each currency in the base ([BASE]),
 * so a conversion is `amount * rate[from] / rate[to]`.
 */
object CurrencyConverter {

    private const val BASE = "RUB"

    /** Value of 1 unit of the currency in [BASE]. Update by hand as needed. */
    private val ratesInBase: Map<String, BigDecimal> = mapOf(
        "RUB" to BigDecimal.ONE,
        "USD" to BigDecimal("90"),
        "EUR" to BigDecimal("100"),
        "GBP" to BigDecimal("115"),
        "CNY" to BigDecimal("12.5"),
    )

    /** Whether both currencies are known and an amount can be converted between them. */
    fun canConvert(from: String, to: String): Boolean =
        ratesInBase.containsKey(from) && ratesInBase.containsKey(to)

    /**
     * Converts [amount] from currency [from] to currency [to], or returns `null` when
     * either code is unknown. A same-currency conversion returns [amount] unchanged.
     */
    fun convert(amount: BigDecimal, from: String, to: String): BigDecimal? {
        if (from == to) return amount
        val fromRate = ratesInBase[from] ?: return null
        val toRate = ratesInBase[to] ?: return null
        return amount.multiply(fromRate)
            .divide(toRate, MathContext(DIVISION_PRECISION, RoundingMode.HALF_UP))
    }

    private const val DIVISION_PRECISION = 12
}
