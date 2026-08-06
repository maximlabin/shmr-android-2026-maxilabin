package ru.labinmaxim.financeapp.feature.transactions.presentation.edit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.util.CalendarGrid
import ru.labinmaxim.financeapp.ui.theme.FontSize
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/*
 * Pickers opened from the buttons inside AddTransactionSheet (Статья / Счёт /
 * Дата). Visual style mirrors the analytics filter sheets so the whole app
 * shares one look for these selection surfaces.
 */

private val SelectionSheetHorizontalPadding = 16.dp
private val SelectionSheetTitleFontSize = 28.sp
private val SelectionSheetTitleBottomPadding = 8.dp
private val SelectionSheetBottomSpacing = 16.dp
private val OptionRowMinHeight = 64.dp
private val OptionRowVerticalPadding = 8.dp
private val OptionContentSpacing = 16.dp
private val OptionIconCircleSize = 40.dp
private val OptionCheckSize = 24.dp

private val EmojiTextStyle = TextStyle(
    fontSize = FontSize.xl,
    lineHeight = FontSize.xl,
)

/** Single-select list sheet in the analytics filter style (emoji circle + name + check). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun <T> SelectionBottomSheet(
    title: String,
    options: List<T>,
    selected: T?,
    emojiOf: (T) -> String,
    nameOf: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    subtitleOf: (T) -> String? = { null },
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = SelectionSheetBottomSpacing),
        ) {
            Text(
                text = title,
                fontSize = SelectionSheetTitleFontSize,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(
                    start = SelectionSheetHorizontalPadding,
                    end = SelectionSheetHorizontalPadding,
                    bottom = SelectionSheetTitleBottomPadding,
                ),
            )
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
            ) {
                options.forEachIndexed { index, option ->
                    if (index > 0) {
                        HorizontalDivider()
                    }
                    OptionRow(
                        emoji = emojiOf(option),
                        name = nameOf(option),
                        subtitle = subtitleOf(option),
                        selected = option == selected,
                        onClick = { onSelect(option) },
                    )
                }
            }
        }
    }
}

@Composable
private fun OptionRow(
    emoji: String,
    name: String,
    subtitle: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = OptionRowMinHeight)
            .clickable(onClick = onClick)
            .padding(
                horizontal = SelectionSheetHorizontalPadding,
                vertical = OptionRowVerticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OptionContentSpacing),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.size(OptionIconCircleSize),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize(),
            ) {
                Text(text = emoji, style = EmojiTextStyle)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(OptionCheckSize),
            )
        }
    }
}

// --- Date picker (analytics custom-period calendar, single date) -------------

private val RU_MONTHS = listOf(
    "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
    "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь",
)
private val RU_WEEKDAYS = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

/** Single-date calendar sheet matching the analytics custom-period style. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DatePickerBottomSheet(
    initialDate: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedMillis by remember {
        mutableLongStateOf(
            CalendarGrid.utcMillis(initialDate.year, initialDate.monthValue - 1, initialDate.dayOfMonth),
        )
    }
    var displayYear by remember { mutableIntStateOf(initialDate.year) }
    var displayMonth by remember { mutableIntStateOf(initialDate.monthValue - 1) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = stringResource(R.string.transaction_edit_date),
                fontSize = SelectionSheetTitleFontSize,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(
                    start = SelectionSheetHorizontalPadding,
                    end = SelectionSheetHorizontalPadding,
                    bottom = SelectionSheetTitleBottomPadding,
                ),
            )
            CalendarMonth(
                year = displayYear,
                month = displayMonth,
                selectedMillis = selectedMillis,
                showNavigation = true,
                onPrev = {
                    val (y, m) = CalendarGrid.prevMonth(displayYear, displayMonth)
                    displayYear = y; displayMonth = m
                },
                onNext = {
                    val (y, m) = CalendarGrid.nextMonth(displayYear, displayMonth)
                    displayYear = y; displayMonth = m
                },
                onDayClick = { selectedMillis = it },
            )
            val (nextYear, nextMon) = CalendarGrid.nextMonth(displayYear, displayMonth)
            CalendarMonth(
                year = nextYear,
                month = nextMon,
                selectedMillis = selectedMillis,
                showNavigation = false,
                onPrev = {},
                onNext = {},
                onDayClick = { selectedMillis = it },
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = SelectionSheetHorizontalPadding,
                        end = SelectionSheetHorizontalPadding,
                        top = 24.dp,
                        bottom = 32.dp,
                    ),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
            ) {
                TextButton(onClick = onDismiss) {
                    Text(text = stringResource(R.string.picker_dialog_cancel))
                }
                Button(
                    onClick = {
                        val date = Instant.ofEpochMilli(selectedMillis)
                            .atZone(ZoneOffset.UTC).toLocalDate()
                        onConfirm(date)
                    },
                ) {
                    Text(text = stringResource(R.string.analytics_apply))
                }
            }
        }
    }
}

@Composable
private fun CalendarMonth(
    year: Int,
    month: Int,
    selectedMillis: Long,
    showNavigation: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onDayClick: (Long) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            if (showNavigation) {
                IconButton(onClick = onPrev, modifier = Modifier.align(Alignment.CenterStart)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                IconButton(onClick = onNext, modifier = Modifier.align(Alignment.CenterEnd)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            Text(
                text = "${RU_MONTHS[month]} $year",
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
        ) {
            RU_WEEKDAYS.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        val firstDow = CalendarGrid.firstDayOfWeekMon(year, month)
        val daysInMonth = CalendarGrid.daysInMonth(year, month)
        val totalCells = firstDow + daysInMonth
        val rows = (totalCells + 6) / 7
        for (row in 0 until rows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
            ) {
                for (col in 0 until 7) {
                    val day = row * 7 + col - firstDow + 1
                    if (day < 1 || day > daysInMonth) {
                        Spacer(modifier = Modifier.weight(1f).height(40.dp))
                    } else {
                        val dayMillis = CalendarGrid.utcMillis(year, month, day)
                        CalendarDayCell(
                            day = day,
                            selected = dayMillis == selectedMillis,
                            onClick = { onDayClick(dayMillis) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedCircle = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .height(40.dp)
            .drawBehind {
                if (selected) {
                    drawCircle(
                        color = selectedCircle,
                        radius = size.height / 2,
                        center = Offset(size.width / 2, size.height / 2),
                    )
                }
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = day.toString(),
            fontSize = 14.sp,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
    }
}
