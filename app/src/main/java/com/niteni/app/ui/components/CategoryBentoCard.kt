package com.niteni.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.ui.viewmodel.CategorySummaryItem
import com.niteni.app.util.CategoryCatalog
import com.niteni.app.util.CurrencyFormatter

@Composable
fun CategoryBentoCard(
    item: CategorySummaryItem,
    onClick: () -> Unit,
    isPrivacyMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val swatch = CategoryCatalog.resolveColorSwatch(item.colorHex)
    val icon = CategoryCatalog.resolveIcon(item.iconName)
    val progressFraction = (item.percentage / 100f).coerceIn(0.04f, 1f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(enabled = item.category != null, onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = NiteniSurface,
        border = BorderStroke(1.dp, NiteniBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(swatch.backgroundColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = item.displayName,
                        tint = swatch.foregroundTint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(swatch.backgroundColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = CurrencyFormatter.formatPercentage(item.percentage),
                        style = MaterialTheme.typography.labelSmall,
                        color = swatch.foregroundTint
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = item.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = NiteniInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "${item.transactionCount} transaksi",
                style = MaterialTheme.typography.bodySmall,
                color = NiteniInkSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = CurrencyFormatter.formatRupiahMasked(item.totalAmount, isPrivacyMode),
                style = MaterialTheme.typography.titleMedium,
                color = NiteniInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(NiteniSurfaceSubtle)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(swatch.foregroundTint.copy(alpha = 0.9f))
                )
            }
        }
    }
}
