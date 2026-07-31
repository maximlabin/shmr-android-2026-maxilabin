package ru.labinmaxim.financeapp.feature.analytics.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsType

private val TypeSheetHorizontalPadding = 16.dp
private val TypeSheetTitleFontSize = 28.sp
private val TypeSheetTitleBottomPadding = 8.dp
private val TypeOptionRowHeight = 56.dp
private val TypeOptionIndicatorSize = 24.dp
private val TypeOptionIndicatorBorderWidth = 2.dp
private val TypeOptionCheckSize = 16.dp
private val TypeSheetButtonTopPadding = 24.dp
private val TypeSheetButtonBottomPadding = 16.dp
private val TypeSheetButtonHeight = 52.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TypeFilterBottomSheet(
    selectedType: AnalyticsType,
    onApply: (AnalyticsType) -> Unit,
    onDismiss: () -> Unit,
) {
    var currentSelection by rememberSaveable { mutableStateOf(selectedType) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.analytics_filter_type),
                fontSize = TypeSheetTitleFontSize,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(
                    start = TypeSheetHorizontalPadding,
                    end = TypeSheetHorizontalPadding,
                    bottom = TypeSheetTitleBottomPadding,
                ),
            )
            AnalyticsType.entries.forEachIndexed { index, type ->
                if (index > 0) {
                    HorizontalDivider()
                }
                TypeOptionRow(
                    label = stringResource(type.labelRes()),
                    selected = type == currentSelection,
                    onClick = { currentSelection = type },
                )
            }
            Button(
                onClick = { onApply(currentSelection) },
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = TypeSheetHorizontalPadding,
                        end = TypeSheetHorizontalPadding,
                        top = TypeSheetButtonTopPadding,
                        bottom = TypeSheetButtonBottomPadding,
                    )
                    .height(TypeSheetButtonHeight),
            ) {
                Text(
                    text = stringResource(R.string.analytics_done),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Composable
private fun TypeOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(TypeOptionRowHeight)
            .clickable(onClick = onClick)
            .padding(horizontal = TypeSheetHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(TypeOptionIndicatorSize)
                    .background(color = MaterialTheme.colorScheme.primary, shape = CircleShape),
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(TypeOptionCheckSize),
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(TypeOptionIndicatorSize)
                    .border(
                        width = TypeOptionIndicatorBorderWidth,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape,
                    ),
            )
        }
    }
}
