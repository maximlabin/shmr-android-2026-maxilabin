package ru.labinmaxim.financeapp.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import ru.labinmaxim.financeapp.ui.theme.FontSize
private val BottomNavHeight = 80.dp
private val BottomNavTopBorderWidth = 1.dp
private val BottomNavLabelFontSize = FontSize.sm
private val BottomNavLabelLineHeight = FontSize.md
private val BottomNavIndicatorWidth = 64.dp
private val BottomNavIndicatorHeight = 32.dp
private val BottomNavIconSize = 24.dp
private val BottomNavIconLabelGap = 4.dp
private val BottomNavContentBottomPadding = 24.dp

@Composable
fun AppBottomNavigationBar(navController: NavHostController) {
    val currentDestination = navController.currentBackStackEntryAsState().value?.destination

    Column {
        HorizontalDivider(
            thickness = BottomNavTopBorderWidth,
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        NavigationBar(
            modifier = Modifier.height(BottomNavHeight),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            windowInsets = WindowInsets(0),
            tonalElevation = 0.dp
        ) {
            NavDestination.entries.forEach { destination ->
                val isSelected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
                BottomNavItem(
                    destination = destination,
                    isSelected = isSelected,
                    onClick = {
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun RowScope.BottomNavItem(
    destination: NavDestination,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(bottom = BottomNavContentBottomPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
    ) {
        val label = stringResource(destination.labelRes)
        Box(
            modifier = Modifier
                .width(BottomNavIndicatorWidth)
                .height(BottomNavIndicatorHeight)
                .clip(RoundedCornerShape(percent = 50))
                .background(if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = destination.icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(BottomNavIconSize),
            )
        }
        Spacer(modifier = Modifier.height(BottomNavIconLabelGap))
        Text(
            text = label,
            color = contentColor,
            fontSize = BottomNavLabelFontSize,
            lineHeight = BottomNavLabelLineHeight,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}
