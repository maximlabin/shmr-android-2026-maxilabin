package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val BannerHorizontalPadding = 16.dp
private val BannerEndPadding = 4.dp
private val BannerVerticalPadding = 8.dp
private val BannerContentSpacing = 8.dp
private val BannerIconSize = 20.dp
private val BannerCloseSize = 32.dp

// Success role isn't part of the Material3 scheme, so the "restored" strip uses
// a soft green container / dark green content, mirroring the offline strip's tone.
private val RestoredContainer = Color(0xFFD7F4DD)
private val RestoredContent = Color(0xFF0F5223)

/**
 * Thin, full-width "you are offline" strip meant to sit under the top bar. It is
 * stateless: [visible] drives an animated expand/fade in and out, so callers can
 * simply feed it a `Flow<Boolean>` collected from `ConnectivityObserver`. Styled
 * on the error-container role to read as a soft, non-alarming warning.
 */
@Composable
fun OfflineBanner(
    visible: Boolean,
    modifier: Modifier = Modifier,
    onClose: () -> Unit = {},
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = BannerHorizontalPadding,
                        end = BannerEndPadding,
                        top = BannerVerticalPadding,
                        bottom = BannerVerticalPadding,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BannerContentSpacing),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudOff,
                    contentDescription = null,
                    modifier = Modifier.size(BannerIconSize),
                )
                Text(
                    text = stringResource(R.string.offline_banner),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(BannerCloseSize),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.offline_banner_close),
                        modifier = Modifier.size(BannerIconSize),
                    )
                }
            }
        }
    }
}

/**
 * Transient "connection restored" counterpart to [OfflineBanner], shown briefly
 * when the network comes back. Stateless like the offline strip: [visible]
 * drives the same expand/fade animation, and the caller is expected to flip it
 * back off after a short delay (there is no close button — it self-dismisses).
 */
@Composable
fun ConnectionRestoredBanner(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        Surface(
            color = RestoredContainer,
            contentColor = RestoredContent,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = BannerHorizontalPadding,
                        vertical = BannerVerticalPadding,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BannerContentSpacing),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudDone,
                    contentDescription = null,
                    modifier = Modifier.size(BannerIconSize),
                )
                Text(
                    text = stringResource(R.string.connection_restored_banner),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun OfflineBannerPreview() {
    Shmrandroid2026maximlabinTheme {
        OfflineBanner(visible = true)
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun ConnectionRestoredBannerPreview() {
    Shmrandroid2026maximlabinTheme {
        ConnectionRestoredBanner(visible = true)
    }
}
