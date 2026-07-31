package ru.labinmaxim.financeapp.core.util

import java.util.Calendar
import java.util.TimeZone

/**
 * Pure calendar math shared by the custom month-grid pickers (analytics custom
 * period and the transaction date sheet). Kept out of the composables so the UI
 * stays declarative and this logic is unit-testable.
 */
object CalendarGrid {

    /** Epoch millis at UTC midnight for the given calendar date (month is 0-based). */
    fun utcMillis(year: Int, month0: Int, day: Int): Long {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.clear()
        cal.set(year, month0, day)
        return cal.timeInMillis
    }

    fun daysInMonth(year: Int, month0: Int): Int {
        val cal = Calendar.getInstance()
        cal.set(year, month0, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /** Weekday index of the 1st of the month, Monday-based: 0 = Mon, 6 = Sun. */
    fun firstDayOfWeekMon(year: Int, month0: Int): Int {
        val cal = Calendar.getInstance()
        cal.set(year, month0, 1)
        return (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
    }

    fun prevMonth(year: Int, month0: Int): Pair<Int, Int> =
        if (month0 == 0) year - 1 to 11 else year to month0 - 1

    fun nextMonth(year: Int, month0: Int): Pair<Int, Int> =
        if (month0 == 11) year + 1 to 0 else year to month0 + 1
}
