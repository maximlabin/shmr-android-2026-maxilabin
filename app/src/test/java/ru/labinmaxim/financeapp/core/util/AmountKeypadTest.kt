package ru.labinmaxim.financeapp.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class AmountKeypadTest {

    // region amountInsertDigit

    @Test
    fun `appends a digit at the caret at the end`() {
        assertEquals(AmountEdit("1500", 4), amountInsertDigit("150", 3, 3, 0))
    }

    @Test
    fun `inserts a digit in the middle at the caret`() {
        // caret between "1" and "50" → "1250"
        assertEquals(AmountEdit("1250", 2), amountInsertDigit("150", 1, 1, 2))
    }

    @Test
    fun `replaces a lone leading zero`() {
        assertEquals(AmountEdit("5", 1), amountInsertDigit("0", 1, 1, 5))
    }

    @Test
    fun `keeps typing fractional digits up to two places`() {
        assertEquals(AmountEdit("10.5", 4), amountInsertDigit("10.", 3, 3, 5))
        assertEquals(AmountEdit("10.55", 5), amountInsertDigit("10.5", 4, 4, 5))
    }

    @Test
    fun `ignores a third fractional digit`() {
        assertEquals(AmountEdit("10.55", 5), amountInsertDigit("10.55", 5, 5, 9))
    }

    @Test
    fun `a digit replaces the current selection`() {
        // whole "150" selected, type 9 → "9"
        assertEquals(AmountEdit("9", 1), amountInsertDigit("150", 0, 3, 9))
    }

    // endregion

    // region amountInsertSeparator

    @Test
    fun `adds a separator at the caret`() {
        assertEquals(AmountEdit("100.", 4), amountInsertSeparator("100", 3, 3))
    }

    @Test
    fun `separator in the middle splits the number`() {
        // caret between "1" and "00" → "1.00" (two decimals, ok)
        assertEquals(AmountEdit("1.00", 2), amountInsertSeparator("100", 1, 1))
    }

    @Test
    fun `ignores a second separator`() {
        assertEquals(AmountEdit("100.5", 5), amountInsertSeparator("100.5", 5, 5))
    }

    @Test
    fun `a leading separator gets a zero prefix`() {
        assertEquals(AmountEdit("0.", 2), amountInsertSeparator("", 0, 0))
    }

    // endregion

    // region amountBackspace

    @Test
    fun `backspace deletes the character before the caret`() {
        assertEquals(AmountEdit("10", 2), amountBackspace("105", 3, 3))
    }

    @Test
    fun `backspace deletes a selection`() {
        assertEquals(AmountEdit("15", 1), amountBackspace("105", 1, 2))
    }

    @Test
    fun `backspace of the last digit yields zero`() {
        assertEquals(AmountEdit("0", 1), amountBackspace("5", 1, 1))
    }

    @Test
    fun `backspace at the start is a no-op`() {
        assertEquals(AmountEdit("105", 0), amountBackspace("105", 0, 0))
    }

    // endregion
}
