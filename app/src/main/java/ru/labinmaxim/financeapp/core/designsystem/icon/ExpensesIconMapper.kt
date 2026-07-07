package ru.labinmaxim.financeapp.core.designsystem.icon

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalMovies
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.ui.graphics.vector.ImageVector

/** Maps a mock [iconTag] to a placeholder icon until real category icons are exported from Figma. */
fun expensesIconFor(iconTag: String): ImageVector = when (iconTag) {
    "food" -> Icons.Outlined.Fastfood
    "transport" -> Icons.Outlined.DirectionsCar
    "housing" -> Icons.Outlined.Home
    "entertainment" -> Icons.Outlined.LocalMovies
    "health" -> Icons.Outlined.Favorite
    "shopping" -> Icons.Outlined.ShoppingBag
    else -> Icons.Outlined.MoreHoriz
}
