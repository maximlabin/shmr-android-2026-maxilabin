package ru.labinmaxim.financeapp.core.util

/**
 * Constrains the account "icon" field to a single emoji instead of arbitrary text.
 * Returns the last emoji code point the user entered (so typing a new one replaces
 * the old), or an empty string when the input isn't an emoji — that way letters and
 * digits are rejected while backspace still clears the field.
 *
 * Detection is intentionally simple: a single code point in the emoji/pictograph
 * planes, or a Unicode "other symbol". It covers the common single-glyph emoji the
 * picker offers; multi-code-point sequences (flags, ZWJ families) are not preserved.
 */
fun sanitizeEmojiInput(raw: String): String {
    if (raw.isEmpty()) return ""
    val lastCodePoint = raw.codePointBefore(raw.length)
    return if (isEmojiCodePoint(lastCodePoint)) String(Character.toChars(lastCodePoint)) else ""
}

private fun isEmojiCodePoint(codePoint: Int): Boolean {
    // Supplementary-plane symbols cover the bulk of emoji (😀 💳 💰 …); the BMP
    // fallback catches symbol glyphs like ☕ ★ that live in the "other symbol" class.
    if (codePoint >= MIN_SUPPLEMENTARY_SYMBOL) return true
    return Character.getType(codePoint) == Character.OTHER_SYMBOL.toInt()
}

private const val MIN_SUPPLEMENTARY_SYMBOL = 0x1F000
