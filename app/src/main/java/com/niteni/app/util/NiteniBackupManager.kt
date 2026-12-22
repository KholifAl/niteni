package com.niteni.app.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.niteni.app.data.local.entity.TransactionType
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class BackupCategoryRecord(
    val id: Long,
    val name: String,
    val type: TransactionType,
    val colorHex: String,
    val iconName: String
)

data class BackupTransactionRecord(
    val id: Long,
    val title: String,
    val amount: Long,
    val type: TransactionType,
    val categoryId: Long?,
    val dateMillis: Long,
    val note: String
)

data class NiteniBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long,
    val userName: String = "",
    val categories: List<BackupCategoryRecord>,
    val transactions: List<BackupTransactionRecord>
)

object NiteniBackupManager {

    private val fileTimestampFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")

    fun buildBackupFileName(
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        val stamp = Instant.ofEpochMilli(nowMillis).atZone(zoneId).format(fileTimestampFormatter)
        return "Niteni_Backup_$stamp.json"
    }

    fun writeBackupToCacheForSharing(
        context: Context,
        jsonContent: String,
        fileName: String
    ): Uri {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val targetFile = File(exportDir, fileName)
        FileOutputStream(targetFile).use { out ->
            out.write(jsonContent.toByteArray(Charsets.UTF_8))
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            targetFile
        )
    }

    fun encodeToJson(payload: NiteniBackupPayload): String {
        val sb = StringBuilder(2048)
        sb.append("{\n")
        sb.append("  \"app\": \"Niteni\",\n")
        sb.append("  \"schemaVersion\": ").append(payload.schemaVersion).append(",\n")
        sb.append("  \"exportedAtMillis\": ").append(payload.exportedAtMillis).append(",\n")
        sb.append("  \"userName\": ").append(quoteJson(payload.userName)).append(",\n")
        sb.append("  \"categories\": [\n")
        payload.categories.forEachIndexed { idx, cat ->
            sb.append("    {")
            sb.append("\"id\": ").append(cat.id).append(", ")
            sb.append("\"name\": ").append(quoteJson(cat.name)).append(", ")
            sb.append("\"type\": ").append(quoteJson(cat.type.name)).append(", ")
            sb.append("\"colorHex\": ").append(quoteJson(cat.colorHex)).append(", ")
            sb.append("\"iconName\": ").append(quoteJson(cat.iconName))
            sb.append("}")
            if (idx < payload.categories.lastIndex) sb.append(",")
            sb.append("\n")
        }
        sb.append("  ],\n")
        sb.append("  \"transactions\": [\n")
        payload.transactions.forEachIndexed { idx, tx ->
            sb.append("    {")
            sb.append("\"id\": ").append(tx.id).append(", ")
            sb.append("\"title\": ").append(quoteJson(tx.title)).append(", ")
            sb.append("\"amount\": ").append(tx.amount).append(", ")
            sb.append("\"type\": ").append(quoteJson(tx.type.name)).append(", ")
            sb.append("\"categoryId\": ").append(tx.categoryId?.toString() ?: "null").append(", ")
            sb.append("\"dateMillis\": ").append(tx.dateMillis).append(", ")
            sb.append("\"note\": ").append(quoteJson(tx.note))
            sb.append("}")
            if (idx < payload.transactions.lastIndex) sb.append(",")
            sb.append("\n")
        }
        sb.append("  ]\n")
        sb.append("}\n")
        return sb.toString()
    }

    fun decodeFromJson(jsonText: String): Result<NiteniBackupPayload> {
        return runCatching {
            val trimmed = jsonText.trim()
            if (trimmed.isEmpty()) {
                error("File backup kosong.")
            }
            val parsed = JsonParser(trimmed).parseRoot()
            val root = parsed as? Map<*, *>
                ?: error("Format file backup tidak valid.")

            val rawCategories = root["categories"] as? List<*>
                ?: error("Data kategori tidak ditemukan di file backup.")
            val rawTransactions = root["transactions"] as? List<*>
                ?: error("Data transaksi tidak ditemukan di file backup.")

            val schemaVersion = (root["schemaVersion"] as? Number)?.toInt() ?: 1
            val exportedAtMillis = (root["exportedAtMillis"] as? Number)?.toLong()
                ?: System.currentTimeMillis()
            val userName = (root["userName"] as? String).orEmpty()

            val categories = rawCategories.mapNotNull { entry ->
                val obj = entry as? Map<*, *> ?: return@mapNotNull null
                val id = (obj["id"] as? Number)?.toLong() ?: return@mapNotNull null
                val name = (obj["name"] as? String)?.trim().orEmpty()
                if (name.isEmpty()) return@mapNotNull null
                val typeStr = (obj["type"] as? String) ?: TransactionType.EXPENSE.name
                val type = runCatching { TransactionType.valueOf(typeStr) }
                    .getOrDefault(TransactionType.EXPENSE)
                val colorHex = (obj["colorHex"] as? String)?.takeIf { it.isNotBlank() } ?: "#EFE7DC"
                val iconName = (obj["iconName"] as? String)?.takeIf { it.isNotBlank() } ?: "tag"
                BackupCategoryRecord(
                    id = id,
                    name = name,
                    type = type,
                    colorHex = colorHex,
                    iconName = iconName
                )
            }

            val transactions = rawTransactions.mapNotNull { entry ->
                val obj = entry as? Map<*, *> ?: return@mapNotNull null
                val id = (obj["id"] as? Number)?.toLong() ?: 0L
                val title = (obj["title"] as? String).orEmpty()
                val amount = (obj["amount"] as? Number)?.toLong() ?: return@mapNotNull null
                if (amount <= 0L) return@mapNotNull null
                val typeStr = (obj["type"] as? String) ?: TransactionType.EXPENSE.name
                val type = runCatching { TransactionType.valueOf(typeStr) }
                    .getOrDefault(TransactionType.EXPENSE)
                val categoryId = (obj["categoryId"] as? Number)?.toLong()
                val dateMillis = (obj["dateMillis"] as? Number)?.toLong() ?: return@mapNotNull null
                val note = (obj["note"] as? String).orEmpty()
                BackupTransactionRecord(
                    id = id,
                    title = title,
                    amount = amount,
                    type = type,
                    categoryId = categoryId,
                    dateMillis = dateMillis,
                    note = note
                )
            }

            NiteniBackupPayload(
                schemaVersion = schemaVersion,
                exportedAtMillis = exportedAtMillis,
                userName = userName,
                categories = categories,
                transactions = transactions
            )
        }
    }

