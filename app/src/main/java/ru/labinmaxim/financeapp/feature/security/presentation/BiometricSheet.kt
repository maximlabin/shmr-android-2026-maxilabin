package ru.labinmaxim.financeapp.feature.security.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val SheetCornerRadius = 24.dp
private val SheetHorizontalPadding = 20.dp
private val SheetBottomPadding = 34.dp
private val TitleFontSize = 22.sp
private val TitleBottomPadding = 16.dp
private val HeroVerticalPadding = 32.dp
private val HeroSpacing = 24.dp
private val BadgeSize = 80.dp
private val BadgeIconSize = 48.dp
private val BadgeAlpha = 0.1f
private val HintMaxWidth = 300.dp
private val CardCornerRadius = 16.dp
private val CardPadding = 20.dp
private val CardToDisclaimerSpacing = 12.dp

/**
 * Bottom-sheet for enabling biometric (Face ID / Touch ID) unlock, matching the
 * Figma "Face ID" frame: a fingerprint badge, a hint, a labelled toggle in a card
 * and an on-device-only disclaimer. The choice persists via [BiometricViewModel].
 */
@Composable
fun BiometricSheet(
    onDismiss: () -> Unit,
    viewModel: BiometricViewModel = hiltViewModel(),
) {
    val enabled by viewModel.enabled.collectAsStateWithLifecycle()
    BiometricSheetContent(
        enabled = enabled,
        onEnabledChange = viewModel::setEnabled,
        onDismiss = onDismiss,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BiometricSheetContent(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = SheetCornerRadius, topEnd = SheetCornerRadius),
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = { WindowInsets(0) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SheetHorizontalPadding)
                .padding(bottom = SheetBottomPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.biometric_title),
                fontSize = TitleFontSize,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = TitleBottomPadding),
            )
            Hero()
            ToggleCard(enabled = enabled, onEnabledChange = onEnabledChange)
            Text(
                text = stringResource(R.string.biometric_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = CardToDisclaimerSpacing),
            )
        }
    }
}

@Composable
private fun Hero() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = HeroVerticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(HeroSpacing),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(BadgeSize)
                .background(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = BadgeAlpha),
                    shape = CircleShape,
                ),
        ) {
            Icon(
                imageVector = Icons.Outlined.Fingerprint,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(BadgeIconSize),
            )
        }
        Text(
            text = stringResource(R.string.biometric_hint),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = HintMaxWidth),
        )
    }
}

@Composable
private fun ToggleCard(enabled: Boolean, onEnabledChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(CardCornerRadius),
            )
            .padding(CardPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(R.string.biometric_toggle_label),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Switch(checked = enabled, onCheckedChange = onEnabledChange)
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 500)
@Composable
private fun BiometricSheetPreview() {
    Shmrandroid2026maximlabinTheme {
        // Preview the content directly (a real ModalBottomSheet needs a host).
        Column {
            Hero()
            ToggleCard(enabled = true, onEnabledChange = {})
        }
    }
}
