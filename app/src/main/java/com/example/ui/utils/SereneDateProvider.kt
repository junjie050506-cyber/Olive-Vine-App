package com.example.ui.utils

import com.example.ui.WeekDayItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class CalendarMonthMeta(
    val yearMonth: String,
    val label: String,
    val daysInMonth: Int,
    val startWeekdayOffset: Int, // 0 = Monday .. 6 = Sunday
)

data class TrailingStreakDayMeta(
    val dayLetter: String,
    val dayNumber: String,
    val dateKey: String,
    val shortDateLabel: String,
    val isToday: Boolean,
)

/**
 * Thread-safe, API 24+ dynamic calendar helper anchored to Malaysia Standard Time
 * (Asia/Kuala_Lumpur, UTC+8) so dates and times stay accurate even on UTC/US emulators.
 */
object SereneDateProvider {

    val APP_TIME_ZONE: TimeZone = TimeZone.getTimeZone("Asia/Kuala_Lumpur")

    private fun nowCalendar(): Calendar = Calendar.getInstance(APP_TIME_ZONE)

    private fun startOfDay(offsetDays: Int = 0): Calendar = nowCalendar().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (offsetDays != 0) {
            add(Calendar.DAY_OF_YEAR, offsetDays)
        }
    }

    private fun formatter(pattern: String): SimpleDateFormat =
        SimpleDateFormat(pattern, Locale.US).apply {
            timeZone = APP_TIME_ZONE
        }

    private fun formatDate(pattern: String, date: Date): String =
        formatter(pattern).format(date)

    fun todayDateKey(): String = formatDate("yyyy-MM-dd", startOfDay().time)

    fun dateKeyOffset(offsetDays: Int): String = formatDate("yyyy-MM-dd", startOfDay(offsetDays).time)

    fun displayDateOffset(offsetDays: Int): String = formatDate("MMM d", startOfDay(offsetDays).time)

    fun fullDateLabelOffset(offsetDays: Int): String = formatDate("EEEE, MMM d, yyyy", startOfDay(offsetDays).time)

    fun todayFullDateLabel(): String = fullDateLabelOffset(0)

    fun todayYearMonth(): String = formatDate("yyyy-MM", startOfDay().time)

    fun todayDayOfMonth(): Int = startOfDay().get(Calendar.DAY_OF_MONTH)

    fun currentYear(): Int = startOfDay().get(Calendar.YEAR)

    fun currentTimeLabel(): String = formatDate("hh:mm a", Date())

    fun currentChatTimeLabel(): String = formatDate("HH:mm", Date())

    fun pausePrefKey(dateKey: String): String = "serene_today_pause_$dateKey"

    fun todayPausePrefKey(): String = pausePrefKey(todayDateKey())

    /**
     * 7-day interactive week strip spanning yesterday through +5 days so today sits in
     * position index 1, matching the familiar editorial layout while always staying live.
     */
    fun currentWeekDays(): List<WeekDayItem> {
        return (-1..5).map { offset ->
            val cal = startOfDay(offset)
            val date = cal.time
            val dayLetter = formatDate("EEEEE", date).uppercase(Locale.US).take(1)
            WeekDayItem(
                dayLetter = dayLetter,
                dayNumber = cal.get(Calendar.DAY_OF_MONTH).toString(),
                dateKey = formatDate("yyyy-MM-dd", date),
                displayDate = formatDate("MMM d", date),
                fullDateLabel = formatDate("EEEE, MMM d, yyyy", date),
            )
        }
    }

    /**
     * Trailing 7-day mindfulness streak window ending on today in Malaysia time.
     */
    fun trailing7Days(): List<TrailingStreakDayMeta> {
        return (-6..0).map { offset ->
            val cal = startOfDay(offset)
            val date = cal.time
            val dayLetter = formatDate("EEEEE", date).uppercase(Locale.US).take(1)
            TrailingStreakDayMeta(
                dayLetter = dayLetter,
                dayNumber = cal.get(Calendar.DAY_OF_MONTH).toString(),
                dateKey = formatDate("yyyy-MM-dd", date),
                shortDateLabel = formatDate("EEE, MMM d", date),
                isToday = offset == 0,
            )
        }
    }

    /**
     * Dynamic 3-month Social Wellbeing window: previous month, current month, and next month.
     */
    fun surroundingMonths(): List<CalendarMonthMeta> {
        return (-1..1).map { monthOffset ->
            val cal = nowCalendar().apply {
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.MONTH, monthOffset)
            }
            val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val dow = cal.get(Calendar.DAY_OF_WEEK)
            val mondayBasedOffset = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
            CalendarMonthMeta(
                yearMonth = formatDate("yyyy-MM", cal.time),
                label = formatDate("MMMM yyyy", cal.time),
                daysInMonth = daysInMonth,
                startWeekdayOffset = mondayBasedOffset,
            )
        }
    }

    fun yearMonthOffset(monthOffset: Int): String {
        val cal = nowCalendar().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
        return formatDate("yyyy-MM", cal.time)
    }

    /**
     * Parses full date labels like "Friday, Dec 18, 2026" or "yyyy-MM-dd" into canonical "yyyy-MM-dd".
     */
    fun parseDateLabelToKey(dateLabel: String): String? {
        val trimmed = dateLabel.trim()
        if (Regex("\\d{4}-\\d{2}-\\d{2}").matches(trimmed)) {
            return trimmed
        }
        val patterns = listOf("EEEE, MMM d, yyyy", "EEE, MMM d, yyyy", "MMM d, yyyy")
        for (pattern in patterns) {
            val parsed = runCatching {
                formatter(pattern).apply { isLenient = false }.parse(trimmed)
            }.getOrNull()
            if (parsed != null) {
                return formatDate("yyyy-MM-dd", parsed)
            }
        }
        return null
    }
}
