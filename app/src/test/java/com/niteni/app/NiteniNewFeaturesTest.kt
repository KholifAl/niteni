package com.niteni.app

import com.niteni.app.data.local.entity.CategoryEntity
import com.niteni.app.data.local.entity.TransactionEntity
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.data.local.entity.TransactionWithCategory
import com.niteni.app.util.BackupCategoryRecord
import com.niteni.app.util.BackupTransactionRecord
import com.niteni.app.util.CurrencyFormatter
import com.niteni.app.util.DateMetricsCalculator
import com.niteni.app.util.NiteniBackupManager
import com.niteni.app.util.NiteniBackupPayload
import com.niteni.app.util.TransactionSearchMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class NiteniNewFeaturesTest {

    @Test
    fun formatRupiahMasked_hidesAmountWhenPrivacyEnabled() {
        assertEquals(CurrencyFormatter.MASKED_RUPIAH, CurrencyFormatter.formatRupiahMasked(250_000L, isHidden = true))
        assertEquals(CurrencyFormatter.MASKED_RUPIAH, CurrencyFormatter.formatRupiahMasked(-50_000L, isHidden = true))
        assertEquals("Rp 250.000", CurrencyFormatter.formatRupiahMasked(250_000L, isHidden = false))
        assertEquals("+Rp 250.000", CurrencyFormatter.formatRupiahMasked(250_000L, isHidden = false, showPlusForPositive = true))
    }

    @Test
    fun weekDateRangeMillis_spansExactlySevenDaysFromMonday() {
        val zone = ZoneOffset.UTC
        val tuesday = LocalDate.of(2026, 12, 22)
        val (start, end) = DateMetricsCalculator.weekDateRangeMillis(tuesday, zone)

        val expectedStart = LocalDate.of(2026, 12, 21).atStartOfDay(zone).toInstant().toEpochMilli()
        val expectedEnd = LocalDate.of(2026, 12, 28).atStartOfDay(zone).toInstant().toEpochMilli()
        assertEquals(expectedStart, start)
        assertEquals(expectedEnd, end)

        val sunday = LocalDate.of(2026, 12, 27)
        val (sunStart, sunEnd) = DateMetricsCalculator.weekDateRangeMillis(sunday, zone)
        assertEquals(expectedStart, sunStart)
        assertEquals(expectedEnd, sunEnd)
    }

    @Test
    fun transactionSearchMatcher_matchesTitleNoteCategoryAndAmount() {
        val item = TransactionWithCategory(
            transaction = TransactionEntity(
                id = 1L,
                title = "Kopi Susu Gula Aren",
                amount = 22_000L,
                type = TransactionType.EXPENSE,
                categoryId = 2L,
                dateMillis = DateMetricsCalculator.localDateToSafeMillis(LocalDate.of(2026, 12, 22)),
                note = "Kedai dekat stasiun"
            ),
            category = CategoryEntity(
                id = 2L,
                name = "Jajan Sore",
                type = TransactionType.EXPENSE,
                colorHex = "#FFF0C2",
                iconName = "coffee"
            )
        )

        assertTrue(TransactionSearchMatcher.matches(item, ""))
        assertTrue(TransactionSearchMatcher.matches(item, "kopi"))
        assertTrue(TransactionSearchMatcher.matches(item, "stasiun"))
        assertTrue(TransactionSearchMatcher.matches(item, "jajan"))
        assertTrue(TransactionSearchMatcher.matches(item, "22000"))
        assertTrue(TransactionSearchMatcher.matches(item, "22.000"))
        assertFalse(TransactionSearchMatcher.matches(item, "bensin"))
    }

    @Test
    fun backupManager_roundTripsPayloadWithSpecialCharacters() {
        val payload = NiteniBackupPayload(
            schemaVersion = 1,
            exportedAtMillis = 1_766_403_600_000L,
            userName = "Budi \"Niteni\"",
            categories = listOf(
                BackupCategoryRecord(
                    id = 1L,
                    name = "Makan & Minum",
                    type = TransactionType.EXPENSE,
                    colorHex = "#FFE0D6",
                    iconName = "utensils"
                ),
                BackupCategoryRecord(
                    id = 2L,
                    name = "Gaji",
                    type = TransactionType.INCOME,
                    colorHex = "#DCFCE7",
                    iconName = "wallet"
                )
            ),
            transactions = listOf(
                BackupTransactionRecord(
                    id = 10L,
                    title = "Nasi Goreng \"Spesial\" \\ Pedas",
                    amount = 28_000L,
                    type = TransactionType.EXPENSE,
                    categoryId = 1L,
                    dateMillis = 1_766_380_000_000L,
                    note = "Baris 1\nBaris 2"
                ),
                BackupTransactionRecord(
                    id = 11L,
                    title = "Bonus proyek",
                    amount = 500_000L,
                    type = TransactionType.INCOME,
                    categoryId = null,
                    dateMillis = 1_766_390_000_000L,
                    note = ""
                )
            )
        )

        val json = NiteniBackupManager.encodeToJson(payload)
        val decoded = NiteniBackupManager.decodeFromJson(json).getOrThrow()

        assertEquals(payload.schemaVersion, decoded.schemaVersion)
        assertEquals(payload.exportedAtMillis, decoded.exportedAtMillis)
        assertEquals(payload.userName, decoded.userName)
        assertEquals(2, decoded.categories.size)
        assertEquals("Makan & Minum", decoded.categories[0].name)
        assertEquals(2, decoded.transactions.size)
        assertEquals("Nasi Goreng \"Spesial\" \\ Pedas", decoded.transactions[0].title)
        assertEquals("Baris 1\nBaris 2", decoded.transactions[0].note)
        assertEquals(1L, decoded.transactions[0].categoryId)
        assertNull(decoded.transactions[1].categoryId)
    }

    @Test
    fun backupManager_rejectsInvalidOrIncompleteJson() {
        assertTrue(NiteniBackupManager.decodeFromJson("").isFailure)
        assertTrue(NiteniBackupManager.decodeFromJson("{not valid json").isFailure)
        assertTrue(NiteniBackupManager.decodeFromJson("""{"app":"Niteni"}""").isFailure)
    }
}
