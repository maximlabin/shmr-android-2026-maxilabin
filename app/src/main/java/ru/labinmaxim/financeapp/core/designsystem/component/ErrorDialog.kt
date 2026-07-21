package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.DialogProperties
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.util.UiText
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

/**
 * Unified, modal error dialog shared by every screen. It dims and blocks the UI
 * behind it and cannot be dismissed by a back press or an outside tap — the user
 * must choose an action. "Повторить" always retries; an optional dismiss action
 * is shown only when [onDismiss] is provided.
 */
@Composable
fun ErrorDialog(
    onRetry: () -> Unit,
    message: UiText? = null,
    onDismiss: (() -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = { onDismiss?.invoke() },
        title = { Text(text = stringResource(R.string.error_title)) },
        text = { Text(text = message?.asString() ?: stringResource(R.string.error_generic)) },
        confirmButton = {
            TextButton(onClick = onRetry) {
                Text(text = stringResource(R.string.error_retry))
            }
        },
        dismissButton = onDismiss?.let { dismiss ->
            {
                TextButton(onClick = dismiss) {
                    Text(text = stringResource(R.string.error_dismiss))
                }
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    )
}

@Preview
@Composable
private fun ErrorDialogPreview() {
    Shmrandroid2026maximlabinTheme {
        ErrorDialog(onRetry = {})
    }
}
