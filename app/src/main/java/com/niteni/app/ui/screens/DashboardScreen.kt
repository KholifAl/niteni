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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.ui.components.CategoryBentoCard
import com.niteni.app.ui.components.MonthSelectorHeader
import com.niteni.app.ui.components.SummaryBentoCard
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniCanvas
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.ui.viewmodel.DashboardUiState

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectCategoryType: (TransactionType) -> Unit,
    onCategoryClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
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
        // Editorial Brand Header
        item(span = { GridItemSpan(2) }) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Niteni",
                    style = MaterialTheme.typography.headlineLarge,
                    color = NiteniInk
                )
                Text(
                    text = "Catatan keuangan harian yang tenang & terukur",
                    style = MaterialTheme.typography.bodySmall,
                    color = NiteniInkSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                MonthSelectorHeader(
                    monthLabel = state.monthLabel,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth
                )
            }
        }

        // Main Summary Bento Card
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

        // Category Section Header + Type Pill Switch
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
                        onClick = { onSelectCategoryType(TransactionType.EXPENSE) }
                    )
                    SmallPillTab(
                        label = "Masuk",
                        selected = state.selectedCategoryType == TransactionType.INCOME,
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

@Composable
private fun SmallPillTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) NiteniInk else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) NiteniCanvas else NiteniInkSecondary
        )
    }
}
