package ru.labinmaxim.financeapp.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class EmojiInputTest {

    @Test
    fun `keeps a single emoji`() {
        assertEquals("💳", sanitizeEmojiInput("💳"))
    }

    @Test
    fun `keeps only the last emoji when several are entered`() {
        assertEquals("💰", sanitizeEmojiInput("💳💰"))
    }

    @Test
    fun `rejects plain letters`() {
        assertEquals("", sanitizeEmojiInput("abc"))
        assertEquals("", sanitizeEmojiInput("Счёт"))
    }

    @Test
    fun `rejects digits`() {
        assertEquals("", sanitizeEmojiInput("123"))
    }

    @Test
    fun `an empty input stays empty`() {
        assertEquals("", sanitizeEmojiInput(""))
    }

    @Test
    fun `an emoji typed after text keeps just the emoji`() {
        assertEquals("🏦", sanitizeEmojiInput("bank🏦"))
    }
}
