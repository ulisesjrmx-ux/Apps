package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class YmdDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
)

data class StreakBreakdown(
    val days: Int,
    val hours: Int,
    val minutes: Int,
    val seconds: Int
)

object DateUtils {

    private val spanishLocale = Locale("es", "ES")

    fun todayEpochDay(nowMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = nowMillis
        return ymdToEpochDay(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun ymdToEpochDay(year: Int, month: Int, day: Int): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        utc.clear()
        utc.set(year, month - 1, day, 0, 0, 0)
        return utc.timeInMillis / 86_400_000L
    }

    fun epochDayToYmd(epochDay: Long): YmdDate {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        utc.timeInMillis = epochDay * 86_400_000L
        return YmdDate(
            year = utc.get(Calendar.YEAR),
            month = utc.get(Calendar.MONTH) + 1,
            day = utc.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun daysInMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.clear()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month - 1)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /**
     * Returns 0 for Monday, 1 for Tuesday, ..., 6 for Sunday.
     */
    fun firstWeekdayOffsetMondayZero(year: Int, month: Int): Int {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.clear()
        cal.set(year, month - 1, 1)
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    fun monthTitleSpanish(year: Int, month: Int): String {
        val months = listOf(
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
        )
        val name = months.getOrElse(month - 1) { "" }
        return "$name $year"
    }

    fun formatYmdSpanish(epochDay: Long): String {
        val ymd = epochDayToYmd(epochDay)
        val cal = Calendar.getInstance()
        cal.set(ymd.year, ymd.month - 1, ymd.day, 12, 0, 0)
        val sdf = SimpleDateFormat("EEEE d 'de' MMMM", spanishLocale)
        return sdf.format(cal.time).replaceFirstChar { it.uppercaseChar() }
    }

    fun formatTimestamp(timestampMillis: Long): String {
        val sdf = SimpleDateFormat("dd MMM · HH:mm", spanishLocale)
        return sdf.format(Date(timestampMillis))
    }

    fun calculateStreakBreakdown(startTimestamp: Long, nowMillis: Long = System.currentTimeMillis()): StreakBreakdown {
        val elapsedSeconds = ((nowMillis - startTimestamp) / 1000L).coerceAtLeast(0L)
        val days = (elapsedSeconds / 86_400L).toInt()
        val hours = ((elapsedSeconds % 86_400L) / 3_600L).toInt()
        val minutes = ((elapsedSeconds % 3_600L) / 60L).toInt()
        val seconds = (elapsedSeconds % 60L).toInt()
        return StreakBreakdown(days = days, hours = hours, minutes = minutes, seconds = seconds)
    }
}
