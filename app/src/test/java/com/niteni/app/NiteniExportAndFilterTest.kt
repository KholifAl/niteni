package com.niteni.app

import com.niteni.app.data.local.entity.CategoryEntity
import com.niteni.app.data.local.entity.TransactionEntity
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.data.local.entity.TransactionWithCategory
import com.niteni.app.ui.viewmodel.DashboardPeriodMode
import com.niteni.app.ui.viewmodel.DashboardUiState
import com.niteni.app.util.DateMetricsCalculator
import com.niteni.app.util.ExportReportRequest
import com.niteni.app.util.TransactionReportExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.util.zip.ZipInputStream

class NiteniExportAndFilterTest {

    @Test
    fun dashboardUiState_defaultsToDailyMode() {
        val state = DashboardUiState()
        assertEquals(DashboardPeriodMode.DAILY, state.periodMode)
    }

    @Test
    fun buildExportFileBaseName_sanitizesSpecialCharacters() {
        assertEquals(
            "Niteni_Desember_2026",
            TransactionReportExporter.buildExportFileBaseName("Desember 2026")
        )
        assertEquals(
            "Niteni_Desember_2026_Belanja_Harian",
            TransactionReportExporter.buildExportFileBaseName("Desember 2026", "Belanja & Harian")
        )
    }

    @Test
    fun writeExcelXlsx_producesValidOoxmlArchiveWithEscapedContent() {
        val category = CategoryEntity(
            id = 1L,
            name = "Belanja & Dapur",
            type = TransactionType.EXPENSE,
            colorHex = "#FFE0D6",
            iconName = "bag"
        )
        val tx = TransactionWithCategory(
            transaction = TransactionEntity(
                id = 10L,
                title = "Beli <Sayur> & Buah",
                amount = 125_000L,
                type = TransactionType.EXPENSE,
                categoryId = 1L,
                dateMillis = DateMetricsCalculator.localDateToSafeMillis(LocalDate.of(2026, 12, 22)),
                note = "Promo \"Akhir Tahun\""
            ),
            category = category
        )

        val request = ExportReportRequest(
            title = "Laporan Bulanan",
            periodLabel = "Desember 2026",
            filterSubtitle = "Kategori Belanja & Dapur",
            fileBaseName = "Niteni_Desember_2026_Belanja",
            transactions = listOf(tx),
            totalIncome = 500_000L,
            totalExpense = 125_000L,
            netBalance = 375_000L
        )

        val output = ByteArrayOutputStream()
        TransactionReportExporter.writeExcelXlsx(request, output)

        val entries = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(output.toByteArray())).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                entries[entry.name] = zip.readBytes().toString(Charsets.UTF_8)
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        val expectedEntries = listOf(
            "[Content_Types].xml",
            "_rels/.rels",
            "xl/workbook.xml",
            "xl/_rels/workbook.xml.rels",
            "xl/styles.xml",
            "xl/worksheets/sheet1.xml"
        )
        expectedEntries.forEach { name ->
            assertTrue("Missing XLSX entry: $name", entries.containsKey(name))
        }

        val stylesXml = entries.getValue("xl/styles.xml")
        assertTrue(stylesXml.contains("""patternType="none""""))
        assertTrue(stylesXml.contains("""patternType="gray125""""))

        val sheetXml = entries.getValue("xl/worksheets/sheet1.xml")
        assertTrue(sheetXml.contains("Belanja &amp; Dapur"))
        assertTrue(sheetXml.contains("Beli &lt;Sayur&gt; &amp; Buah"))
        assertTrue(sheetXml.contains("Promo &quot;Akhir Tahun&quot;"))
        assertTrue(sheetXml.contains("<v>125000</v>"))
        assertTrue(sheetXml.contains("<v>500000</v>"))
        assertTrue(sheetXml.contains("<v>375000</v>"))
    }
}
