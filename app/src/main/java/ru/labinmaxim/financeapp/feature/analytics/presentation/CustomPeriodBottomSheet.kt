package ru.labinmaxim.financeapp.feature.analytics.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import ru.labinmaxim.financeapp.R

private val CustomPeriodHorizontalPadding = 24.dp
private val CustomPeriodTitleFontSize = 20.sp
private val CustomPeriodTitleBottomPadding = 16.dp
private val CustomPeriodFieldSpacing = 12.dp
private val CustomPeriodFieldVerticalPadding = 10.dp
private val CustomPeriodButtonsTopPadding = 32.dp
private val CustomPeriodButtonsBottomPadding = 32.dp
private val CustomPeriodButtonsSpacing = 12.dp

private val CalendarBackground = Color.White
private val CalendarSelectedDay = Color(0xFF6750A4)
private val CalendarRangeDay = Color(0xFFE7E3F2)
private val CalendarDayText = Color(0xFF1D1B20)
private val CalendarWeekdayText = Color(0xFF49454F)
private val CalendarBorderColor = Color(0xFFC4C7C5)

private val RU_MONTHS = listOf(
    "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
    "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
)
private val RU_WEEKDAYS = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

private fun utcMillis(year: Int, month0: Int, day: Int): Long {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    cal.clear()
    cal.set(year, month0, day)
    return cal.timeInMillis
}

private fun getDaysInMonth(year: Int, month: Int): Int {
    val cal = Calendar.getInstance()
    cal.set(year, month, 1)
    return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
}

// Returns 0 for Monday, 6 for Sunday
private fun firstDayOfWeekMon(year: Int, month: Int): Int {
    val cal = Calendar.getInstance()
    cal.set(year, month, 1)
    return (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
}

private fun prevMonth(year: Int, month: Int): Pair<Int, Int> =
    if (month == 0) year - 1 to 11 else year to month - 1

private fun nextMonth(year: Int, month: Int): Pair<Int, Int> =
    if (month == 11) year + 1 to 0 else year to month + 1

private fun formatChip(millis: Long?): String {
    if (millis == null) return ""
    val fmt = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
    fmt.timeZone = TimeZone.getTimeZone("UTC")
    return fmt.format(millis)
}

private fun formatRange(startMillis: Long, endMillis: Long): String {
    val fmt = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    fmt.timeZone = TimeZone.getTimeZone("UTC")
    return "${fmt.format(startMillis)} – ${fmt.format(endMillis)}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CustomPeriodBottomSheet(
    onApply: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var startMillis by remember { mutableStateOf<Long?>(utcMillis(2026, Calendar.JANUARY, 20)) }
    var endMillis by remember { mutableStateOf<Long?>(utcMillis(2026, Calendar.FEBRUARY, 5)) }
    var displayYear by remember { mutableIntStateOf(2026) }
    var displayMonth by remember { mutableIntStateOf(Calendar.JANUARY) }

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
        containerColor = CalendarBackground,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = stringResource(R.string.analytics_custom_period_title),
                fontSize = CustomPeriodTitleFontSize,
                fontWeight = FontWeight.Medium,
                color = CalendarDayText,
                modifier = Modifier.padding(
                    start = CustomPeriodHorizontalPadding,
                    end = CustomPeriodHorizontalPadding,
                    bottom = CustomPeriodTitleBottomPadding,
                ),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CustomPeriodHorizontalPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CustomPeriodFieldSpacing),
            ) {
                DateField(text = formatChip(startMillis), modifier = Modifier.weight(1f))
                Text("—", style = MaterialTheme.typography.bodyMedium, color = CalendarBorderColor)
                DateField(text = formatChip(endMillis), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            // First month with navigation arrows
            CalendarMonth(
                year = displayYear,
                month = displayMonth,
                startMillis = startMillis,
                endMillis = endMillis,
                showNavigation = true,
                onPrev = {
                    val (y, m) = prevMonth(displayYear, displayMonth)
                    displayYear = y; displayMonth = m
                },
                onNext = {
                    val (y, m) = nextMonth(displayYear, displayMonth)
                    displayYear = y; displayMonth = m
                },
                onDayClick = ::onDayClick,
            )
            // Second month without navigation
            val (nextYear, nextMon) = nextMonth(displayYear, displayMonth)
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
                        start = CustomPeriodHorizontalPadding,
                        end = CustomPeriodHorizontalPadding,
                        top = CustomPeriodButtonsTopPadding,
                        bottom = CustomPeriodButtonsBottomPadding,
                    ),
                horizontalArrangement = Arrangement.spacedBy(CustomPeriodButtonsSpacing, Alignment.End),
            ) {
                TextButton(onClick = onDismiss) {
                    Text(text = stringResource(R.string.analytics_cancel))
                }
                Button(
                    onClick = {
                        val s = startMillis; val e = endMillis
                        if (s != null && e != null) onApply(formatRange(s, e))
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
        // Month header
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
                        tint = CalendarDayText,
                    )
                }
                IconButton(onClick = onNext, modifier = Modifier.align(Alignment.CenterEnd)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = CalendarDayText,
                    )
                }
            }
            Text(
                text = "${RU_MONTHS[month]} $year",
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = CalendarDayText,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        // Weekday row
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
                    color = CalendarWeekdayText,
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        // Day grid
        val firstDow = firstDayOfWeekMon(year, month)
        val daysInMonth = getDaysInMonth(year, month)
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
                        CalendarDayCell(
                            day = day,
                            dayMillis = utcMillis(year, month, day),
                            startMillis = startMillis,
                            endMillis = endMillis,
                            onClick = { onDayClick(utcMillis(year, month, day)) },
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

    Box(
        modifier = modifier
            .height(40.dp)
            .drawBehind {
                if (showRangeBg) {
                    val left = if (isStart) size.width / 2 else 0f
                    val right = if (isEnd) size.width / 2 else size.width
                    if (right > left) {
                        drawRect(
                            color = CalendarRangeDay,
                            topLeft = Offset(left, 0f),
                            size = Size(right - left, size.height),
                        )
                    }
                }
                if (isStart || isEnd) {
                    drawCircle(
                        color = CalendarSelectedDay,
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
            color = if (isStart || isEnd) Color.White else CalendarDayText,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DateField(text: String, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = CalendarBackground,
        border = BorderStroke(1.dp, CalendarBorderColor),
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = CalendarDayText,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = CustomPeriodFieldVerticalPadding),
            textAlign = TextAlign.Center,
        )
    }
}