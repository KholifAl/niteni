package com.niteni.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.data.local.entity.TransactionWithCategory
import com.niteni.app.ui.components.InteractiveDonutChartSection
import com.niteni.app.ui.components.MascotMood
import com.niteni.app.ui.components.MonthSelectorHeader
import com.niteni.app.ui.components.NiteniMascot
import com.niteni.app.ui.components.TransactionRowItem
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniCanvas
import com.niteni.app.ui.theme.NiteniDivider
import com.niteni.app.ui.theme.NiteniExpense
import com.niteni.app.ui.theme.NiteniIncome
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkMuted
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniMaroon
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.ui.viewmodel.AnalyticsUiState
import com.niteni.app.ui.viewmodel.MutationFilter
import com.niteni.app.util.CategoryCatalog
import com.niteni.app.util.CurrencyFormatter

@Composable
fun AnalyticsScreen(
    state: AnalyticsUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectChartType: (TransactionType) -> Unit,
    onSelectMutationFilter: (MutationFilter) -> Unit,
    onToggleCategorySlice: (Long?) -> Unit,
    onClearCategoryFilter: () -> Unit,
    onTransactionClick: (TransactionWithCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit = {},
    onClearSearchQuery: () -> Unit = {},
    modifier: Modifier = Modifier
) {

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NiteniCanvas),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 14.dp,
            bottom = 116.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + Shared Month Selector
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Analisis & Mutasi",
                    style = MaterialTheme.typography.headlineLarge,
                    color = NiteniInk
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Proporsi kategori dan ringkasan arus kas bulanan",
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

        // Donut Chart Bento Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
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
                            text = "Proporsi",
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
                            ChartTypePill(
                                label = "Pengeluaran",
                                selected = state.chartType == TransactionType.EXPENSE,
                                activeColor = NiteniExpense,
                                onClick = { onSelectChartType(TransactionType.EXPENSE) }
                            )
                            ChartTypePill(
                                label = "Pemasukan",
                                selected = state.chartType == TransactionType.INCOME,
                                activeColor = NiteniIncome,
                                onClick = { onSelectChartType(TransactionType.INCOME) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    InteractiveDonutChartSection(
                        slices = state.chartSlices,
                        totalAmount = state.chartTotal,
                        centerTitle = if (state.chartType == TransactionType.EXPENSE) {
                            "Total Pengeluaran"
                        } else {
                            "Total Pemasukan"
                        },
                        selectedIndex = state.selectedSliceIndex,
                        onSelectIndex = { idx ->
                            val categoryKey = idx?.let { index ->
                                state.chartSlices.getOrNull(index)?.let { slice ->
                                    slice.category?.id ?: -1L
                                }
                            }
                            onToggleCategorySlice(categoryKey)
                        },
                        isPrivacyMode = state.isPrivacyMode
                    )
                }
            }
        }

        // Daily Average Insight Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = NiteniSurface,
                border = BorderStroke(1.dp, NiteniBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Text(
                        text = "Ringkasan Rata-Rata Harian",
                        style = MaterialTheme.typography.titleMedium,
                        color = NiteniInk
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.dailyDivisorInfo.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = NiteniInkMuted
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DailyInsightTile(
                            label = "Pengeluaran / hari",
                            value = CurrencyFormatter.formatRupiahMasked(state.dailyExpenseAverage, state.isPrivacyMode),
                            accentColor = NiteniExpense,
                            modifier = Modifier.weight(1f)
                        )
                        DailyInsightTile(
                            label = "Pemasukan / hari",
                            value = CurrencyFormatter.formatRupiahMasked(state.dailyIncomeAverage, state.isPrivacyMode),
                            accentColor = NiteniIncome,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Mutasi Section Header + Search Bar + Quick Filter Pills
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Mutasi Bulanan",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NiteniInk
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    placeholder = {
                        Text(
                            text = "Cari judul, kategori, catatan, nominal...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NiteniInkMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Cari transaksi",
                            tint = NiteniInkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = onClearSearchQuery) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Hapus pencarian",
                                    tint = NiteniInkSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NiteniMaroon,
                        unfocusedBorderColor = NiteniBorder,
                        focusedContainerColor = NiteniSurface,
                        unfocusedContainerColor = NiteniSurface
                    )
                )
                if (state.searchQuery.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Menampilkan ${state.filteredTransactions.size} hasil untuk \"${state.searchQuery.trim()}\"",
                        style = MaterialTheme.typography.labelSmall,
                        color = NiteniInkSecondary,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MutationFilter.entries.forEach { filter ->
                        val selected = state.selectedCategorySlice == null && state.mutationFilter == filter
                        val activeBg = when (filter) {
                            MutationFilter.EXPENSE -> NiteniExpense
                            MutationFilter.INCOME -> NiteniIncome
                            MutationFilter.ALL -> NiteniMaroon
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (selected) activeBg else NiteniSurface,
                            border = BorderStroke(1.dp, if (selected) activeBg else NiteniBorder),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onSelectMutationFilter(filter) }
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else NiteniInkSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                state.selectedCategorySlice?.let { activeSlice ->
                    val swatch = CategoryCatalog.resolveColorSwatch(activeSlice.colorHex)
                    val icon = CategoryCatalog.resolveIcon(activeSlice.iconName)
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = CircleShape,
                        color = swatch.backgroundColor,
                        border = BorderStroke(1.dp, swatch.foregroundTint.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onClearCategoryFilter)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = swatch.foregroundTint,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Kategori: ${activeSlice.displayName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NiteniInk,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus filter kategori",
                                tint = swatch.foregroundTint,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Grouped Chronological Mutations
        if (state.groupedMutations.isEmpty()) {
            item {
                val emptyText = when {
                    state.searchQuery.isNotBlank() ->
                        "Tidak ditemukan transaksi untuk \"${state.searchQuery.trim()}\" di ${state.monthLabel}."
                    state.selectedCategorySlice != null ->
                        "Belum ada mutasi pada kategori ${state.selectedCategorySlice.displayName} di ${state.monthLabel}."
                    else ->
                        "Belum ada mutasi yang sesuai untuk ${state.monthLabel}."
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = NiteniSurface,
                    border = BorderStroke(1.dp, NiteniBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        NiteniMascot(
                            mood = MascotMood.CALM,
                            size = 68.dp,
                            onDarkSurface = false
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = emptyText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NiteniInkSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(
                items = state.groupedMutations,
                key = { it.dateKey.toString() }
            ) { group ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = group.headerLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = NiteniInkSecondary
                        )
                        if (group.dayTotalExpense > 0L) {
                            Text(
                                text = if (state.isPrivacyMode) {
                                    CurrencyFormatter.MASKED_RUPIAH
                                } else {
                                    "-${CurrencyFormatter.formatRupiah(group.dayTotalExpense)}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = NiteniInkMuted
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = NiteniSurface,
                        border = BorderStroke(1.dp, NiteniBorder)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            group.items.forEachIndexed { idx, tx ->
                                TransactionRowItem(
                                    item = tx,
                                    onClick = { onTransactionClick(tx) },
                                    isPrivacyMode = state.isPrivacyMode
                                )
                                if (idx < group.items.lastIndex) {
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
        }
    }
}

@Composable
private fun ChartTypePill(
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
            .padding(horizontal = 11.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color.White else NiteniInkSecondary
        )
    }
}

@Composable
private fun DailyInsightTile(
    label: String,
    value: String,
    accentColor: Color,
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
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = NiteniInkSecondary
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )
    }
}
