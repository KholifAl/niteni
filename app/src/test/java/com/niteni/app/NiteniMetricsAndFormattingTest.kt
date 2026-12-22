package com.niteni.app

import androidx.compose.ui.text.AnnotatedString
import com.niteni.app.util.CurrencyFormatter
import com.niteni.app.util.DateMetricsCalculator
import com.niteni.app.util.RupiahVisualTransformation
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class NiteniMetricsAndFormattingTest {

    @Test
    fun dailyDivisor_activeMonth_usesElapsedDayOfMonth() {
        val today = LocalDate.of(2026, 12, 16)
        val info = DateMetricsCalculator.calculateDailyDivisor(
            selectedMonth = YearMonth.of(2026, 12),
            today = today
        )
        assertEquals(16, info.divisorDays)
        assertEquals("Dihitung dari 16 hari berjalan", info.label)
        assertEquals(10_000L, DateMetricsCalculator.dailyAverage(160_000L, info.divisorDays))
    }

    @Test
    fun dailyDivisor_pastMonths_useFullMonthLength() {
        val today = LocalDate.of(2026, 12, 16)

        val novInfo = DateMetricsCalculator.calculateDailyDivisor(
            selectedMonth = YearMonth.of(2026, 11),
            today = today
        )
        assertEquals(30, novInfo.divisorDays)
        assertEquals("Dihitung dari 30 hari penuh", novInfo.label)

        val octInfo = DateMetricsCalculator.calculateDailyDivisor(
            selectedMonth = YearMonth.of(2026, 10),
            today = today
        )
        assertEquals(31, octInfo.divisorDays)

        val leapFebInfo = DateMetricsCalculator.calculateDailyDivisor(
            selectedMonth = YearMonth.of(2024, 2),
            today = today
        )
        assertEquals(29, leapFebInfo.divisorDays)
    }

    @Test
    fun formatRupiah_formatsIndonesianThousandsCorrectly() {
        assertEquals("Rp 0", CurrencyFormatter.formatRupiah(0L))
        assertEquals("Rp 500", CurrencyFormatter.formatRupiah(500L))
        assertEquals("Rp 15.000", CurrencyFormatter.formatRupiah(15_000L))
        assertEquals("Rp 7.500.000", CurrencyFormatter.formatRupiah(7_500_000L))
        assertEquals("-Rp 22.000", CurrencyFormatter.formatRupiah(-22_000L))
        assertEquals("+Rp 1.850.000", CurrencyFormatter.formatRupiah(1_850_000L, showPlusForPositive = true))
    }

    @Test
    fun rupiahVisualTransformation_formatsAndMapsOffsetsSafely() {
        val transformation = RupiahVisualTransformation()
        val raw = "1500000"
        val transformed = transformation.filter(AnnotatedString(raw))

        assertEquals("1.500.000", transformed.text.text)

        // Verify every original offset maps within bounds and round-trips cleanly
        for (i in 0..raw.length) {
            val mapped = transformed.offsetMapping.originalToTransformed(i)
            assert(mapped in 0..transformed.text.length)
            val back = transformed.offsetMapping.transformedToOriginal(mapped)
            assertEquals(i, back)
        }
    }

    @Test
    fun dayDateRangeMillis_spansExactlyOneDay() {
        val date = LocalDate.of(2026, 12, 22)
        val (start, endExclusive) = DateMetricsCalculator.dayDateRangeMillis(date)
        assertEquals(24L * 60L * 60L * 1000L, endExclusive - start)
    }
}
