package ru.labinmaxim.financeapp.feature.settings.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Monitor
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.ui.theme.ThemeMode

private val DialogCornerRadius = 24.dp
private val DialogPadding = 20.dp
private val DialogHorizontalMargin = 24.dp
private val TitleFontSize = 28.sp
private val TitleBottomSpacing = 12.dp
private val OptionSpacing = 12.dp
private val OptionCornerRadius = 16.dp
private val OptionBorderWidth = 2.dp
private val OptionPadding = 12.dp
private val OptionInnerSpacing = 12.dp
private val SwatchHeight = 60.dp
private val SwatchCornerRadius = 8.dp
private val LabelSpacing = 4.dp
private val OptionIconSize = 16.dp

private val SwatchBorderColor = Color(0xFFE0E0E0)
private val LightSwatchColor = Color(0xFFFFFFFF)
private val DarkSwatchColor = Color(0xFF1C1B1F)

private data class ThemeOption(
    val mode: ThemeMode,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
)

private val ThemeOptions = listOf(
    ThemeOption(ThemeMode.LIGHT, R.string.theme_light, Icons.Outlined.LightMode),
    ThemeOption(ThemeMode.DARK, R.string.theme_dark, Icons.Outlined.DarkMode),
    ThemeOption(ThemeMode.SYSTEM, R.string.theme_system, Icons.Outlined.Monitor),
)

/**
 * Theme picker rendered as a popup dialog: the "Тема оформления" title and three
 * selectable cards (light / dark / system), each with a preview swatch, an icon
 * and a label. The current [selected] mode gets a highlighted border.
 */
@Composable
fun ThemeModeDialog(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(DialogCornerRadius),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DialogHorizontalMargin),
        ) {
            Column(modifier = Modifier.padding(DialogPadding)) {
                Text(
                    text = stringResource(R.string.settings_theme),
                    fontSize = TitleFontSize,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = TitleBottomSpacing),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(OptionSpacing)) {
                    ThemeOptions.forEach { option ->
                        ThemeOptionCard(
                            option = option,
                            selected = option.mode == selected,
                            onClick = { onSelect(option.mode) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeOptionCard(
    option: ThemeOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor =
        if (selected) MaterialTheme.colorScheme.primary else SwatchBorderColor
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(OptionCornerRadius))
            .border(
                BorderStroke(OptionBorderWidth, borderColor),
                RoundedCornerShape(OptionCornerRadius),
            )
            .clickable(onClick = onClick)
            .padding(OptionPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(OptionInnerSpacing),
    ) {
        ThemeSwatch(option.mode)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LabelSpacing),
        ) {
            Icon(
                imageVector = option.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(OptionIconSize),
            )
            Text(
                text = stringResource(option.labelRes),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ThemeSwatch(mode: ThemeMode) {
    val fill: Modifier = when (mode) {
        ThemeMode.LIGHT -> Modifier.background(LightSwatchColor)
        ThemeMode.DARK -> Modifier.background(DarkSwatchColor)
        ThemeMode.SYSTEM -> Modifier.background(
            Brush.verticalGradient(listOf(LightSwatchColor, DarkSwatchColor)),
        )
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(SwatchHeight)
            .clip(RoundedCornerShape(SwatchCornerRadius))
            .then(fill)
            .border(
                BorderStroke(1.dp, SwatchBorderColor),
                RoundedCornerShape(SwatchCornerRadius),
            ),
    ) {}
}
