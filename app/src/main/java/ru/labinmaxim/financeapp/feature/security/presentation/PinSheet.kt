package ru.labinmaxim.financeapp.feature.security.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.designsystem.component.PinDots
import ru.labinmaxim.financeapp.core.designsystem.component.PinKeypad

private const val PIN_LENGTH = 4
private val SheetCornerRadius = 24.dp
private val TitleHorizontalPadding = 20.dp
private val TitleVerticalPadding = 12.dp
private val TitleFontSize = 28.sp
private val PromptVerticalPadding = 24.dp
private val PromptSpacing = 32.dp

/**
 * Bottom-sheet for setting or changing the app-lock PIN, matching the
 * "Изменить ПИН-код" Figma frame: a title, a stage prompt, the dots indicator and
 * the PIN keypad. Closes itself once the new PIN is confirmed and saved.
 */
@Composable
fun PinSheet(
    onDismiss: () -> Unit,
    viewModel: PinViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isDone) {
        if (state.isDone) onDismiss()
    }
    PinSheetContent(
        state = state,
        onDigit = viewModel::onDigit,
        onDelete = viewModel::onDelete,
        onDismiss = onDismiss,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PinSheetContent(
    state: PinUiState,
    onDigit: (Int) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = SheetCornerRadius, topEnd = SheetCornerRadius),
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = { WindowInsets(0) },
    ) {
        Text(
            text = stringResource(R.string.pin_change_title),
            fontSize = TitleFontSize,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(
                horizontal = TitleHorizontalPadding,
                vertical = TitleVerticalPadding,
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = PromptVerticalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PromptSpacing),
        ) {
            Text(
                text = stringResource(promptRes(state)),
                style = MaterialTheme.typography.bodyLarge,
                color = if (state.isError) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            PinDots(filled = state.enteredCount, total = PIN_LENGTH)
        }
        PinKeypad(onDigitClick = onDigit, onDeleteClick = onDelete)
    }
}

private fun promptRes(state: PinUiState): Int = when {
    state.isError -> R.string.pin_mismatch
    state.stage == PinStage.CONFIRM -> R.string.pin_repeat
    else -> R.string.pin_enter_new
}
