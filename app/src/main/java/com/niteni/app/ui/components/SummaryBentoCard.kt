package com.niteni.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniCanvas
import com.niteni.app.ui.theme.NiteniDivider
import com.niteni.app.ui.theme.NiteniExpense
import com.niteni.app.ui.theme.NiteniExpenseSoft
import com.niteni.app.ui.theme.NiteniIncome
import com.niteni.app.ui.theme.NiteniIncomeSoft
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkMuted
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.util.CurrencyFormatter
import com.niteni.app.util.DailyDivisorInfo
import com.niteni.app.util.DateMetricsCalculator
import java.time.LocalDate

@Composable
fun SummaryBentoCard(
    netBalance: Long,
    totalExpense: Long,
    totalIncome: Long,
    dailyExpenseAverage: Long,
    dailyIncomeAverage: Long,
    dailyDivisorInfo: DailyDivisorInfo,
    modifier: Modifier = Modifier
) {
    val netColor = if (netBalance < 0L) NiteniExpense else NiteniInk

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = NiteniSurface,
        border = BorderStroke(1.dp, NiteniBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "Saldo Bulan Ini",
                style = MaterialTheme.typography.labelMedium,
                color = NiteniInkSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = CurrencyFormatter.formatRupiah(netBalance),
                style = MaterialTheme.typography.displaySmall,
                color = netColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = NiteniDivider, thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricSubCard(
                    label = "Pengeluaran",
                    totalText = CurrencyFormatter.formatRupiah(totalExpense),
                    subText = "${CurrencyFormatter.formatRupiah(dailyExpenseAverage)} / hari",
                    accentColor = NiteniExpense,
                    softTint = NiteniExpenseSoft,
                    icon = Icons.Rounded.TrendingDown,
                    modifier = Modifier.weight(1f)
                )

                MetricSubCard(
                    label = "Pemasukan",
                    totalText = CurrencyFormatter.formatRupiah(totalIncome),
                    subText = "${CurrencyFormatter.formatRupiah(dailyIncomeAverage)} / hari",
                    accentColor = NiteniIncome,
                    softTint = NiteniIncomeSoft,
                    icon = Icons.Rounded.TrendingUp,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Rata-rata harian · ${dailyDivisorInfo.label}",
                style = MaterialTheme.typography.bodySmall,
                color = NiteniInkMuted
            )
        }
    }
}

@Composable
fun DailySummaryBentoCard(
    selectedDate: LocalDate,
    netBalance: Long,
    totalExpense: Long,
    totalIncome: Long,
    expenseCount: Int,
    incomeCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val netColor = if (netBalance < 0L) NiteniExpense else NiteniInk

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = NiteniSurface,
        border = BorderStroke(1.dp, NiteniBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ringkasan ${DateMetricsCalculator.formatDateHeaderId(selectedDate)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = NiteniInkSecondary
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(NiteniSurfaceSubtle)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$totalCount transaksi",
                        style = MaterialTheme.typography.labelSmall,
                        color = NiteniInkSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = CurrencyFormatter.formatRupiah(netBalance, showPlusForPositive = netBalance > 0L),
                style = MaterialTheme.typography.displaySmall,
                color = netColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = NiteniDivider, thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricSubCard(
                    label = "Pengeluaran",
                    totalText = CurrencyFormatter.formatRupiah(totalExpense),
                    subText = "$expenseCount catatan keluar",
                    accentColor = NiteniExpense,
                    softTint = NiteniExpenseSoft,
                    icon = Icons.Rounded.TrendingDown,
                    modifier = Modifier.weight(1f)
                )

                MetricSubCard(
                    label = "Pemasukan",
                    totalText = CurrencyFormatter.formatRupiah(totalIncome),
                    subText = "$incomeCount catatan masuk",
                    accentColor = NiteniIncome,
                    softTint = NiteniIncomeSoft,
                    icon = Icons.Rounded.TrendingUp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricSubCard(
    label: String,
    totalText: String,
    subText: String,
    accentColor: Color,
    softTint: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(NiteniCanvas)
            .border(1.dp, NiteniBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(softTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = NiteniInkSecondary,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = totalText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = subText,
            style = MaterialTheme.typography.bodySmall,
            color = NiteniInkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
