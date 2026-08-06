package ru.labinmaxim.financeapp.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.labinmaxim.financeapp.R
import ru.labinmaxim.financeapp.core.util.CalendarGrid
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale
import java.util.TimeZone

private val SheetHorizontalPadding = 24.dp
private val SheetTitleFontSize = 20.sp
private val SheetTitleBottomPadding = 16.dp
private val FieldSpacing = 12.dp
private val FieldVerticalPadding = 10.dp
private val ButtonsTopPadding = 32.dp
private val ButtonsBottomPadding = 32.dp
private val ButtonsSpacing = 12.dp

private val RU_MONTHS = listOf(
    "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
    "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь",
)
private val RU_WEEKDAYS = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

private fun LocalDate.toUtcMillis(): Long = CalendarGrid.utcMillis(year, monthValue - 1, dayOfMonth)
private fun Long.toUtcLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

private fun formatChip(millis: Long?): String {
    if (millis == null) return ""
    val fmt = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
    fmt.timeZone = TimeZone.getTimeZone("UTC")
    return fmt.format(millis)
}

/**
 * Two-month range calendar in a bottom sheet (the analytics "custom period"
 * picker, lifted into the design system so any screen can filter by date range).
 * Tap a start day, then an end day; [onApply] fires with a normalised
 * `start <= end` pair. Optional [initialStart]/[initialEnd] preselect a range and
 * anchor the first visible month.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangeBottomSheet(
    onApply: (start: LocalDate, end: LocalDate) -> Unit,
    onDismiss: () -> Unit,
    initialStart: LocalDate? = null,
    initialEnd: LocalDate? = null,
) {
    var startMillis by remember { mutableStateOf(initialStart?.toUtcMillis()) }
    var endMillis by remember { mutableStateOf(initialEnd?.toUtcMillis()) }
    val anchor = initialStart ?: LocalDate.now()
    var displayYear by remember { mutableIntStateOf(anchor.year) }
    var displayMonth by remember { mutableIntStateOf(anchor.monthValue - 1) }

    fun onDayClick(millis: Long) {
        when {
            startMillis == null || endMillis != null -> { startMillis = millis; endMillis = null }
            millis < startMillis!! -> { endMillis = startMillis; startMillis = millis }
            else -> endMillis = millis
        }
    }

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
                text = stringResource(R.string.analytics_custom_period_title),
                fontSize = SheetTitleFontSize,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(
                    start = SheetHorizontalPadding,
                    end = SheetHorizontalPadding,
                    bottom = SheetTitleBottomPadding,
                ),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SheetHorizontalPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FieldSpacing),
            ) {
                DateField(text = formatChip(startMillis), modifier = Modifier.weight(1f))
                Text("—", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outlineVariant)
                DateField(text = formatChip(endMillis), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            CalendarMonth(
                year = displayYear,
                month = displayMonth,
                startMillis = startMillis,
                endMillis = endMillis,
                showNavigation = true,
                onPrev = {
                    val (y, m) = CalendarGrid.prevMonth(displayYear, displayMonth)
                    displayYear = y; displayMonth = m
                },
                onNext = {
                    val (y, m) = CalendarGrid.nextMonth(displayYear, displayMonth)
                    displayYear = y; displayMonth = m
                },
                onDayClick = ::onDayClick,
            )
            val (nextYear, nextMon) = CalendarGrid.nextMonth(displayYear, displayMonth)
            CalendarMonth(
                year = nextYear,
                month = nextMon,
                startMillis = startMillis,
                endMillis = endMillis,
                showNavigation = false,
                onPrev = {},
                onNext = {},
                onDayClick = ::onDayClick,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = SheetHorizontalPadding,
                        end = SheetHorizontalPadding,
                        top = ButtonsTopPadding,
                        bottom = ButtonsBottomPadding,
                    ),
                horizontalArrangement = Arrangement.spacedBy(ButtonsSpacing, Alignment.End),
            ) {
                TextButton(onClick = onDismiss) {
                    Text(text = stringResource(R.string.analytics_cancel))
                }
                Button(
                    onClick = {
                        val s = startMillis; val e = endMillis
                        if (s != null && e != null) {
                            onApply(minOf(s, e).toUtcLocalDate(), maxOf(s, e).toUtcLocalDate())
                        }
                    },
                    enabled = startMillis != null && endMillis != null,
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
    startMillis: Long?,
    endMillis: Long?,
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
                            dayMillis = dayMillis,
                            startMillis = startMillis,
                            endMillis = endMillis,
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
    dayMillis: Long,
    startMillis: Long?,
    endMillis: Long?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val effectiveStart = if (startMillis != null && endMillis != null) minOf(startMillis, endMillis) else startMillis
    val effectiveEnd = if (startMillis != null && endMillis != null) maxOf(startMillis, endMillis) else endMillis

    val isStart = effectiveStart != null && dayMillis == effectiveStart
    val isEnd = effectiveEnd != null && dayMillis == effectiveEnd
    val hasRange = effectiveStart != null && effectiveEnd != null
    val isInRange = hasRange && dayMillis > effectiveStart!! && dayMillis < effectiveEnd!!
    val showRangeBg = hasRange && (isStart || isEnd || isInRange)

    val rangeFill = MaterialTheme.colorScheme.secondaryContainer
    val selectedFill = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .height(40.dp)
            .drawBehind {
                if (showRangeBg) {
                    val left = if (isStart) size.width / 2 else 0f
                    val right = if (isEnd) size.width / 2 else size.width
                    if (right > left) {
                        drawRect(
                            color = rangeFill,
                            topLeft = Offset(left, 0f),
                            size = Size(right - left, size.height),
                        )
                    }
                }
                if (isStart || isEnd) {
                    drawCircle(
                        color = selectedFill,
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
            color = if (isStart || isEnd) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DateField(text: String, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = FieldVerticalPadding),
            textAlign = TextAlign.Center,
        )
    }
}
