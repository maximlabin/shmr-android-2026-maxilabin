package ru.labinmaxim.financeapp.feature.analytics.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.feature.analytics.domain.model.AnalyticsCategoryOption
import ru.labinmaxim.financeapp.ui.theme.FontSize

private val CategoriesSheetHorizontalPadding = 16.dp
private val CategoriesSheetTitleFontSize = 28.sp
private val CategoriesSheetTitleBottomPadding = 8.dp
private val CategoryOptionRowHeight = 64.dp
private val CategoryOptionContentSpacing = 16.dp
private val CategoryIconCircleSize = 40.dp
private val CategoriesSheetButtonTopPadding = 24.dp
private val CategoriesSheetButtonBottomPadding = 16.dp
private val CategoriesSheetButtonHeight = 52.dp

private val EmojiTextStyle = TextStyle(
    fontSize = FontSize.xl,
    lineHeight = FontSize.xl,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CategoriesFilterBottomSheet(
    options: List<AnalyticsCategoryOption>,
    selectedIds: Set<String>,
    onApply: (Set<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var currentSelection by rememberSaveable { mutableStateOf(selectedIds.toList()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.analytics_filter_categories),
                fontSize = CategoriesSheetTitleFontSize,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(
                    start = CategoriesSheetHorizontalPadding,
                    end = CategoriesSheetHorizontalPadding,
                    bottom = CategoriesSheetTitleBottomPadding,
                ),
            )
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
            ) {
                options.forEachIndexed { index, option ->
                    if (index > 0) {
                        HorizontalDivider()
                    }
                    CategoryOptionRow(
                        option = option,
                        checked = option.id in currentSelection,
                        onToggle = {
                            currentSelection = if (option.id in currentSelection) {
                                currentSelection - option.id
                            } else {
                                currentSelection + option.id
                            }
                        },
                    )
                }
            }
            Button(
                onClick = { onApply(currentSelection.toSet()) },
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = CategoriesSheetHorizontalPadding,
                        end = CategoriesSheetHorizontalPadding,
                        top = CategoriesSheetButtonTopPadding,
                        bottom = CategoriesSheetButtonBottomPadding,
                    )
                    .height(CategoriesSheetButtonHeight),
            ) {
                Text(
                    text = stringResource(R.string.analytics_apply),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Composable
private fun CategoryOptionRow(
    option: AnalyticsCategoryOption,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(CategoryOptionRowHeight)
            .clickable(onClick = onToggle)
            .padding(horizontal = CategoriesSheetHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CategoryOptionContentSpacing),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.size(CategoryIconCircleSize),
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
        Text(
            text = option.name,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = MaterialTheme.colorScheme.outlineVariant,
            ),
        )
    }
}
