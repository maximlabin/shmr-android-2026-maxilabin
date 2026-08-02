package ru.labinmaxim.financeapp.core.locale

/**
 * A user-selectable app language. [tag] is a BCP-47 language tag applied to the
 * app locale; [flag] and [nativeName] are shown in the picker and are the same
 * in every locale (a language's own name), so they are not translatable strings.
 */
enum class AppLanguage(
    val tag: String,
    val flag: String,
    val nativeName: String,
) {
    RUSSIAN("ru", "🇷🇺", "Русский"),
    ENGLISH("en", "🇬🇧", "English"),
    GERMAN("de", "🇩🇪", "Deutsch"),
    FRENCH("fr", "🇫🇷", "Français"),
    SPANISH("es", "🇪🇸", "Español");

    companion object {
        val DEFAULT = RUSSIAN

        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag == tag } ?: DEFAULT
    }
}
