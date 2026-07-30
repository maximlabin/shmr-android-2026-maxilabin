package ru.labinmaxim.financeapp.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class AmountKeypadTest {

    @Test
    fun `appends a digit to a plain number`() {
        assertEquals("1500", appendAmountDigit("150", 0))
    }

    @Test
    fun `replaces a lone leading zero`() {
        assertEquals("5", appendAmountDigit("0", 5))
    }

    @Test
    fun `keeps typing fractional digits up to two places`() {
        assertEquals("10.5", appendAmountDigit("10.", 5))
        assertEquals("10.55", appendAmountDigit("10.5", 5))
    }

    @Test
    fun `ignores a third fractional digit`() {
        assertEquals("10.55", appendAmountDigit("10.55", 9))
    }

    @Test
    fun `adds a separator once`() {
        assertEquals("100.", appendAmountSeparator("100"))
        assertEquals("100.5", appendAmountSeparator("100.5"))
    }

    @Test
    fun `a separator on an empty value yields zero-dot`() {
        assertEquals("0.", appendAmountSeparator(""))
    }
}
