package ru.labinmaxim.financeapp.feature.settings.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.designsystem.component.SettingsRow
import ru.labinmaxim.financeapp.core.locale.AppLanguage
import ru.labinmaxim.financeapp.ui.theme.ThemeMode

private val SheetCornerRadius = 24.dp
private val TitleHorizontalPadding = 20.dp
private val TitleVerticalPadding = 12.dp
private val TitleFontSize = 28.sp
private val SectionHeaderHorizontalPadding = 20.dp
private val SectionHeaderVerticalPadding = 8.dp
private val SectionTopSpacing = 12.dp
private val SheetBottomPadding = 23.dp
private val AboutButtonHorizontalPadding = 20.dp
private val AboutButtonTopPadding = 24.dp

/** Distinct settings entries, so callers can route each row to its own destination. */
enum class SettingsItem { CURRENCY, ARTICLES, THEME, LANGUAGE, PIN, BIOMETRY }

private data class SettingsRowUi(
    val item: SettingsItem,
    @StringRes val titleRes: Int,
    val icon: ImageVector,
)

private data class SettingsSection(
    @StringRes val titleRes: Int,
    val rows: List<SettingsRowUi>,
)

private val SettingsSections = listOf(
    SettingsSection(
        titleRes = R.string.settings_section_wallet,
        rows = listOf(
            SettingsRowUi(SettingsItem.CURRENCY, R.string.settings_currency, Icons.Outlined.Payments),
            SettingsRowUi(SettingsItem.ARTICLES, R.string.settings_articles, Icons.AutoMirrored.Outlined.Article),
        ),
    ),
    SettingsSection(
        titleRes = R.string.settings_section_interface,
        rows = listOf(
            SettingsRowUi(SettingsItem.THEME, R.string.settings_theme, Icons.Outlined.DarkMode),
            SettingsRowUi(SettingsItem.LANGUAGE, R.string.settings_language, Icons.Outlined.Language),
        ),
    ),
    SettingsSection(
        titleRes = R.string.settings_section_security,
        rows = listOf(
            SettingsRowUi(SettingsItem.PIN, R.string.settings_pin, Icons.Outlined.Lock),
            SettingsRowUi(SettingsItem.BIOMETRY, R.string.settings_biometry, Icons.Outlined.Fingerprint),
        ),
    ),
)

/**
 * Settings presented as a modal bottom-sheet "drawer" (matching the Figma
 * Profile Drawer frame): a drag handle, the "Настройки" title, then grouped,
 * tappable rows. Opened over whatever tab the user is on and dismissed by swipe
 * or scrim tap.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    onDismiss: () -> Unit,
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    language: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
    onItemClick: (SettingsItem) -> Unit = {},
    onAboutClick: () -> Unit = {},
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showThemeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier,
        shape = RoundedCornerShape(topStart = SheetCornerRadius, topEnd = SheetCornerRadius),
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = { WindowInsets(0) },
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(bottom = SheetBottomPadding),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                fontSize = TitleFontSize,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(
                    horizontal = TitleHorizontalPadding,
                    vertical = TitleVerticalPadding,
                ),
            )
            SettingsSections.forEach { section ->
                SettingsSectionHeader(title = stringResource(section.titleRes))
                section.rows.forEach { row ->
                    SettingsRow(
                        icon = row.icon,
                        title = stringResource(row.titleRes),
                        onClick = {
                            when (row.item) {
                                SettingsItem.THEME -> showThemeDialog = true
                                SettingsItem.LANGUAGE -> showLanguageDialog = true
                                else -> onItemClick(row.item)
                            }
                        },
                    )
                }
            }
            Button(
                onClick = onAboutClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = AboutButtonHorizontalPadding,
                        vertical = AboutButtonTopPadding,
                    ),
            ) {
                Text(text = stringResource(R.string.settings_about))
            }
        }
    }

    if (showThemeDialog) {
        ThemeModeDialog(
            selected = themeMode,
            onSelect = {
                onThemeModeSelected(it)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false },
        )
    }

    if (showLanguageDialog) {
        LanguageDialog(
            selected = language,
            onSelect = {
                onLanguageSelected(it)
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false },
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = SectionTopSpacing + SectionHeaderVerticalPadding,
                bottom = SectionHeaderVerticalPadding,
                start = SectionHeaderHorizontalPadding,
                end = SectionHeaderHorizontalPadding,
            ),
    )
}
