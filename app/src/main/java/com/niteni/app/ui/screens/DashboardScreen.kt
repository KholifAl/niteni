package com.niteni.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FileDownload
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.data.local.entity.TransactionWithCategory
import com.niteni.app.ui.components.CategoryBentoCard
import com.niteni.app.ui.components.DailySummaryBentoCard
import com.niteni.app.ui.components.MonthSelectorHeader
import com.niteni.app.ui.components.NiteniDatePickerDialog
import com.niteni.app.ui.components.SummaryBentoCard
import com.niteni.app.ui.components.TransactionRowItem
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniCanvas
import com.niteni.app.ui.theme.NiteniDivider
import com.niteni.app.ui.theme.NiteniExpense
import com.niteni.app.ui.theme.NiteniIncome
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.ui.viewmodel.DashboardPeriodMode
import com.niteni.app.ui.viewmodel.DashboardUiState
import com.niteni.app.util.DateMetricsCalculator
import java.time.LocalDate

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
    onExportClick: () -> Unit,
    onTransactionClick: (TransactionWithCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier
            .fillMaxSize()
            .background(NiteniCanvas),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 16.dp,
            bottom = 104.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Editorial Brand Header + Period Mode Switcher + Date/Month Selector
        item(span = { GridItemSpan(2) }) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Niteni",
                        style = MaterialTheme.typography.headlineLarge,
                        color = NiteniInk
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = NiteniSurface,
                            border = BorderStroke(1.dp, NiteniBorder),
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onExportClick)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.FileDownload,
                                    contentDescription = "Export laporan",
                                    tint = NiteniInk,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Harian | Bulanan Toggle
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
                                        .background(if (selected) NiteniInk else Color.Transparent)
                                        .clickable { onSelectPeriodMode(mode) }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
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
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Catatan keuangan harian yang cerah & terukur",
                    style = MaterialTheme.typography.bodySmall,
                    color = NiteniInkSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (state.periodMode == DashboardPeriodMode.DAILY) {
                    MonthSelectorHeader(
                        monthLabel = state.dateLabel,
                        onPreviousMonth = onPreviousDay,
                        onNextMonth = onNextDay,
                        onLabelClick = { showDatePicker = true },
                        previousContentDescription = "Hari sebelumnya",
                        nextContentDescription = "Hari berikutnya"
                    )

                    if (!state.isTodaySelected) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = NiteniSurface,
                                border = BorderStroke(1.dp, NiteniBorder),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(onClick = onJumpToToday)
                            ) {
                                Text(
                                    text = "Kembali ke Hari Ini",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NiteniInk,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                } else {
                    MonthSelectorHeader(
                        monthLabel = state.monthLabel,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth
                    )
                }
            }
        }

        if (state.periodMode == DashboardPeriodMode.DAILY) {
            // Daily Summary Bento Card
            item(span = { GridItemSpan(2) }) {
                val expenseCount = state.dailyTransactions.count { it.transaction.type == TransactionType.EXPENSE }
                val incomeCount = state.dailyTransactions.count { it.transaction.type == TransactionType.INCOME }
                DailySummaryBentoCard(
                    selectedDate = state.selectedDate,
                    netBalance = state.dailyNetBalance,
                    totalExpense = state.dailyTotalExpense,
                    totalIncome = state.dailyTotalIncome,
                    expenseCount = expenseCount,
                    incomeCount = incomeCount,
                    totalCount = state.dailyTransactions.size
                )
            }

            // Daily Transactions Section Header
            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 2.dp),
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

            // Daily Transactions Vertical Listing
            item(span = { GridItemSpan(2) }) {
                if (state.dailyTransactions.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = NiteniSurface,
                        border = BorderStroke(1.dp, NiteniBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Belum ada transaksi",
                                style = MaterialTheme.typography.titleMedium,
                                color = NiteniInk
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Ketuk tombol + di bawah untuk mencatat transaksi pada ${state.dateLabel}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NiteniInkSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = NiteniSurface,
                        border = BorderStroke(1.dp, NiteniBorder)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            state.dailyTransactions.forEachIndexed { index, tx ->
                                TransactionRowItem(
                                    item = tx,
                                    onClick = { onTransactionClick(tx) }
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
            // Monthly Summary Bento Card
            item(span = { GridItemSpan(2) }) {
                SummaryBentoCard(
                    netBalance = state.netBalance,
                    totalExpense = state.totalExpense,
                    totalIncome = state.totalIncome,
                    dailyExpenseAverage = state.dailyExpenseAverage,
                    dailyIncomeAverage = state.dailyIncomeAverage,
                    dailyDivisorInfo = state.dailyDivisorInfo
                )
            }

            // Category Section Header + Vibrant Type Pill Switch
            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 2.dp),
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

            // 2-Column Pinterest Category Grid or Empty State
            if (state.categorySummaries.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = NiteniSurface,
                        border = BorderStroke(1.dp, NiteniBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Belum ada catatan",
                                style = MaterialTheme.typography.titleMedium,
                                color = NiteniInk
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Ketuk tombol + di bawah untuk mencatat transaksi pertama di ${state.monthLabel}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NiteniInkSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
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
                        }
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
