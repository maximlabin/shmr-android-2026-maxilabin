package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme
import ru.labinmaxim.financeapp.ui.theme.keyboardColors

private val KeyboardPadding = 6.dp
private val KeyboardBottomBlockHeight = 20.dp

private val KeyboardBottomSpace = 38.dp
private val KeyboardSpacing = 6.dp
private val KeyHeight = 48.dp
private val KeyCornerRadius = 8.dp
private val KeyElevation = 1.dp
private val KeyIconSize = 24.dp

private val KeyTextStyle = TextStyle(
    fontSize = 24.sp,
    fontWeight = FontWeight.Normal,
)

private const val DECIMAL_SEPARATOR = "."

private val DigitRows = listOf(
    listOf(1, 2, 3),
    listOf(4, 5, 6),
    listOf(7, 8, 9),
)

/**
 * Shared numeric keypad used across the app's amount-entry flows: three rows of
 * digit keys plus a bottom row of a decimal point, `0` and a backspace, laid out
 * on the Figma `#E6E0E9` surface with white, softly shadowed keys.
 */
@Composable
fun NumericKeyboard(
    onDigitClick: (Int) -> Unit,
    onDecimalClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()
        .background(keyboardColors.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KeyboardPadding),
            verticalArrangement = Arrangement.spacedBy(KeyboardSpacing),
        ) {
            DigitRows.forEach { row ->
                KeyRow {
                    row.forEach { digit ->
                        DigitKey(digit = digit, onClick = onDigitClick)
                    }
                }
            }
            KeyRow {
                KeyCell(onClick = onDecimalClick) {
                    Text(
                        text = DECIMAL_SEPARATOR,
                        style = KeyTextStyle,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                DigitKey(digit = 0, onClick = onDigitClick)
                KeyCell(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Backspace,
                        contentDescription = stringResource(R.string.numeric_keyboard_delete),
                        modifier = Modifier.size(KeyIconSize),
                    )
                }
            }
            Spacer(modifier = Modifier.height(KeyboardBottomBlockHeight))
        }
        Spacer(modifier = Modifier.height(KeyboardBottomSpace))
    }
}

@Composable
private fun KeyRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(KeyboardSpacing),
        content = content,
    )
}

@Composable
private fun RowScope.DigitKey(digit: Int, onClick: (Int) -> Unit) {
    KeyCell(onClick = { onClick(digit) }) {
        Text(
            text = digit.toString(),
            style = KeyTextStyle,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun RowScope.KeyCell(
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(KeyCornerRadius),
        color = keyboardColors.key,
        shadowElevation = KeyElevation,
        modifier = Modifier
            .weight(1f)
            .height(KeyHeight),
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun NumericKeyboardPreview() {
    Shmrandroid2026maximlabinTheme {
        NumericKeyboard(onDigitClick = {}, onDecimalClick = {}, onDeleteClick = {})
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun NumericKeyboardDarkPreview() {
    Shmrandroid2026maximlabinTheme(darkTheme = true) {
        NumericKeyboard(onDigitClick = {}, onDecimalClick = {}, onDeleteClick = {})
    }
}
