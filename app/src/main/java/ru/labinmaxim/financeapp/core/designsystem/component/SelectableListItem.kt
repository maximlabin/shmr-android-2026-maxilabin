package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val ItemHeight = 56.dp
private val CheckIconSize = 24.dp

/**
 * Single, tappable option row for the app's pickers (currency, account,
 * category, …). Reuses [Heading] for the same lead / title / trail rhythm as the
 * rest of the lists; when [selected] it is tinted with the selection-indicator
 * role and shows a trailing check. Stateless — [selected] and [onClick] are
 * hoisted by the caller.
 */
@Composable
fun SelectableListItem(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String = "",
    lead: @Composable () -> Unit = {},
) {
    Heading(
        modifier = modifier
            .clickable(onClick = onClick)
            .then(
                if (selected) {
                    Modifier.background(MaterialTheme.colorScheme.secondaryContainer)
                } else {
                    Modifier
                },
            )
            .height(ItemHeight),
        lead = lead,
        trail = {
            if (selected) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = stringResource(R.string.picker_selected),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(CheckIconSize),
                )
            }
        },
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (supportingText.isNotBlank()) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun SelectableListItemPreview() {
    Shmrandroid2026maximlabinTheme {
        Column {
            SelectableListItem(
                title = "Сбербанк",
                supportingText = "Основной счёт",
                selected = true,
                onClick = {},
            )
            HorizontalDivider()
            SelectableListItem(
                title = "Тинькофф",
                selected = false,
                onClick = {},
            )
        }
    }
}
