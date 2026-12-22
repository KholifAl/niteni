package com.niteni.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.io.FileOutputStream

object ProfilePhotoStorage {

    private const val AVATAR_FILE_NAME = "profile_avatar.jpg"
    private const val TARGET_SIZE_PX = 512

    fun saveProfilePhoto(context: Context, sourceUri: Uri): String? {
        return runCatching {
            val resolver = context.contentResolver

            val rotationDegrees = runCatching {
                resolver.openInputStream(sourceUri)?.use { stream ->
                    val exif = ExifInterface(stream)
                    when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                } ?: 0f
            }.getOrDefault(0f)

            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }

            if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
                return null
            }

            val sampleSize = calculateInSampleSize(
                boundsOptions.outWidth,
                boundsOptions.outHeight,
                TARGET_SIZE_PX
            )
            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = resolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return null

            val rotated = if (rotationDegrees != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDegrees) }
                val out = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                if (out !== decoded) decoded.recycle()
                out
            } else {
                decoded
            }

            val side = minOf(rotated.width, rotated.height)
            val cropX = (rotated.width - side) / 2
            val cropY = (rotated.height - side) / 2
            val squared = Bitmap.createBitmap(rotated, cropX, cropY, side, side)
            if (squared !== rotated) rotated.recycle()

            val finalBitmap = if (side > TARGET_SIZE_PX) {
                val scaled = Bitmap.createScaledBitmap(squared, TARGET_SIZE_PX, TARGET_SIZE_PX, true)
                if (scaled !== squared) squared.recycle()
                scaled
            } else {
                squared
            }

            val targetFile = File(context.filesDir, AVATAR_FILE_NAME)
            FileOutputStream(targetFile).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            finalBitmap.recycle()
            targetFile.absolutePath
        }.getOrNull()
    }

    fun deleteProfilePhoto(context: Context) {
        runCatching {
            val file = File(context.filesDir, AVATAR_FILE_NAME)
            if (file.exists()) {
                file.delete()
            }
        }
    }

    fun loadProfileBitmap(path: String?): ImageBitmap? {
        if (path.isNullOrBlank()) return null
        return runCatching {
            val file = File(path)
            if (!file.exists()) return null
            BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
        }.getOrNull()
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqSize: Int): Int {
        var inSampleSize = 1
        var halfWidth = width / 2
        var halfHeight = height / 2
        while ((halfWidth / inSampleSize) >= reqSize && (halfHeight / inSampleSize) >= reqSize) {
            inSampleSize *= 2
        }
        return inSampleSize.coerceAtLeast(1)
    }
}
