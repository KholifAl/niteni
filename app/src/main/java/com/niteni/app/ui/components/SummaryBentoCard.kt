package com.niteni.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.niteni.app.ui.theme.NiteniApricot
import com.niteni.app.ui.theme.NiteniExpense
import com.niteni.app.ui.theme.NiteniExpenseSoft
import com.niteni.app.ui.theme.NiteniIncome
import com.niteni.app.ui.theme.NiteniIncomeSoft
import com.niteni.app.ui.theme.NiteniInkMuted
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniMaroon
import com.niteni.app.ui.theme.NiteniMaroonBright
import com.niteni.app.ui.theme.NiteniMaroonDeep
import com.niteni.app.ui.theme.NiteniSurface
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
    isPrivacyMode: Boolean = false,
    onTogglePrivacyMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val mood = when {
        totalExpense == 0L && totalIncome == 0L -> MascotMood.CALM
        netBalance > 0L -> MascotMood.CHEERFUL
        netBalance == 0L -> MascotMood.HAPPY
        else -> MascotMood.CAREFUL
    }
    val moodCaption = if (isPrivacyMode) {
        "Mode privasi aktif · Teni pura-pura tak melihat"
    } else {
        when (mood) {
            MascotMood.CHEERFUL -> "Arus kas bulan ini terjaga sehat!"
            MascotMood.HAPPY -> "Pemasukan & pengeluaran seimbang."
            MascotMood.CALM -> "Yuk mulai catat transaksi bulan ini."
            MascotMood.CAREFUL -> "Pengeluaran melebihi pemasukan."
        }
    }

    HeroMaroonCardShell(modifier = modifier) {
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
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Saldo Bulan Ini",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = dailyDivisorInfo.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFDCE5),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    PrivacyEyeButton(
                        isPrivacyMode = isPrivacyMode,
                        onToggle = onTogglePrivacyMode
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = CurrencyFormatter.formatRupiahMasked(netBalance, isPrivacyMode),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = moodCaption,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFE5EC)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                NiteniMascot(
                    mood = mood,
                    size = 68.dp,
                    onDarkSurface = true,
                    isPrivacyMode = isPrivacyMode,
                    interactive = true
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroMetricSubCard(
                    label = "Pengeluaran",
                    totalText = CurrencyFormatter.formatRupiahMasked(totalExpense, isPrivacyMode),
                    subText = "${CurrencyFormatter.formatRupiahMasked(dailyExpenseAverage, isPrivacyMode)} / hari",
                    accentColor = NiteniExpense,
                    softTint = NiteniExpenseSoft,
                    icon = Icons.Rounded.TrendingDown,
                    modifier = Modifier.weight(1f)
                )

                HeroMetricSubCard(
                    label = "Pemasukan",
                    totalText = CurrencyFormatter.formatRupiahMasked(totalIncome, isPrivacyMode),
                    subText = "${CurrencyFormatter.formatRupiahMasked(dailyIncomeAverage, isPrivacyMode)} / hari",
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
fun DailySummaryBentoCard(
    selectedDate: LocalDate,
    netBalance: Long,
    totalExpense: Long,
    totalIncome: Long,
    expenseCount: Int,
    incomeCount: Int,
    totalCount: Int,
    isPrivacyMode: Boolean = false,
    onTogglePrivacyMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val mood = when {
        totalCount == 0 -> MascotMood.CALM
        netBalance > 0L -> MascotMood.CHEERFUL
        netBalance == 0L -> MascotMood.HAPPY
        else -> MascotMood.CAREFUL
    }
    val moodCaption = if (isPrivacyMode) {
        "Mode privasi aktif · Teni pura-pura tak melihat"
    } else {
        when (mood) {
            MascotMood.CHEERFUL -> "Mantap! Saldo harianmu positif."
            MascotMood.HAPPY -> "Catatan hari ini seimbang."
            MascotMood.CALM -> "Belum ada catatan, yuk mulai!"
            MascotMood.CAREFUL -> "Yuk jaga pengeluaran tetap terukur."
        }
    }

    HeroMaroonCardShell(modifier = modifier) {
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
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = DateMetricsCalculator.formatDateHeaderId(selectedDate),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(NiteniApricot.copy(alpha = 0.24f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$totalCount transaksi",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFF1E2),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    PrivacyEyeButton(
                        isPrivacyMode = isPrivacyMode,
                        onToggle = onTogglePrivacyMode
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = CurrencyFormatter.formatRupiahMasked(
                            amount = netBalance,
                            isHidden = isPrivacyMode,
                            showPlusForPositive = netBalance > 0L
                        ),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = moodCaption,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFE5EC)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                NiteniMascot(
                    mood = mood,
                    size = 68.dp,
                    onDarkSurface = true,
                    isPrivacyMode = isPrivacyMode,
                    interactive = true
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroMetricSubCard(
                    label = "Pengeluaran",
                    totalText = CurrencyFormatter.formatRupiahMasked(totalExpense, isPrivacyMode),
                    subText = "$expenseCount catatan keluar",
                    accentColor = NiteniExpense,
                    softTint = NiteniExpenseSoft,
                    icon = Icons.Rounded.TrendingDown,
                    modifier = Modifier.weight(1f)
                )

                HeroMetricSubCard(
                    label = "Pemasukan",
                    totalText = CurrencyFormatter.formatRupiahMasked(totalIncome, isPrivacyMode),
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
private fun PrivacyEyeButton(
    isPrivacyMode: Boolean,
    onToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isPrivacyMode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
            contentDescription = if (isPrivacyMode) "Tampilkan saldo" else "Sembunyikan saldo",
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun HeroMaroonCardShell(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = NiteniMaroon,
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            NiteniMaroonBright,
                            NiteniMaroon,
                            NiteniMaroonDeep
                        )
                    )
                )
        ) {
            // Subtle organic decorative glow orbs echoing Reference 2's warm hero backdrop
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = NiteniApricot.copy(alpha = 0.14f),
                    radius = size.width * 0.34f,
                    center = Offset(size.width * 0.88f, size.height * 0.16f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = size.width * 0.42f,
                    center = Offset(size.width * 0.08f, size.height * 0.92f)
                )
            }
            content()
        }
    }
}

@Composable
private fun HeroMetricSubCard(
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
            .clip(RoundedCornerShape(18.dp))
            .background(NiteniSurface)
            .padding(13.dp)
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
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = NiteniInkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(9.dp))

        Text(
            text = totalText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = subText,
            style = MaterialTheme.typography.bodySmall,
            color = NiteniInkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
