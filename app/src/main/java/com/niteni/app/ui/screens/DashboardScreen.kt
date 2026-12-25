package com.niteni.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.niteni.app.R
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.data.local.entity.TransactionWithCategory
import com.niteni.app.ui.components.CategoryBentoCard
import com.niteni.app.ui.components.DailySummaryBentoCard
import com.niteni.app.ui.components.MascotMood
import com.niteni.app.ui.components.MonthSelectorHeader
import com.niteni.app.ui.components.NiteniDatePickerDialog
import com.niteni.app.ui.components.NiteniMascot
import com.niteni.app.ui.components.SummaryBentoCard
import com.niteni.app.ui.components.TransactionRowItem
import com.niteni.app.ui.components.UserAvatarBadge
import com.niteni.app.ui.theme.NiteniApricotSoft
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
import com.niteni.app.ui.theme.NiteniLavender
import com.niteni.app.ui.theme.NiteniLavenderSoft
import com.niteni.app.ui.theme.NiteniMaroon
import com.niteni.app.ui.theme.NiteniMaroonSoft
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.ui.viewmodel.DashboardPeriodMode
import com.niteni.app.ui.viewmodel.DashboardUiState
import com.niteni.app.ui.viewmodel.DayActivityIndicator
import com.niteni.app.util.DateMetricsCalculator
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onSelectPeriodMode: (DashboardPeriodMode) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onJumpToToday: () -> Unit,
    onSelectCategoryType: (TransactionType) -> Unit,
    onCategoryClick: (Long) -> Unit,
    onQuickAddClick: (TransactionType) -> Unit,
    onOpenAnalyticsClick: () -> Unit,
    onTransactionClick: (TransactionWithCategory) -> Unit,
    onTogglePrivacyMode: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val greetingText = remember {
        when (LocalTime.now().hour) {
            in 4..10 -> "Selamat Pagi"
            in 11..14 -> "Selamat Siang"
            in 15..18 -> "Selamat Sore"
            else -> "Selamat Malam"
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier
            .fillMaxSize()
            .background(NiteniCanvas),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 14.dp,
            bottom = 116.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Minimal Greeting Header + Logo Badge (Design 2 style) + Mode Switcher
        item(span = { GridItemSpan(2) }) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = greetingText,
                            style = MaterialTheme.typography.bodySmall,
                            color = NiteniInkSecondary
                        )
                        Text(
                            text = "Halo, ${state.userName.trim().ifBlank { "Niteni" }}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = NiteniInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    UserAvatarBadge(
                        photoPath = state.profilePhotoPath,
                        photoVersion = state.profilePhotoVersion,
                        userName = state.userName,
                        size = 46.dp,
                        onDarkSurface = false,
                        onClick = onProfileClick
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Harian | Bulanan Pill Switcher + Today Shortcut
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(NiteniSurfaceSubtle)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        DashboardPeriodMode.entries.forEach { mode ->
                            val selected = state.periodMode == mode
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) NiteniMaroon else Color.Transparent)
                                    .clickable { onSelectPeriodMode(mode) }
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else NiteniInkSecondary
                                )
                            }
                        }
                    }

                    if (state.periodMode == DashboardPeriodMode.DAILY && !state.isTodaySelected) {
                        Surface(
                            shape = CircleShape,
                            color = NiteniMaroonSoft,
                            border = BorderStroke(1.dp, NiteniMaroon.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onJumpToToday)
                        ) {
                            Text(
                                text = "Hari Ini",
                                style = MaterialTheme.typography.labelMedium,
                                color = NiteniMaroon,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (state.periodMode == DashboardPeriodMode.DAILY) {
                    // 7-Day Interactive Calendar Strip with Activity Dots
                    WeeklyDateStrip(
                        selectedDate = state.selectedDate,
                        activityIndicators = state.weekActivityIndicators,
                        onSelectDate = onSelectDate
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    MonthSelectorHeader(
                        monthLabel = state.dateLabel,
                        onPreviousMonth = onPreviousDay,
                        onNextMonth = onNextDay,
                        onLabelClick = { showDatePicker = true },
                        previousContentDescription = "Hari sebelumnya",
                        nextContentDescription = "Hari berikutnya"
                    )
                } else {
                    MonthSelectorHeader(
                        monthLabel = state.monthLabel,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth
                    )
                }
            }
        }

        // Hero Summary Card (Maroon Gradient + Animated Cute Mascot)
        item(span = { GridItemSpan(2) }) {
            if (state.periodMode == DashboardPeriodMode.DAILY) {
                val expenseCount = state.dailyTransactions.count { it.transaction.type == TransactionType.EXPENSE }
                val incomeCount = state.dailyTransactions.count { it.transaction.type == TransactionType.INCOME }
                DailySummaryBentoCard(
                    selectedDate = state.selectedDate,
                    netBalance = state.dailyNetBalance,
                    totalExpense = state.dailyTotalExpense,
                    totalIncome = state.dailyTotalIncome,
                    expenseCount = expenseCount,
                    incomeCount = incomeCount,
                    totalCount = state.dailyTransactions.size,
                    isPrivacyMode = state.isPrivacyMode,
                    onTogglePrivacyMode = onTogglePrivacyMode
                )
            } else {
                SummaryBentoCard(
                    netBalance = state.netBalance,
                    totalExpense = state.totalExpense,
                    totalIncome = state.totalIncome,
                    dailyExpenseAverage = state.dailyExpenseAverage,
                    dailyIncomeAverage = state.dailyIncomeAverage,
                    dailyDivisorInfo = state.dailyDivisorInfo,
                    isPrivacyMode = state.isPrivacyMode,
                    onTogglePrivacyMode = onTogglePrivacyMode
                )
            }
        }

        // Quick Actions Circular Pastel Chips (optional, default OFF via Settings)
        if (state.showQuickActions) {
            item(span = { GridItemSpan(2) }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Aksi Cepat",
                        style = MaterialTheme.typography.titleMedium,
                        color = NiteniInk
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QuickActionCircleItem(
                            label = "Keluar",
                            icon = Icons.Rounded.TrendingDown,
                            containerColor = NiteniExpenseSoft,
                            iconTint = NiteniExpense,
                            onClick = { onQuickAddClick(TransactionType.EXPENSE) },
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionCircleItem(
                            label = "Masuk",
                            icon = Icons.Rounded.TrendingUp,
                            containerColor = NiteniIncomeSoft,
                            iconTint = NiteniIncome,
                            onClick = { onQuickAddClick(TransactionType.INCOME) },
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionCircleItem(
                            label = if (state.periodMode == DashboardPeriodMode.DAILY) "Bulanan" else "Harian",
                            icon = Icons.Rounded.CalendarMonth,
                            containerColor = NiteniApricotSoft,
                            iconTint = NiteniMaroon,
                            onClick = {
                                val nextMode = if (state.periodMode == DashboardPeriodMode.DAILY) {
                                    DashboardPeriodMode.MONTHLY
                                } else {
                                    DashboardPeriodMode.DAILY
                                }
                                onSelectPeriodMode(nextMode)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionCircleItem(
                            label = "Analisis",
                            icon = Icons.Rounded.DonutLarge,
                            containerColor = NiteniLavenderSoft,
                            iconTint = NiteniLavender,
                            onClick = onOpenAnalyticsClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (state.periodMode == DashboardPeriodMode.DAILY) {
            // Daily Transactions Section Header
            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daftar Transaksi",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NiteniInk
                    )
                    Text(
                        text = DateMetricsCalculator.formatDateHeaderId(state.selectedDate),
                        style = MaterialTheme.typography.labelMedium,
                        color = NiteniInkSecondary
                    )
                }
            }

            // Daily Transactions List or Cute Mascot Empty State
            item(span = { GridItemSpan(2) }) {
                if (state.dailyTransactions.isEmpty()) {
                    MascotEmptyStateCard(
                        title = "Belum ada transaksi",
                        subtitle = if (state.showQuickActions) {
                            "Ketuk tombol + atau Aksi Cepat di atas untuk mencatat transaksi pada ${state.dateLabel}."
                        } else {
                            "Ketuk tombol + di bawah untuk mencatat transaksi pada ${state.dateLabel}."
                        }
                    )
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = NiteniSurface,
                        border = BorderStroke(1.dp, NiteniBorder)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            state.dailyTransactions.forEachIndexed { index, tx ->
                                TransactionRowItem(
                                    item = tx,
                                    onClick = { onTransactionClick(tx) },
                                    isPrivacyMode = state.isPrivacyMode
                                )
                                if (index < state.dailyTransactions.lastIndex) {
                                    HorizontalDivider(
                                        color = NiteniDivider,
                                        thickness = 1.dp,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Category Section Header + Type Pill Switch
            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kategori",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NiteniInk
                    )

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(NiteniSurfaceSubtle)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        SmallPillTab(
                            label = "Keluar",
                            selected = state.selectedCategoryType == TransactionType.EXPENSE,
                            activeColor = NiteniExpense,
                            onClick = { onSelectCategoryType(TransactionType.EXPENSE) }
                        )
                        SmallPillTab(
                            label = "Masuk",
                            selected = state.selectedCategoryType == TransactionType.INCOME,
                            activeColor = NiteniIncome,
                            onClick = { onSelectCategoryType(TransactionType.INCOME) }
                        )
                    }
                }
            }

            if (state.categorySummaries.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    MascotEmptyStateCard(
                        title = "Belum ada catatan",
                        subtitle = "Ketuk tombol + di bawah untuk mencatat transaksi pertama di ${state.monthLabel}."
                    )
                }
            } else {
                items(
                    items = state.categorySummaries,
                    key = { it.category?.id ?: -1L }
                ) { summary ->
                    CategoryBentoCard(
                        item = summary,
                        onClick = {
                            summary.category?.id?.let(onCategoryClick)
                        },
                        isPrivacyMode = state.isPrivacyMode
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        NiteniDatePickerDialog(
            initialDate = state.selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = onSelectDate
        )
    }
}

@Composable
private fun WeeklyDateStrip(
    selectedDate: LocalDate,
    activityIndicators: Map<LocalDate, DayActivityIndicator>,
    onSelectDate: (LocalDate) -> Unit
) {
    val today = remember { LocalDate.now() }
    val weekStart = remember(selectedDate) {
        selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }
    val dayNames = remember { listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min") }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        for (i in 0..6) {
            val date = weekStart.plusDays(i.toLong())
            val isSelected = date == selectedDate
            val isToday = date == today
            val indicator = activityIndicators[date]

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectDate(date) }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = dayNames[i],
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) NiteniMaroon else NiteniInkMuted,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isSelected -> NiteniMaroon
                                isToday -> NiteniMaroonSoft
                                else -> NiteniSurface
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = when {
                                isSelected -> NiteniMaroon
                                isToday -> NiteniMaroon.copy(alpha = 0.45f)
                                else -> NiteniBorder
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                        color = when {
                            isSelected -> Color.White
                            isToday -> NiteniMaroon
                            else -> NiteniInk
                        }
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.height(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (indicator?.hasExpense == true) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(NiteniExpense)
                        )
                    }
                    if (indicator?.hasIncome == true) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(NiteniIncome)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionCircleItem(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = NiteniInkSecondary
        )
    }
}

@Composable
private fun MascotEmptyStateCard(
    title: String,
    subtitle: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = NiteniSurface,
        border = BorderStroke(1.dp, NiteniBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NiteniMascot(
                mood = MascotMood.CALM,
                size = 76.dp,
                onDarkSurface = false
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = NiteniInk
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = NiteniInkSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SmallPillTab(
    label: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) activeColor else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else NiteniInkSecondary
        )
    }
}
