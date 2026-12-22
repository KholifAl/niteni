package com.niteni.app.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.data.local.entity.TransactionWithCategory
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

enum class ExportFormat(
    val extension: String,
    val mimeType: String,
    val label: String
) {
    PDF(
        extension = "pdf",
        mimeType = "application/pdf",
        label = "PDF"
    ),
    EXCEL(
        extension = "xlsx",
        mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        label = "Excel (.xlsx)"
    )
}

data class ExportReportRequest(
    val title: String,
    val periodLabel: String,
    val filterSubtitle: String? = null,
    val fileBaseName: String,
    val transactions: List<TransactionWithCategory>,
    val totalIncome: Long,
    val totalExpense: Long,
    val netBalance: Long
)

object TransactionReportExporter {

    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    fun buildExportFileBaseName(
        periodLabel: String,
        filterName: String? = null
    ): String {
        val raw = buildString {
            append("Niteni_")
            append(periodLabel)
            if (!filterName.isNullOrBlank()) {
                append("_")
                append(filterName)
            }
        }
        return raw
            .replace(Regex("[^A-Za-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "Niteni_Laporan" }
    }

    fun writeReport(
        request: ExportReportRequest,
        format: ExportFormat,
        outputStream: OutputStream
    ) {
        when (format) {
            ExportFormat.PDF -> writePdf(request, outputStream)
            ExportFormat.EXCEL -> writeExcelXlsx(request, outputStream)
        }
    }

    fun writeToCacheForSharing(
        context: Context,
        request: ExportReportRequest,
        format: ExportFormat
    ): Uri {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val targetFile = File(exportDir, "${request.fileBaseName}.${format.extension}")
        FileOutputStream(targetFile).use { stream ->
            writeReport(request, format, stream)
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            targetFile
        )
    }

    fun writeExcelXlsx(
        request: ExportReportRequest,
        outputStream: OutputStream
    ) {
        val sheetXml = buildWorksheetXml(request)
        ZipOutputStream(outputStream).use { zip ->
            writeZipEntry(zip, "[Content_Types].xml", CONTENT_TYPES_XML)
            writeZipEntry(zip, "_rels/.rels", ROOT_RELS_XML)
            writeZipEntry(zip, "xl/workbook.xml", WORKBOOK_XML)
            writeZipEntry(zip, "xl/_rels/workbook.xml.rels", WORKBOOK_RELS_XML)
            writeZipEntry(zip, "xl/styles.xml", STYLES_XML)
            writeZipEntry(zip, "xl/worksheets/sheet1.xml", sheetXml)
        }
    }

    fun writePdf(
        request: ExportReportRequest,
        outputStream: OutputStream
    ) {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 36f
        val contentWidth = pageWidth - (margin * 2f)
        val footerY = pageHeight - 28f
        val maxContentY = pageHeight - 54f

        val inkColor = Color.parseColor("#161618")
        val secondaryColor = Color.parseColor("#5C5954")
        val mutedColor = Color.parseColor("#8E8A84")
        val borderColor = Color.parseColor("#E7E2D9")
        val canvasColor = Color.parseColor("#FAF9F6")
        val incomeColor = Color.parseColor("#0F9D68")
        val expenseColor = Color.parseColor("#E5484D")

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = 20f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryColor
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val summaryValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val tableHeaderTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rowTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val rowMutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryColor
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val rowAmountPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = borderColor
            strokeWidth = 1f
        }

        val colDateX = margin + 8f
        val colCategoryX = margin + 78f
        val colTitleX = margin + 172f
        val colAmountRightX = pageWidth - margin - 8f
        val colDateWidth = 64f
        val colCategoryWidth = 88f
        val colTitleWidth = (colAmountRightX - colTitleX) - 96f

        fun drawTableHeader(canvas: Canvas, y: Float): Float {
            val headerRect = RectF(margin, y, pageWidth - margin, y + 24f)
            fillPaint.color = inkColor
            canvas.drawRoundRect(headerRect, 6f, 6f, fillPaint)
            val textY = y + 15.5f
            canvas.drawText("Tanggal", colDateX, textY, tableHeaderTextPaint)
            canvas.drawText("Kategori", colCategoryX, textY, tableHeaderTextPaint)
            canvas.drawText("Transaksi", colTitleX, textY, tableHeaderTextPaint)
            val rightHeaderPaint = Paint(tableHeaderTextPaint).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText("Nominal", colAmountRightX, textY, rightHeaderPaint)
            return y + 28f
        }

        fun drawFooter(canvas: Canvas, pageNumber: Int) {
            canvas.drawLine(margin, footerY - 12f, pageWidth - margin, footerY - 12f, strokePaint)
            canvas.drawText("Dibuat dengan Niteni · ${LocalDate.now().format(dateFormatter)}", margin, footerY, labelPaint)
            val rightLabel = Paint(labelPaint).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText("Halaman $pageNumber", pageWidth - margin, footerY, rightLabel)
        }

        val document = PdfDocument()
        try {
            var pageNumber = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            var canvas = page.canvas
            var y = margin + 16f

            // Page 1 Header
            canvas.drawText("Niteni", margin, y, titlePaint)
            y += 16f
            val periodText = buildString {
                append(request.title)
                append(" · ")
                append(request.periodLabel)
                if (!request.filterSubtitle.isNullOrBlank()) {
                    append(" (")
                    append(request.filterSubtitle)
                    append(")")
                }
            }
            canvas.drawText(ellipsizeText(periodText, subtitlePaint, contentWidth), margin, y, subtitlePaint)
            y += 16f

            // Summary Card
            val summaryRect = RectF(margin, y, pageWidth - margin, y + 60f)
            fillPaint.color = canvasColor
            canvas.drawRoundRect(summaryRect, 10f, 10f, fillPaint)
            canvas.drawRoundRect(summaryRect, 10f, 10f, strokePaint)

            val colWidth = contentWidth / 3f
            val summaryLabelY = y + 22f
            val summaryValueY = y + 42f

            canvas.drawText("Saldo Bersih", margin + 14f, summaryLabelY, labelPaint)
            summaryValuePaint.color = if (request.netBalance < 0L) expenseColor else inkColor
            canvas.drawText(
                ellipsizeText(CurrencyFormatter.formatRupiah(request.netBalance), summaryValuePaint, colWidth - 20f),
                margin + 14f,
                summaryValueY,
                summaryValuePaint
            )

            canvas.drawText("Pemasukan", margin + colWidth + 14f, summaryLabelY, labelPaint)
            summaryValuePaint.color = incomeColor
            canvas.drawText(
                ellipsizeText(CurrencyFormatter.formatRupiah(request.totalIncome), summaryValuePaint, colWidth - 20f),
                margin + colWidth + 14f,
                summaryValueY,
                summaryValuePaint
            )

            canvas.drawText("Pengeluaran", margin + (colWidth * 2f) + 14f, summaryLabelY, labelPaint)
            summaryValuePaint.color = expenseColor
            canvas.drawText(
                ellipsizeText(CurrencyFormatter.formatRupiah(request.totalExpense), summaryValuePaint, colWidth - 20f),
                margin + (colWidth * 2f) + 14f,
                summaryValueY,
                summaryValuePaint
            )

            y += 76f
            y = drawTableHeader(canvas, y)

            val rowHeight = 24f
            request.transactions.forEachIndexed { index, item ->
                if (y + rowHeight > maxContentY) {
                    drawFooter(canvas, pageNumber)
                    document.finishPage(page)

                    pageNumber++
                    page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                    canvas = page.canvas
                    y = margin + 12f
                    canvas.drawText("Niteni · ${request.periodLabel}", margin, y, subtitlePaint)
                    y += 14f
                    y = drawTableHeader(canvas, y)
                }

                if (index % 2 == 1) {
                    fillPaint.color = canvasColor
                    canvas.drawRect(margin, y, pageWidth - margin, y + rowHeight, fillPaint)
                }

                val tx = item.transaction
                val dateStr = DateMetricsCalculator.millisToLocalDate(tx.dateMillis).format(dateFormatter)
                val categoryName = item.category?.name ?: "Tanpa Kategori"
                val titleDisplay = if (tx.note.isNotBlank()) "${tx.title} (${tx.note})" else tx.title
                val isExpense = tx.type == TransactionType.EXPENSE
                val amountStr = if (isExpense) {
                    "-${CurrencyFormatter.formatRupiah(tx.amount)}"
                } else {
                    CurrencyFormatter.formatRupiah(tx.amount, showPlusForPositive = true)
                }

                val baselineY = y + 15.5f
                canvas.drawText(ellipsizeText(dateStr, rowMutedPaint, colDateWidth), colDateX, baselineY, rowMutedPaint)
                canvas.drawText(ellipsizeText(categoryName, rowMutedPaint, colCategoryWidth), colCategoryX, baselineY, rowMutedPaint)
                canvas.drawText(ellipsizeText(titleDisplay, rowTextPaint, colTitleWidth), colTitleX, baselineY, rowTextPaint)

                rowAmountPaint.color = if (isExpense) expenseColor else incomeColor
                canvas.drawText(amountStr, colAmountRightX, baselineY, rowAmountPaint)

                y += rowHeight
                canvas.drawLine(margin, y, pageWidth - margin, y, strokePaint)
            }

            drawFooter(canvas, pageNumber)
            document.finishPage(page)
            document.writeTo(outputStream)
        } finally {
            document.close()
        }
    }

    private fun ellipsizeText(text: String, paint: Paint, maxWidth: Float): String {
        if (maxWidth <= 0f || paint.measureText(text) <= maxWidth) return text
        val ellipsis = "…"
        val ellipsisWidth = paint.measureText(ellipsis)
        val count = paint.breakText(text, true, (maxWidth - ellipsisWidth).coerceAtLeast(0f), null)
        return if (count <= 0) ellipsis else text.substring(0, count) + ellipsis
    }

    private fun buildWorksheetXml(request: ExportReportRequest): String {
        val sb = StringBuilder(4096)
        val lastRow = (7 + request.transactions.size).coerceAtLeast(7)

        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
        sb.append("""<dimension ref="A1:G$lastRow"/>""")
        sb.append("""<cols>""")
        sb.append("""<col min="1" max="1" width="6" customWidth="1"/>""")
        sb.append("""<col min="2" max="2" width="14" customWidth="1"/>""")
        sb.append("""<col min="3" max="3" width="20" customWidth="1"/>""")
        sb.append("""<col min="4" max="4" width="30" customWidth="1"/>""")
        sb.append("""<col min="5" max="5" width="15" customWidth="1"/>""")
        sb.append("""<col min="6" max="6" width="18" customWidth="1"/>""")
        sb.append("""<col min="7" max="7" width="28" customWidth="1"/>""")
        sb.append("""</cols>""")
        sb.append("""<sheetData>""")

        // Row 1: Title
        sb.append("""<row r="1">""")
        appendStringCell(sb, "A1", "Laporan Keuangan Niteni", styleIndex = 1)
        sb.append("""</row>""")

        // Row 2: Period + optional filter
        val periodDetail = buildString {
            append("Periode: ")
            append(request.periodLabel)
            if (!request.filterSubtitle.isNullOrBlank()) {
                append(" · ")
                append(request.filterSubtitle)
            }
        }
        sb.append("""<row r="2">""")
        appendStringCell(sb, "A2", periodDetail, styleIndex = 0)
        sb.append("""</row>""")

        // Rows 3-5: Summary
        sb.append("""<row r="3">""")
        appendStringCell(sb, "A3", "Total Pemasukan", styleIndex = 7)
        appendNumberCell(sb, "B3", request.totalIncome, styleIndex = 6)
        sb.append("""</row>""")

        sb.append("""<row r="4">""")
        appendStringCell(sb, "A4", "Total Pengeluaran", styleIndex = 7)
        appendNumberCell(sb, "B4", request.totalExpense, styleIndex = 5)
        sb.append("""</row>""")

        sb.append("""<row r="5">""")
        appendStringCell(sb, "A5", "Saldo Bersih", styleIndex = 7)
        appendNumberCell(sb, "B5", request.netBalance, styleIndex = 8)
        sb.append("""</row>""")

        // Row 7: Table Header
        sb.append("""<row r="7">""")
        appendStringCell(sb, "A7", "No", styleIndex = 2)
        appendStringCell(sb, "B7", "Tanggal", styleIndex = 2)
        appendStringCell(sb, "C7", "Kategori", styleIndex = 2)
        appendStringCell(sb, "D7", "Transaksi", styleIndex = 2)
        appendStringCell(sb, "E7", "Tipe", styleIndex = 2)
        appendStringCell(sb, "F7", "Nominal", styleIndex = 2)
        appendStringCell(sb, "G7", "Catatan", styleIndex = 2)
        sb.append("""</row>""")

        // Rows 8+: Transactions
        request.transactions.forEachIndexed { idx, item ->
            val rowNum = 8 + idx
            val tx = item.transaction
            val dateStr = DateMetricsCalculator.millisToLocalDate(tx.dateMillis).format(dateFormatter)
            val categoryName = item.category?.name ?: "Tanpa Kategori"
            val isExpense = tx.type == TransactionType.EXPENSE
            val typeLabel = if (isExpense) "Pengeluaran" else "Pemasukan"
            val amountStyle = if (isExpense) 5 else 6

            sb.append("""<row r="$rowNum">""")
            appendNumberCell(sb, "A$rowNum", (idx + 1).toLong(), styleIndex = 3)
            appendStringCell(sb, "B$rowNum", dateStr, styleIndex = 3)
            appendStringCell(sb, "C$rowNum", categoryName, styleIndex = 3)
            appendStringCell(sb, "D$rowNum", tx.title, styleIndex = 3)
            appendStringCell(sb, "E$rowNum", typeLabel, styleIndex = 3)
            appendNumberCell(sb, "F$rowNum", tx.amount, styleIndex = amountStyle)
            appendStringCell(sb, "G$rowNum", tx.note, styleIndex = 3)
            sb.append("""</row>""")
        }

        sb.append("""</sheetData>""")
        sb.append("""</worksheet>""")
        return sb.toString()
    }

    private fun appendStringCell(
        sb: StringBuilder,
        ref: String,
        value: String,
        styleIndex: Int
    ) {
        sb.append("""<c r="$ref" s="$styleIndex" t="inlineStr"><is><t>""")
        sb.append(escapeXml(value))
        sb.append("""</t></is></c>""")
    }

    private fun appendNumberCell(
        sb: StringBuilder,
        ref: String,
        value: Long,
        styleIndex: Int
    ) {
        sb.append("""<c r="$ref" s="$styleIndex"><v>$value</v></c>""")
    }

    internal fun escapeXml(input: String): String {
        val sb = StringBuilder(input.length + 16)
        for (ch in input) {
            when (ch) {
                '&' -> sb.append("&amp;")
                '<' -> sb.append("&lt;")
                '>' -> sb.append("&gt;")
                '"' -> sb.append("&quot;")
                '\'' -> sb.append("&apos;")
                else -> {
                    if (ch.code >= 0x20 || ch == '\t' || ch == '\n' || ch == '\r') {
                        sb.append(ch)
                    }
                }
            }
        }
        return sb.toString()
    }

    private fun writeZipEntry(
        zip: ZipOutputStream,
        entryName: String,
        content: String
    ) {
        zip.putNextEntry(ZipEntry(entryName))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private const val CONTENT_TYPES_XML =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""" +
            """<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">""" +
            """<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>""" +
            """<Default Extension="xml" ContentType="application/xml"/>""" +
            """<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>""" +
            """<Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>""" +
            """<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>""" +
            """</Types>"""

    private const val ROOT_RELS_XML =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""" +
            """<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""" +
            """<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>""" +
            """</Relationships>"""

    private const val WORKBOOK_XML =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""" +
            """<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">""" +
            """<sheets><sheet name="Laporan Niteni" sheetId="1" r:id="rId1"/></sheets>""" +
            """</workbook>"""

    private const val WORKBOOK_RELS_XML =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""" +
            """<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""" +
            """<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>""" +
            """<Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>""" +
            """</Relationships>"""

    private const val STYLES_XML =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""" +
            """<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""" +
            """<numFmts count="1">""" +
            """<numFmt numFmtId="164" formatCode="&quot;Rp &quot;#,##0"/>""" +
            """</numFmts>""" +
            """<fonts count="6">""" +
            """<font><sz val="11"/><color rgb="FF161618"/><name val="Calibri"/></font>""" +
            """<font><b/><sz val="14"/><color rgb="FF161618"/><name val="Calibri"/></font>""" +
            """<font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>""" +
            """<font><b/><sz val="11"/><color rgb="FF161618"/><name val="Calibri"/></font>""" +
            """<font><b/><sz val="11"/><color rgb="FFE5484D"/><name val="Calibri"/></font>""" +
            """<font><b/><sz val="11"/><color rgb="FF0F9D68"/><name val="Calibri"/></font>""" +
            """</fonts>""" +
            """<fills count="4">""" +
            """<fill><patternFill patternType="none"/></fill>""" +
            """<fill><patternFill patternType="gray125"/></fill>""" +
            """<fill><patternFill patternType="solid"><fgColor rgb="FF161618"/><bgColor indexed="64"/></patternFill></fill>""" +
            """<fill><patternFill patternType="solid"><fgColor rgb="FFFAF9F6"/><bgColor indexed="64"/></patternFill></fill>""" +
            """</fills>""" +
            """<borders count="2">""" +
            """<border><left/><right/><top/><bottom/><diagonal/></border>""" +
            """<border>""" +
            """<left style="thin"><color rgb="FFE7E2D9"/></left>""" +
            """<right style="thin"><color rgb="FFE7E2D9"/></right>""" +
            """<top style="thin"><color rgb="FFE7E2D9"/></top>""" +
            """<bottom style="thin"><color rgb="FFE7E2D9"/></bottom>""" +
            """<diagonal/>""" +
            """</border>""" +
            """</borders>""" +
            """<cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>""" +
            """<cellXfs count="9">""" +
            """<xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>""" +
            """<xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1"/>""" +
            """<xf numFmtId="0" fontId="2" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1"/>""" +
            """<xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0" applyBorder="1"/>""" +
            """<xf numFmtId="164" fontId="0" fillId="0" borderId="1" xfId="0" applyNumberFormat="1" applyBorder="1"/>""" +
            """<xf numFmtId="164" fontId="4" fillId="0" borderId="1" xfId="0" applyNumberFormat="1" applyFont="1" applyBorder="1"/>""" +
            """<xf numFmtId="164" fontId="5" fillId="0" borderId="1" xfId="0" applyNumberFormat="1" applyFont="1" applyBorder="1"/>""" +
            """<xf numFmtId="0" fontId="3" fillId="3" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1"/>""" +
            """<xf numFmtId="164" fontId="3" fillId="3" borderId="1" xfId="0" applyNumberFormat="1" applyFont="1" applyFill="1" applyBorder="1"/>""" +
            """</cellXfs>""" +
            """</styleSheet>"""
}
