package com.niteni.app.util

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.util.Locale

data class GoogleDriveAccountInfo(
    val email: String,
    val displayName: String? = null
)

data class DriveBackupFile(
    val id: String,
    val name: String,
    val modifiedTimeMillis: Long,
    val sizeBytes: Long? = null
)

class DriveUnauthorizedException(message: String) : IOException(message)

object GoogleDriveBackupClient {

    const val DRIVE_APP_DATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"

    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 15_000
    private const val ABOUT_URL =
        "https://www.googleapis.com/drive/v3/about?fields=user(emailAddress,displayName)"
    private const val LIST_FILES_URL =
        "https://www.googleapis.com/drive/v3/files?spaces=appDataFolder&q=trashed%3Dfalse&fields=files(id,name,modifiedTime,size)&orderBy=modifiedTime%20desc&pageSize=25"
    private const val UPLOAD_FILE_URL =
        "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart&fields=id,name,modifiedTime,size"

    fun fetchAccountInfo(accessToken: String): Result<GoogleDriveAccountInfo> {
        return runCatching {
            val responseText = executeGet(ABOUT_URL, accessToken)
            parseAccountInfoJson(responseText)
                ?: error("Informasi akun Google Drive tidak ditemukan.")
        }
    }

    fun listBackupFiles(accessToken: String): Result<List<DriveBackupFile>> {
        return runCatching {
            val responseText = executeGet(LIST_FILES_URL, accessToken)
            parseBackupFilesListJson(responseText)
        }
    }

    fun uploadBackupFile(
        accessToken: String,
        fileName: String,
        jsonContent: String
    ): Result<DriveBackupFile> {
        return runCatching {
            val boundary = "niteni_drive_boundary_${System.currentTimeMillis()}"
            val metadataJson = buildString {
                append("{")
                append("\"name\": ").append(NiteniBackupManager.quoteJsonValue(fileName)).append(", ")
                append("\"parents\": [\"appDataFolder\"], ")
                append("\"mimeType\": \"application/json\"")
                append("}")
            }

            val body = buildString {
                append("--").append(boundary).append("\r\n")
                append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                append(metadataJson).append("\r\n")
                append("--").append(boundary).append("\r\n")
                append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                append(jsonContent).append("\r\n")
                append("--").append(boundary).append("--\r\n")
            }

            val conn = (URL(UPLOAD_FILE_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doOutput = true
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
            }

            try {
                val payloadBytes = body.toByteArray(Charsets.UTF_8)
                conn.setFixedLengthStreamingMode(payloadBytes.size)
                conn.outputStream.use { out ->
                    out.write(payloadBytes)
                }
                val code = conn.responseCode
                val responseText = readBody(conn, code)
                ensureSuccess(code, responseText)
                parseSingleBackupFileJson(responseText)
                    ?: DriveBackupFile(
                        id = "",
                        name = fileName,
                        modifiedTimeMillis = System.currentTimeMillis(),
                        sizeBytes = jsonContent.toByteArray(Charsets.UTF_8).size.toLong()
                    )
            } finally {
                conn.disconnect()
            }
        }
    }

    fun downloadBackupFile(accessToken: String, fileId: String): Result<String> {
        return runCatching {
            val url = "https://www.googleapis.com/drive/v3/files/$fileId?alt=media"
            executeGet(url, accessToken)
        }
    }

    fun parseAccountInfoJson(json: String): GoogleDriveAccountInfo? {
        val root = runCatching { NiteniBackupManager.parseJsonRoot(json) }.getOrNull() as? Map<*, *>
            ?: return null
        val user = root["user"] as? Map<*, *> ?: return null
        val email = (user["emailAddress"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
            ?: return null
        val displayName = (user["displayName"] as? String)?.trim()?.takeIf { it.isNotEmpty() }
        return GoogleDriveAccountInfo(
            email = email,
            displayName = displayName
        )
    }

    fun parseBackupFilesListJson(json: String): List<DriveBackupFile> {
        val root = runCatching { NiteniBackupManager.parseJsonRoot(json) }.getOrNull() as? Map<*, *>
            ?: return emptyList()
        val files = root["files"] as? List<*> ?: return emptyList()
        return files
            .mapNotNull { entry ->
                val obj = entry as? Map<*, *> ?: return@mapNotNull null
                parseBackupFileMap(obj)
            }
            .filter { it.name.endsWith(".json", ignoreCase = true) }
            .sortedByDescending { it.modifiedTimeMillis }
    }

    fun parseSingleBackupFileJson(json: String): DriveBackupFile? {
        val root = runCatching { NiteniBackupManager.parseJsonRoot(json) }.getOrNull() as? Map<*, *>
            ?: return null
        return parseBackupFileMap(root)
    }

    private fun parseBackupFileMap(obj: Map<*, *>): DriveBackupFile? {
        val id = (obj["id"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val name = (obj["name"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val modifiedStr = obj["modifiedTime"] as? String
        val modifiedMillis = modifiedStr
            ?.let { raw -> runCatching { Instant.parse(raw).toEpochMilli() }.getOrNull() }
            ?: System.currentTimeMillis()
        val sizeBytes = when (val rawSize = obj["size"]) {
            is Number -> rawSize.toLong()
            is String -> rawSize.trim().toLongOrNull()
            else -> null
        }
        return DriveBackupFile(
            id = id,
            name = name,
            modifiedTimeMillis = modifiedMillis,
            sizeBytes = sizeBytes
        )
    }

    fun formatFileSize(bytes: Long?): String {
        if (bytes == null || bytes < 0L) return ""
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> {
                val kb = bytes / 1024.0
                String.format(Locale.US, "%.1f KB", kb)
            }
            else -> {
                val mb = bytes / (1024.0 * 1024.0)
                String.format(Locale.US, "%.2f MB", mb)
            }
        }
    }

    private fun executeGet(url: String, accessToken: String): String {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Authorization", "Bearer $accessToken")
        }
        try {
            val code = conn.responseCode
            val responseText = readBody(conn, code)
            ensureSuccess(code, responseText)
            return responseText
        } finally {
            conn.disconnect()
        }
    }

    private fun readBody(conn: HttpURLConnection, statusCode: Int): String {
        val stream = if (statusCode in 200..299) conn.inputStream else conn.errorStream
        return stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
    }

    private fun ensureSuccess(statusCode: Int, responseText: String) {
        if (statusCode in 200..299) return
        when (statusCode) {
            HttpURLConnection.HTTP_UNAUTHORIZED -> {
                throw DriveUnauthorizedException("Sesi Google Drive berakhir. Silakan sambungkan ulang akunmu.")
            }
            HttpURLConnection.HTTP_FORBIDDEN -> {
                throw IOException("Akses Google Drive ditolak. Pastikan izin aplikasi aktif.")
            }
            HttpURLConnection.HTTP_NOT_FOUND -> {
                throw IOException("File backup tidak ditemukan di Google Drive.")
            }
            else -> {
                val detail = if (responseText.isNotBlank()) " ($statusCode)" else ""
                throw IOException("Gagal terhubung ke Google Drive$detail. Coba lagi nanti.")
            }
        }
    }
}
