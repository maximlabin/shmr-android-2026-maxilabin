package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.labinmaxim.financeapp.core.designsystem.icon.AppIcons
import ru.labinmaxim.financeapp.core.designsystem.icon.ChevronLeft
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val AppTopBarHeight = 64.dp
private val AppTopBarLeadStartSpacing = 12.dp
private val AppTopBarBackButtonSize = 48.dp
private val AppTopBarBackIconSize = 24.dp
private val AppTopBarTitleFontSize = 28.sp

@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(AppTopBarHeight)
            .padding(start = AppTopBarLeadStartSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBackClick != null) {
            Box(
                modifier = Modifier
                    .size(AppTopBarBackButtonSize)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onBackClick,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AppIcons.ChevronLeft,
                    contentDescription = null,
                    modifier = Modifier.size(AppTopBarBackIconSize),
                )
            }
        }
        Text(
            text = title,
            fontSize = AppTopBarTitleFontSize,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun AppTopBarPreview() {
    Shmrandroid2026maximlabinTheme {
        AppTopBar(title = "Аналитика", onBackClick = {})
    }
}
