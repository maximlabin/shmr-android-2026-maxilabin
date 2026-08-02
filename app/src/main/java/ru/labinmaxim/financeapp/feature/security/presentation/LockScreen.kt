package ru.labinmaxim.financeapp.feature.security.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.designsystem.component.PinDots
import ru.labinmaxim.financeapp.core.designsystem.component.PinKeypad
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private const val PIN_LENGTH = 4
private val ScreenHorizontalPadding = 20.dp
private val LockIconSize = 48.dp
private val IconToTitleSpacing = 16.dp
private val TitleToDotsSpacing = 32.dp
private val DotsToErrorSpacing = 16.dp

/**
 * Full-screen app-lock gate: a lock icon, a prompt, the PIN dots and the keypad.
 * Stateless — the hosting screen owns [LockViewModel] and forwards key events, so
 * the same instance survives configuration changes and this composable stays
 * preview- and test-friendly.
 */
@Composable
fun LockScreen(
    state: LockUiState,
    onDigit: (Int) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = ScreenHorizontalPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(LockIconSize),
                )
                Spacer(modifier = Modifier.height(IconToTitleSpacing))
                Text(
                    text = stringResource(R.string.pin_unlock_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(TitleToDotsSpacing))
                PinDots(filled = state.enteredCount, total = PIN_LENGTH)
                if (state.isError) {
                    Spacer(modifier = Modifier.height(DotsToErrorSpacing))
                    Text(
                        text = stringResource(R.string.pin_wrong),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            PinKeypad(onDigitClick = onDigit, onDeleteClick = onDelete)
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun LockScreenPreview() {
    Shmrandroid2026maximlabinTheme {
        LockScreen(state = LockUiState(isLocked = true, enteredCount = 2), onDigit = {}, onDelete = {})
    }
}
