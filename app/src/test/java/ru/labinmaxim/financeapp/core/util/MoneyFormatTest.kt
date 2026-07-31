package ru.labinmaxim.financeapp.core.util

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormatTest {

    // region currencySymbol

    @Test
    fun `currencySymbol maps known currencies`() {
        assertEquals("₽", currencySymbol("RUB"))
        assertEquals("$", currencySymbol("USD"))
        assertEquals("€", currencySymbol("EUR"))
    }

    @Test
    fun `currencySymbol falls back to the raw code for unknown currency`() {
        assertEquals("GBP", currencySymbol("GBP"))
    }

    // endregion

    // region formatMoney(BigDecimal, String)

    @Test
    fun `formatMoney drops decimals for whole numbers`() {
        assertEquals("1 234 ₽", formatMoney(BigDecimal("1234"), "RUB"))
    }

    @Test
    fun `formatMoney keeps two decimals for fractional amounts`() {
        assertEquals("1 234,50 ₽", formatMoney(BigDecimal("1234.5"), "RUB"))
    }

    @Test
    fun `formatMoney groups thousands with a space`() {
        assertEquals("1 000 000 ₽", formatMoney(BigDecimal("1000000"), "RUB"))
    }

    @Test
    fun `formatMoney keeps the minus sign in front of the number`() {
        assertEquals("-500 ₽", formatMoney(BigDecimal("-500"), "RUB"))
    }

    @Test
    fun `formatMoney of zero has no grouping and no sign`() {
        assertEquals("0 ₽", formatMoney(BigDecimal.ZERO, "RUB"))
    }

    @Test
    fun `formatMoney uses the currency symbol for the given currency`() {
        assertEquals("10 $", formatMoney(BigDecimal("10"), "USD"))
    }

    // endregion

    // region formatMoney(String, String)

    @Test
    fun `formatMoney parses a numeric string`() {
        assertEquals("99,99 ₽", formatMoney("99.99", "RUB"))
    }

    @Test
    fun `formatMoney treats an unparsable string as zero`() {
        assertEquals("0 ₽", formatMoney("not-a-number", "RUB"))
    }

    @Test
    fun `formatMoney treats a blank string as zero`() {
        assertEquals("0 ₽", formatMoney("", "RUB"))
    }

    // endregion
}
