package ru.labinmaxim.financeapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Typography = Typography(
    // Основной текст строк списков (заголовок, сумма в trail)
    bodyLarge = TextStyle(
        fontSize = FontSize.lg,
        lineHeight = FontSize.lg,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp,
    ),
    // Вторичный текст: подписи, числа в строках списков
    bodyMedium = TextStyle(
        fontSize = FontSize.md,
        lineHeight = FontSize.md,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp,
    ),
    // Крупные суммы (итог в шапке списка)
    displayMedium = TextStyle(
        fontSize = FontSize.display,
        lineHeight = FontSize.display,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.sp,
    ),
)
