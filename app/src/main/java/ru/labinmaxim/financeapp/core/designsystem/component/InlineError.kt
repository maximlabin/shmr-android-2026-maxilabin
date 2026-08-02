package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.util.UiText
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val ContentPadding = 24.dp
private val ContentSpacing = 16.dp

/**
 * Non-blocking error state for a screen's content area: a centered message and a
 * retry button that fill only the body, leaving the bottom navigation reachable.
 * Use this for list/section load failures (unlike [ErrorDialog], which is a modal
 * that blocks the whole app and suits action errors that must be acknowledged) so
 * the app stays usable offline and the user can switch sections.
 */
@Composable
fun InlineError(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    message: UiText? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(ContentPadding),
        verticalArrangement = Arrangement.spacedBy(ContentSpacing, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message?.asString() ?: stringResource(R.string.error_generic),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetry) {
            Text(text = stringResource(R.string.error_retry))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun InlineErrorPreview() {
    Shmrandroid2026maximlabinTheme {
        InlineError(onRetry = {})
    }
}
