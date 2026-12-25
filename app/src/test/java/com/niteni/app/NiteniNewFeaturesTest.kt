package com.niteni.app

import com.niteni.app.data.local.entity.CategoryEntity
import com.niteni.app.data.local.entity.TransactionEntity
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.data.local.entity.TransactionWithCategory
import com.niteni.app.data.local.NiteniDatabaseSeeder
import com.niteni.app.data.preferences.UserPreferences
import com.niteni.app.ui.theme.NiteniSansFamily
import com.niteni.app.ui.theme.PlusJakartaSansFamily
import com.niteni.app.util.BackupCategoryRecord
import com.niteni.app.util.BackupTransactionRecord
import com.niteni.app.util.CurrencyFormatter
import com.niteni.app.util.DateMetricsCalculator
import com.niteni.app.util.GoogleDriveBackupClient
import com.niteni.app.util.NiteniBackupManager
import com.niteni.app.util.NiteniBackupPayload
import com.niteni.app.util.TransactionSearchMatcher
import com.niteni.app.util.UserInitialsFormatter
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

    @Test
    fun driveClient_parsesAccountInfoJson() {
        val valid = """{"user":{"emailAddress":"budi@gmail.com","displayName":"Budi Santoso"}}"""
        val info = GoogleDriveBackupClient.parseAccountInfoJson(valid)
        assertEquals("budi@gmail.com", info?.email)
        assertEquals("Budi Santoso", info?.displayName)

        assertNull(GoogleDriveBackupClient.parseAccountInfoJson("""{"user":{}}"""))
        assertNull(GoogleDriveBackupClient.parseAccountInfoJson("not json"))
    }

    @Test
    fun driveClient_parsesAndSortsBackupFilesListJson() {
        val json = """
            {
              "files": [
                {
                  "id": "old_1",
                  "name": "Niteni_Backup_20261201_0800.json",
                  "modifiedTime": "2026-12-01T08:00:00Z",
                  "size": "1536"
                },
                {
                  "id": "ignore_txt",
                  "name": "catatan.txt",
                  "modifiedTime": "2026-12-23T01:00:00Z",
                  "size": 120
                },
                {
                  "id": "new_2",
                  "name": "Niteni_Backup_20261222_1930.json",
                  "modifiedTime": "2026-12-22T19:30:00Z",
                  "size": 2048
                }
              ]
            }
        """.trimIndent()

        val files = GoogleDriveBackupClient.parseBackupFilesListJson(json)
        assertEquals(2, files.size)
        assertEquals("new_2", files[0].id)
        assertEquals(2048L, files[0].sizeBytes)
        assertEquals("old_1", files[1].id)
        assertEquals(1536L, files[1].sizeBytes)
    }

    @Test
    fun driveClient_formatsFileSize() {
        assertEquals("", GoogleDriveBackupClient.formatFileSize(null))
        assertEquals("512 B", GoogleDriveBackupClient.formatFileSize(512L))
        assertEquals("1.5 KB", GoogleDriveBackupClient.formatFileSize(1536L))
    }

    @Test
    fun userPreferences_defaultsKeepQuickActionsOffAndDriveDisconnected() {
        val prefs = UserPreferences()
        assertFalse(prefs.showQuickActions)
        assertFalse(prefs.hasCompletedOnboarding)
        assertEquals("", prefs.userName)
        assertNull(prefs.profilePhotoPath)
        assertNull(prefs.connectedDriveEmail)
        assertNull(prefs.connectedDriveName)
    }

    @Test
    fun userInitialsFormatter_extractsUppercaseInitialsSafely() {
        assertEquals("N", UserInitialsFormatter.fromName(""))
        assertEquals("N", UserInitialsFormatter.fromName("   "))
        assertEquals("B", UserInitialsFormatter.fromName("Budi"))
        assertEquals("BS", UserInitialsFormatter.fromName("budi santoso"))
        assertEquals("SN", UserInitialsFormatter.fromName("  Siti   Nur  Haliza  "))
        assertEquals("A", UserInitialsFormatter.fromName("@andi"))
    }

    @Test
    fun databaseSeeder_hasNoDefaultTemplateCategories() {
        assertTrue(NiteniDatabaseSeeder.defaultCategories().isEmpty())
    }

    @Test
    fun typography_usesPlusJakartaSansFamily() {
        assertEquals(PlusJakartaSansFamily, NiteniSansFamily)
    }
}
