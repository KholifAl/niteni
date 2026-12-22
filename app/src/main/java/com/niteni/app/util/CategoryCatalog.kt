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
        CategoryColorSwatch("#F4DFD5", Color(0xFFF4DFD5), Color(0xFF8F422D), "Terracotta Blush"),
        CategoryColorSwatch("#F6E9CE", Color(0xFFF6E9CE), Color(0xFF8A6520), "Warm Honey"),
        CategoryColorSwatch("#E2EAF2", Color(0xFFE2EAF2), Color(0xFF385775), "Dusty Slate"),
        CategoryColorSwatch("#E3ECE4", Color(0xFFE3ECE4), Color(0xFF356348), "Matcha Mist"),
        CategoryColorSwatch("#E1ECEB", Color(0xFFE1ECEB), Color(0xFF2E6663), "Eucalyptus"),
        CategoryColorSwatch("#ECE3F0", Color(0xFFECE3F0), Color(0xFF624673), "Lavender Chalk"),
        CategoryColorSwatch("#F2E2E4", Color(0xFFF2E2E4), Color(0xFF85454E), "Dusty Rose"),
        CategoryColorSwatch("#EFE7DC", Color(0xFFEFE7DC), Color(0xFF6B5B47), "Oat Latte"),
        CategoryColorSwatch("#DDF0E4", Color(0xFFDDF0E4), Color(0xFF276649), "Mint Leaf"),
        CategoryColorSwatch("#E5ECD9", Color(0xFFE5ECD9), Color(0xFF4F662B), "Olive Dew")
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
        hex = "#EFE7DC",
        backgroundColor = Color(0xFFEFE7DC),
        foregroundTint = Color(0xFF5A5248),
        label = "Oat Latte"
    )

    fun resolveColorSwatch(hex: String?): CategoryColorSwatch {
        if (hex.isNullOrBlank()) return fallbackSwatch
        val exact = pastelSwatches.firstOrNull { it.hex.equals(hex.trim(), ignoreCase = true) }
        if (exact != null) return exact

        val parsed = runCatching { Color(android.graphics.Color.parseColor(hex.trim())) }.getOrNull()
        return if (parsed != null) {
            CategoryColorSwatch(
                hex = hex.trim(),
                backgroundColor = parsed,
                foregroundTint = Color(0xFF3D3A35),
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
            listOf("#DDF0E4", "#E5ECD9", "#E1ECEB", "#E3ECE4", "#E2EAF2", "#F6E9CE")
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
