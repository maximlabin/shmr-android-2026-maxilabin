package ru.labinmaxim.financeapp.core.util

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CurrencyConverterTest {

    @Test
    fun `same currency returns the amount unchanged`() {
        val amount = BigDecimal("1234.56")
        assertEquals(amount, CurrencyConverter.convert(amount, "RUB", "RUB"))
    }

    @Test
    fun `converts a foreign currency into the base`() {
        // 1 USD = 90 RUB
        assertEquals(0, BigDecimal("900").compareTo(CurrencyConverter.convert(BigDecimal("10"), "USD", "RUB")))
    }

    @Test
    fun `converts the base into a foreign currency`() {
        // 900 RUB = 10 USD
        assertEquals(0, BigDecimal("10").compareTo(CurrencyConverter.convert(BigDecimal("900"), "RUB", "USD")))
    }

    @Test
    fun `converts between two foreign currencies via the base`() {
        // 100 EUR = 10 000 RUB = 111.11.. USD
        val result = CurrencyConverter.convert(BigDecimal("100"), "EUR", "USD")!!
        assertEquals(0, BigDecimal("111.11").compareTo(result.setScale(2, java.math.RoundingMode.HALF_UP)))
    }

    @Test
    fun `round-trip conversion is lossless enough to recover the original`() {
        val original = BigDecimal("250")
        val toUsd = CurrencyConverter.convert(original, "RUB", "USD")!!
        val back = CurrencyConverter.convert(toUsd, "USD", "RUB")!!
        assertEquals(0, original.compareTo(back.setScale(0, java.math.RoundingMode.HALF_UP)))
    }

    @Test
    fun `unknown source currency returns null`() {
        assertNull(CurrencyConverter.convert(BigDecimal.ONE, "XXX", "RUB"))
    }

    @Test
    fun `unknown target currency returns null`() {
        assertNull(CurrencyConverter.convert(BigDecimal.ONE, "RUB", "XXX"))
    }

    @Test
    fun `canConvert is true for two known currencies`() {
        assertTrue(CurrencyConverter.canConvert("USD", "EUR"))
    }

    @Test
    fun `canConvert is false when a currency is unknown`() {
        assertFalse(CurrencyConverter.canConvert("USD", "XXX"))
    }
}
