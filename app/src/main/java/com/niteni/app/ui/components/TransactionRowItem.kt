package com.niteni.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.data.local.entity.TransactionWithCategory
import com.niteni.app.ui.theme.NiteniExpense
import com.niteni.app.ui.theme.NiteniExpenseSoft
import com.niteni.app.ui.theme.NiteniIncome
import com.niteni.app.ui.theme.NiteniIncomeSoft
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.util.CategoryCatalog
import com.niteni.app.util.CurrencyFormatter

@Composable
fun TransactionRowItem(
    item: TransactionWithCategory,
    onClick: () -> Unit,
    isPrivacyMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tx = item.transaction
    val category = item.category
    val swatch = CategoryCatalog.resolveColorSwatch(category?.colorHex)
    val icon = CategoryCatalog.resolveIcon(category?.iconName)

    val isExpense = tx.type == TransactionType.EXPENSE
    val amountText = when {
        isPrivacyMode -> CurrencyFormatter.MASKED_RUPIAH
        isExpense -> "-${CurrencyFormatter.formatRupiah(tx.amount)}"
        else -> CurrencyFormatter.formatRupiah(tx.amount, showPlusForPositive = true)
    }

    val subtitle = buildString {
        append(category?.name ?: "Tanpa Kategori")
        if (tx.note.isNotBlank()) {
            append(" · ")
            append(tx.note)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(swatch.backgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = swatch.foregroundTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tx.title,
                style = MaterialTheme.typography.titleSmall,
                color = NiteniInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = NiteniInkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (isExpense) NiteniExpenseSoft else NiteniIncomeSoft)
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = amountText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (isExpense) NiteniExpense else NiteniIncome,
                maxLines = 1
            )
        }
    }
}
