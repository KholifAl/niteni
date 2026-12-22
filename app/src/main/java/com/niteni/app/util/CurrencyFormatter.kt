package com.niteni.app.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import kotlin.math.abs

object CurrencyFormatter {

    const val MASKED_RUPIAH = "Rp ••••••"

    fun formatRupiahMasked(
        amount: Long,
        isHidden: Boolean,
        showPlusForPositive: Boolean = false
    ): String {
        return if (isHidden) MASKED_RUPIAH else formatRupiah(amount, showPlusForPositive)
    }

    fun formatRupiah(amount: Long, showPlusForPositive: Boolean = false): String {
        val prefix = when {
            amount < 0L -> "-Rp "
            amount > 0L && showPlusForPositive -> "+Rp "
            else -> "Rp "
        }
        return prefix + formatThousands(abs(amount))
    }

    fun formatThousands(value: Long): String {
        val digits = value.toString()
        if (digits.length <= 3) return digits
        val sb = StringBuilder(digits.length + digits.length / 3)
        val firstGroup = digits.length % 3
        for (i in digits.indices) {
            if (i > 0 && (i - firstGroup) % 3 == 0) {
                sb.append('.')
            }
            sb.append(digits[i])
        }
        return sb.toString()
    }

    fun formatPercentage(percentage: Float): String {
        val clamped = percentage.coerceIn(0f, 100f)
        val roundedTenths = kotlin.math.round(clamped * 10f) / 10f
        return if (roundedTenths % 1f == 0f) {
            "${roundedTenths.toInt()}%"
        } else {
            val formatted = String.format(java.util.Locale.US, "%.1f", roundedTenths).replace('.', ',')
            "$formatted%"
        }
    }
}

class RupiahVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text.filter { it.isDigit() }
        if (raw.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }

        val formatted = formatRawDigits(raw)
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safeOriginal = offset.coerceIn(0, raw.length)
                if (safeOriginal == 0) return 0
                var digitsSeen = 0
                for (i in formatted.indices) {
                    if (formatted[i].isDigit()) {
                        digitsSeen++
                        if (digitsSeen == safeOriginal) {
                            return i + 1
                        }
                    }
                }
                return formatted.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safeTransformed = offset.coerceIn(0, formatted.length)
                var digitsBefore = 0
                for (i in 0 until safeTransformed) {
                    if (formatted[i].isDigit()) {
                        digitsBefore++
                    }
                }
                return digitsBefore.coerceIn(0, raw.length)
            }
        }
        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }

    companion object {
        fun formatRawDigits(raw: String): String {
            val digits = raw.filter { it.isDigit() }
            if (digits.length <= 3) return digits
            val sb = StringBuilder(digits.length + digits.length / 3)
            val firstGroup = digits.length % 3
            for (i in digits.indices) {
                if (i > 0 && (i - firstGroup) % 3 == 0) {
                    sb.append('.')
                }
                sb.append(digits[i])
            }
            return sb.toString()
        }
    }
}
