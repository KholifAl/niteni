package com.niteni.app.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.niteni.app.data.local.entity.TransactionType

data class CategoryColorSwatch(
    val hex: String,
    val backgroundColor: Color,
    val foregroundTint: Color,
    val label: String
)

data class CategoryIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector
)

object CategoryCatalog {

    val pastelSwatches: List<CategoryColorSwatch> = listOf(
        CategoryColorSwatch("#FFE0D6", Color(0xFFFFE0D6), Color(0xFFE04F2E), "Coral Peach"),
        CategoryColorSwatch("#FFF0C2", Color(0xFFFFF0C2), Color(0xFFD98A00), "Sunny Mango"),
        CategoryColorSwatch("#D6ECFF", Color(0xFFD6ECFF), Color(0xFF1E7CE8), "Sky Azure"),
        CategoryColorSwatch("#E8DCFF", Color(0xFFE8DCFF), Color(0xFF7A42E6), "Electric Lilac"),
        CategoryColorSwatch("#D2F6F0", Color(0xFFD2F6F0), Color(0xFF0D9488), "Tropical Teal"),
        CategoryColorSwatch("#FFD9EC", Color(0xFFFFD9EC), Color(0xFFD93884), "Berry Pink"),
        CategoryColorSwatch("#FFE6C7", Color(0xFFFFE6C7), Color(0xFFE86A17), "Tangerine Cream"),
        CategoryColorSwatch("#DCFCE7", Color(0xFFDCFCE7), Color(0xFF129A5B), "Fresh Emerald"),
        CategoryColorSwatch("#E4F7C5", Color(0xFFE4F7C5), Color(0xFF5E9E12), "Lime Zest"),
        CategoryColorSwatch("#E0E7FF", Color(0xFFE0E7FF), Color(0xFF4355E8), "Periwinkle Pop")
    )

    // Seamless upgrade map so existing installed databases immediately render vibrant colors
    private val legacyHexUpgradeMap: Map<String, String> = mapOf(
        "#F4DFD5" to "#FFE0D6",
        "#F6E9CE" to "#FFF0C2",
        "#E2EAF2" to "#D6ECFF",
        "#E3ECE4" to "#E8DCFF",
        "#E1ECEB" to "#D2F6F0",
        "#ECE3F0" to "#E0E7FF",
        "#F2E2E4" to "#FFD9EC",
        "#EFE7DC" to "#FFE6C7",
        "#DDF0E4" to "#DCFCE7",
        "#E5ECD9" to "#E4F7C5"
    )

    val iconOptions: List<CategoryIconOption> = listOf(
        CategoryIconOption("utensils", "Makan", Icons.Rounded.Restaurant),
        CategoryIconOption("coffee", "Jajan & Kopi", Icons.Rounded.LocalCafe),
        CategoryIconOption("car", "Transportasi", Icons.Rounded.DirectionsCar),
        CategoryIconOption("bag", "Belanja", Icons.Rounded.ShoppingBag),
        CategoryIconOption("bolt", "Tagihan", Icons.Rounded.Bolt),
        CategoryIconOption("heart", "Kesehatan", Icons.Rounded.Favorite),
        CategoryIconOption("sparkles", "Hiburan", Icons.Rounded.AutoAwesome),
        CategoryIconOption("wallet", "Gaji", Icons.Rounded.AccountBalanceWallet),
        CategoryIconOption("briefcase", "Kerja", Icons.Rounded.Work),
        CategoryIconOption("gift", "Hadiah", Icons.Rounded.CardGiftcard),
        CategoryIconOption("home", "Rumah", Icons.Rounded.Home),
        CategoryIconOption("tag", "Lainnya", Icons.Rounded.LocalOffer)
    )

    private val fallbackSwatch = CategoryColorSwatch(
        hex = "#E0E7FF",
        backgroundColor = Color(0xFFE0E7FF),
        foregroundTint = Color(0xFF4355E8),
        label = "Periwinkle Pop"
    )

    fun resolveColorSwatch(hex: String?): CategoryColorSwatch {
        if (hex.isNullOrBlank()) return fallbackSwatch
        val normalized = hex.trim().uppercase()
        val upgradedHex = legacyHexUpgradeMap[normalized] ?: normalized
        val exact = pastelSwatches.firstOrNull { it.hex.equals(upgradedHex, ignoreCase = true) }
        if (exact != null) return exact

        val parsed = runCatching { Color(android.graphics.Color.parseColor(upgradedHex)) }.getOrNull()
        return if (parsed != null) {
            CategoryColorSwatch(
                hex = upgradedHex,
                backgroundColor = parsed,
                foregroundTint = Color(0xFF2D2A26),
                label = "Kustom"
            )
        } else {
            fallbackSwatch
        }
    }

    fun resolveIcon(iconName: String?): ImageVector {
        if (iconName.isNullOrBlank()) return Icons.Rounded.LocalOffer
        return iconOptions.firstOrNull { it.key.equals(iconName.trim(), ignoreCase = true) }?.icon
            ?: Icons.Rounded.LocalOffer
    }

    fun inferIconForCategoryName(name: String, type: TransactionType): String {
        val lower = name.trim().lowercase()
        return when {
            lower.containsAny("makan", "kuliner", "sarapan", "warteg", "restoran", "food") -> "utensils"
            lower.containsAny("jajan", "kopi", "ngopi", "teh", "minum", "snack", "cemilan", "boba") -> "coffee"
            lower.containsAny("transport", "ojol", "bensin", "parkir", "kereta", "bus", "tol", "grab", "gojek") -> "car"
            lower.containsAny("belanja", "mart", "kebutuhan", "baju", "skincare", "shop", "dapur") -> "bag"
            lower.containsAny("tagihan", "listrik", "internet", "wifi", "pulsa", "paket", "air", "cicilan") -> "bolt"
            lower.containsAny("sehat", "obat", "dokter", "klinik", "gym", "olahraga") -> "heart"
            lower.containsAny("hiburan", "nonton", "bioskop", "game", "hobi", "liburan", "wisata") -> "sparkles"
            lower.containsAny("rumah", "kos", "kontrakan", "sewa") -> "home"
            lower.containsAny("hadiah", "kado", "donasi", "sedekah", "bonus") -> "gift"
            lower.containsAny("gaji", "uang saku", "bulanan", "tunjangan") -> "wallet"
            lower.containsAny("freelance", "proyek", "kerja", "bisnis", "usaha") -> "briefcase"
            type == TransactionType.INCOME -> "wallet"
            else -> "tag"
        }
    }

    fun pickNextPastelHex(existingHexes: List<String>, type: TransactionType): String {
        val candidates = if (type == TransactionType.INCOME) {
            listOf("#DCFCE7", "#E4F7C5", "#D2F6F0", "#D6ECFF", "#FFF0C2", "#E0E7FF")
        } else {
            pastelSwatches.map { it.hex }
        }
        val usageCount = existingHexes.groupingBy { it.uppercase() }.eachCount()
        return candidates.minByOrNull { usageCount[it.uppercase()] ?: 0 } ?: fallbackSwatch.hex
    }

    private fun String.containsAny(vararg keywords: String): Boolean {
        return keywords.any { this.contains(it) }
    }
}
