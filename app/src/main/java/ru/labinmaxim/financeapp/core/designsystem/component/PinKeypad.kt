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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.ui.theme.KeyboardBackground
import ru.labinmaxim.financeapp.ui.theme.KeyboardKey
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val KeypadPadding = 6.dp
private val KeySpacing = 6.dp
private val KeyHeight = 48.dp
private val KeyCornerRadius = 8.dp
private val KeyElevation = 1.dp
private val KeyIconSize = 24.dp
private val BottomSpace = 20.dp

private val KeyTextStyle = TextStyle(
    fontSize = 24.sp,
    fontWeight = FontWeight.Normal,
)

private val DigitRows = listOf(
    listOf(1, 2, 3),
    listOf(4, 5, 6),
    listOf(7, 8, 9),
)

/** testTag prefix for a digit key, e.g. `pin_key_5`; the delete key is [DELETE_TAG]. */
const val PIN_KEY_TAG_PREFIX = "pin_key_"
const val PIN_DELETE_TAG = "pin_key_delete"

/**
 * PIN entry keypad: digits 1–9, then an empty cell, `0` and a backspace, laid out
 * on the Figma `#E6E0E9` surface with white, softly shadowed keys. Unlike
 * [NumericKeyboard] there is no decimal key — the bottom-left slot is blank.
 */
@Composable
fun PinKeypad(
    onDigitClick: (Int) -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(KeyboardBackground)
            .padding(KeypadPadding),
        verticalArrangement = Arrangement.spacedBy(KeySpacing),
    ) {
        DigitRows.forEach { row ->
            KeyRow {
                row.forEach { digit -> DigitKey(digit = digit, onClick = onDigitClick) }
            }
        }
        KeyRow {
            Spacer(modifier = Modifier.weight(1f).height(KeyHeight))
            DigitKey(digit = 0, onClick = onDigitClick)
            KeyCell(onClick = onDeleteClick, testTag = PIN_DELETE_TAG) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Backspace,
                    contentDescription = stringResource(R.string.numeric_keyboard_delete),
                    modifier = Modifier.size(KeyIconSize),
                )
            }
        }
        Spacer(modifier = Modifier.height(BottomSpace))
    }
}

@Composable
private fun KeyRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(KeySpacing),
        content = content,
    )
}

@Composable
private fun RowScope.DigitKey(digit: Int, onClick: (Int) -> Unit) {
    KeyCell(onClick = { onClick(digit) }, testTag = "$PIN_KEY_TAG_PREFIX$digit") {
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
    testTag: String,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(KeyCornerRadius),
        color = KeyboardKey,
        shadowElevation = KeyElevation,
        modifier = Modifier
            .weight(1f)
            .height(KeyHeight)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun PinKeypadPreview() {
    Shmrandroid2026maximlabinTheme {
        PinKeypad(onDigitClick = {}, onDeleteClick = {})
    }
}
