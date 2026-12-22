package com.niteni.app.util

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

data class DailyDivisorInfo(
    val divisorDays: Int,
    val label: String
)

object DateMetricsCalculator {

    private val monthNamesFull = arrayOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    private val monthNamesShort = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    fun calculateDailyDivisor(
        selectedMonth: YearMonth,
        today: LocalDate = LocalDate.now()
    ): DailyDivisorInfo {
        val currentMonth = YearMonth.from(today)
        return when {
            selectedMonth == currentMonth -> {
                val daysElapsed = today.dayOfMonth.coerceAtLeast(1)
                DailyDivisorInfo(
                    divisorDays = daysElapsed,
                    label = "Dihitung dari $daysElapsed hari berjalan"
                )
            }
            selectedMonth.isBefore(currentMonth) -> {
                val totalDays = selectedMonth.lengthOfMonth()
                DailyDivisorInfo(
                    divisorDays = totalDays,
                    label = "Dihitung dari $totalDays hari penuh"
                )
            }
            else -> {
                val totalDays = selectedMonth.lengthOfMonth()
                DailyDivisorInfo(
                    divisorDays = totalDays,
                    label = "Bulan mendatang ($totalDays hari)"
                )
            }
        }
    }

    fun dailyAverage(total: Long, divisorDays: Int): Long {
        if (divisorDays <= 0 || total == 0L) return 0L
        return total / divisorDays
    }

    fun monthDateRangeMillis(
        month: YearMonth,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Pair<Long, Long> {
        val start = month.atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        val endExclusive = month.plusMonths(1).atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        return start to endExclusive
    }

    fun dayDateRangeMillis(
        date: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Pair<Long, Long> {
        val start = date.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val endExclusive = date.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        return start to endExclusive
    }

    fun weekDateRangeMillis(
        selectedDate: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Pair<Long, Long> {
        val weekStart = selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val start = weekStart.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val endExclusive = weekStart.plusDays(7).atStartOfDay(zoneId).toInstant().toEpochMilli()
        return start to endExclusive
    }

    fun localDateToSafeMillis(
        date: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        return date.atTime(12, 0).atZone(zoneId).toInstant().toEpochMilli()
    }

    fun millisToLocalDate(
        millis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): LocalDate {
        return Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate()
    }

    fun utcPickerMillisToLocalDate(utcMillis: Long): LocalDate {
        return Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()
    }

    fun localDateToUtcPickerMillis(date: LocalDate): Long {
        return date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    fun formatMonthYearId(month: YearMonth): String {
        val monthName = monthNamesFull[month.monthValue - 1]
        return "$monthName ${month.year}"
    }

    fun formatDateHeaderId(
        date: LocalDate,
        today: LocalDate = LocalDate.now()
    ): String {
        return when (date) {
            today -> "Hari Ini"
            today.minusDays(1) -> "Kemarin"
            else -> {
                val shortMonth = monthNamesShort[date.monthValue - 1]
                if (date.year == today.year) {
                    "${date.dayOfMonth} $shortMonth"
                } else {
                    "${date.dayOfMonth} $shortMonth ${date.year}"
                }
            }
        }
    }

    fun formatFullDateId(
        date: LocalDate,
        today: LocalDate = LocalDate.now()
    ): String {
        val shortMonth = monthNamesShort[date.monthValue - 1]
        val base = "${date.dayOfMonth} $shortMonth ${date.year}"
        return when (date) {
            today -> "Hari Ini, $base"
            today.minusDays(1) -> "Kemarin, $base"
            else -> base
        }
    }

    fun formatBackupTimestampId(
        millis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        val zoned = Instant.ofEpochMilli(millis).atZone(zoneId)
        val shortMonth = monthNamesShort[zoned.monthValue - 1]
        val timeText = zoned.format(DateTimeFormatter.ofPattern("HH:mm"))
        return "${zoned.dayOfMonth} $shortMonth ${zoned.year}, $timeText"
    }
}
