package ru.labinmaxim.financeapp.feature.settings.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.locale.AppLanguage

private val DialogCornerRadius = 24.dp
private val DialogHorizontalMargin = 24.dp
private val DialogHorizontalPadding = 20.dp
private val TitleFontSize = 28.sp
private val TitleVerticalPadding = 12.dp
private val RowVerticalPadding = 16.dp
private val RowContentSpacing = 12.dp
private val FlagFontSize = 24.sp
private val CheckIconSize = 20.dp

/**
 * Language picker rendered as a popup dialog: the "Язык" title and a row per
 * [AppLanguage] (flag + native name), with a trailing check on the [selected]
 * one. Mirrors the Figma "Язык" drawer.
 */
@Composable
fun LanguageDialog(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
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
            Column(modifier = Modifier.padding(horizontal = DialogHorizontalPadding)) {
                Text(
                    text = stringResource(R.string.settings_language),
                    fontSize = TitleFontSize,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = TitleVerticalPadding),
                )
                AppLanguage.entries.forEach { language ->
                    LanguageRow(
                        language = language,
                        selected = language == selected,
                        onClick = { onSelect(language) },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
private fun LanguageRow(
    language: AppLanguage,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = RowVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RowContentSpacing),
    ) {
        Text(text = language.flag, fontSize = FlagFontSize)
        Text(
            text = language.nativeName,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(CheckIconSize),
            )
        }
    }
}