    internal fun parseJsonRoot(jsonText: String): Any? = JsonParser(jsonText.trim()).parseRoot()

    internal fun quoteJsonValue(value: String): String = quoteJson(value)

    private fun quoteJson(value: String): String {
        val sb = StringBuilder(value.length + 2)
        sb.append('"')
        for (ch in value) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> {
                    if (ch.code < 0x20) {
                        sb.append(String.format(java.util.Locale.US, "\\u%04x", ch.code))
                    } else {
                        sb.append(ch)
                    }
                }
            }
        }
        sb.append('"')
        return sb.toString()
    }

    private class JsonParser(private val input: String) {
        private var pos = 0

        fun parseRoot(): Any? {
            skipWhitespace()
            val value = parseValue()
            skipWhitespace()
            if (pos != input.length) {
                error("Karakter tidak terduga pada posisi $pos.")
            }
            return value
        }

        private fun parseValue(): Any? {
            skipWhitespace()
            if (pos >= input.length) error("Akhir JSON tidak terduga.")
            return when (input[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't' -> parseLiteral("true", true)
                'f' -> parseLiteral("false", false)
                'n' -> parseLiteral("null", null)
                '-', in '0'..'9' -> parseNumber()
                else -> error("Token JSON tidak valid pada posisi $pos.")
            }
        }

        private fun parseObject(): Map<String, Any?> {
            expect('{')
            skipWhitespace()
            val result = LinkedHashMap<String, Any?>()
            if (peek() == '}') {
                pos++
                return result
            }
            while (true) {
                skipWhitespace()
                val key = parseString()
                skipWhitespace()
                expect(':')
                val value = parseValue()
                result[key] = value
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return result
                    }
                    else -> error("Diharapkan ',' atau '}' pada posisi $pos.")
                }
            }
        }

        private fun parseArray(): List<Any?> {
            expect('[')
            skipWhitespace()
            val result = ArrayList<Any?>()
            if (peek() == ']') {
                pos++
                return result
            }
            while (true) {
                result.add(parseValue())
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return result
                    }
                    else -> error("Diharapkan ',' atau ']' pada posisi $pos.")
                }
            }
        }

        private fun parseString(): String {
            expect('"')
            val sb = StringBuilder()
            while (pos < input.length) {
                val ch = input[pos++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= input.length) error("Escape string tidak lengkap.")
                        when (val esc = input[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (pos + 4 > input.length) error("Unicode escape tidak valid.")
                                val hex = input.substring(pos, pos + 4)
                                sb.append(hex.toInt(16).toChar())
                                pos += 4
                            }
                            else -> error("Escape karakter tidak dikenal: \\$esc")
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            error("String JSON tidak ditutup.")
        }

        private fun parseNumber(): Number {
            val start = pos
            if (peek() == '-') pos++
            while (pos < input.length && input[pos].isDigit()) pos++
            var isFloating = false
            if (peek() == '.') {
                isFloating = true
                pos++
                while (pos < input.length && input[pos].isDigit()) pos++
            }
            if (peek() == 'e' || peek() == 'E') {
                isFloating = true
                pos++
                if (peek() == '+' || peek() == '-') pos++
                while (pos < input.length && input[pos].isDigit()) pos++
            }
            val token = input.substring(start, pos)
            return if (isFloating) token.toDouble() else token.toLong()
        }

        private fun parseLiteral(literal: String, value: Any?): Any? {
            if (!input.startsWith(literal, pos)) {
                error("Token '$literal' tidak valid pada posisi $pos.")
            }
            pos += literal.length
            return value
        }

        private fun expect(expected: Char) {
            if (pos >= input.length || input[pos] != expected) {
                error("Diharapkan '$expected' pada posisi $pos.")
            }
            pos++
        }

        private fun peek(): Char? = if (pos < input.length) input[pos] else null

        private fun skipWhitespace() {
            while (pos < input.length && input[pos].isWhitespace()) {
                pos++
            }
        }
    }
}
