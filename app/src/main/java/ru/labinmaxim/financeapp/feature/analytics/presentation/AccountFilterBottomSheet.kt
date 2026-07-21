package ru.labinmaxim.financeapp.feature.analytics.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsAccountOption
import ru.labinmaxim.financeapp.ui.theme.FontSize

private val AccountSheetHorizontalPadding = 16.dp
private val AccountSheetTitleFontSize = 28.sp
private val AccountSheetTitleBottomPadding = 8.dp
private val AccountOptionRowMinHeight = 64.dp
private val AccountOptionRowVerticalPadding = 8.dp
private val AccountOptionContentSpacing = 16.dp
private val AccountIconCircleSize = 40.dp
private val AccountOptionCheckSize = 24.dp
private val AccountSheetBottomSpacing = 16.dp

private val EmojiTextStyle = TextStyle(
    fontSize = FontSize.xl,
    lineHeight = FontSize.xl,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AccountFilterBottomSheet(
    options: List<AnalyticsAccountOption>,
    selectedAccountId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = AccountSheetBottomSpacing),
        ) {
            Text(
                text = stringResource(R.string.analytics_filter_account),
                fontSize = AccountSheetTitleFontSize,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(
                    start = AccountSheetHorizontalPadding,
                    end = AccountSheetHorizontalPadding,
                    bottom = AccountSheetTitleBottomPadding,
                ),
            )
            options.forEachIndexed { index, option ->
                if (index > 0) {
                    HorizontalDivider()
                }
                AccountOptionRow(
                    option = option,
                    selected = option.id == selectedAccountId,
                    onClick = { onSelect(option.id) },
                )
            }
        }
    }
}

@Composable
private fun AccountOptionRow(
    option: AnalyticsAccountOption,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = AccountOptionRowMinHeight)
            .clickable(onClick = onClick)
            .padding(
                horizontal = AccountSheetHorizontalPadding,
                vertical = AccountOptionRowVerticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AccountOptionContentSpacing),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.size(AccountIconCircleSize),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize(),
            ) {
                Text(
                    text = option.emoji,
                    style = EmojiTextStyle,
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = option.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (option.subtitle != null) {
                Text(
                    text = option.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(AccountOptionCheckSize),
            )
        }
    }
}
