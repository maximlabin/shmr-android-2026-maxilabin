package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val SheetCornerRadius = 24.dp
private val TitlePadding = 16.dp
private val ListMaxHeight = 480.dp

/**
 * Generic single-choice bottom sheet: a title followed by a scrollable list of
 * homogeneous options separated by dividers. Fully stateless — the caller owns
 * the data ([items]), renders each row via [itemContent] (typically a
 * [SelectableListItem]) and reacts to [onDismiss]. Used by [CurrencyPicker] and
 * reusable for account / category selection.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> PickerBottomSheet(
    title: String,
    items: List<T>,
    key: (T) -> Any,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier,
        shape = RoundedCornerShape(topStart = SheetCornerRadius, topEnd = SheetCornerRadius),
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = { WindowInsets(0) },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(TitlePadding),
            )
            HorizontalDivider()
            LazyColumn(modifier = Modifier.heightIn(max = ListMaxHeight)) {
                items(items, key = key) { item ->
                    itemContent(item)
                    HorizontalDivider()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, widthDp = 412, heightDp = 500)
@Composable
private fun PickerBottomSheetPreview() {
    Shmrandroid2026maximlabinTheme {
        val options = listOf("Сбербанк", "Тинькофф", "Наличные")
        PickerBottomSheet(
            title = "Счёт",
            items = options,
            key = { it },
            onDismiss = {},
        ) { option ->
            SelectableListItem(
                title = option,
                selected = option == "Тинькофф",
                onClick = {},
            )
        }
    }
}
