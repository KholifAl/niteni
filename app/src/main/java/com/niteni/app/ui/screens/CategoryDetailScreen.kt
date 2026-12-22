package com.niteni.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.niteni.app.data.local.entity.CategoryEntity
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.data.local.entity.TransactionWithCategory
import com.niteni.app.ui.components.DeleteCategoryConfirmDialog
import com.niteni.app.ui.components.EditCategoryDialog
import com.niteni.app.ui.components.TransactionRowItem
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniCanvas
import com.niteni.app.ui.theme.NiteniDanger
import com.niteni.app.ui.theme.NiteniDivider
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.viewmodel.CategoryDetailUiState
import com.niteni.app.util.CategoryCatalog
import com.niteni.app.util.CurrencyFormatter

@Composable
fun CategoryDetailScreen(
    state: CategoryDetailUiState,
    onBack: () -> Unit,
    onUpdateCategory: (CategoryEntity, String, String, String) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    onTransactionClick: (TransactionWithCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val category = state.category

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NiteniCanvas)
    ) {
        // Modern Floating Circular Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = NiteniSurface,
                border = BorderStroke(1.dp, NiteniBorder),
                modifier = Modifier.size(38.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBackIosNew,
                        contentDescription = "Kembali",
                        tint = NiteniInk,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Text(
                text = state.monthLabel,
                style = MaterialTheme.typography.titleMedium,
                color = NiteniInkSecondary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (category != null) {
                    Surface(
                        shape = CircleShape,
                        color = NiteniSurface,
                        border = BorderStroke(1.dp, NiteniBorder),
                        modifier = Modifier.size(38.dp)
                    ) {
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit kategori",
                                tint = NiteniInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = NiteniSurface,
                        border = BorderStroke(1.dp, NiteniBorder),
                        modifier = Modifier.size(38.dp)
                    ) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Hapus kategori",
                                tint = NiteniDanger,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 6.dp,
                bottom = 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (category != null) {
                val swatch = CategoryCatalog.resolveColorSwatch(category.colorHex)
                val icon = CategoryCatalog.resolveIcon(category.iconName)
                val typeLabel = if (category.type == TransactionType.EXPENSE) "Pengeluaran" else "Pemasukan"

                // Category Hero Bento Card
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(swatch.backgroundColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = category.name,
                                        tint = swatch.foregroundTint,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = category.name,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = NiteniInk
                                    )
                                    Text(
                                        text = "$typeLabel · ${state.transactionCount} transaksi",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NiteniInkSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))
                            HorizontalDivider(color = NiteniDivider, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = "Total Bulan Ini",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NiteniInkSecondary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = CurrencyFormatter.formatRupiahMasked(state.totalAmount, state.isPrivacyMode),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = NiteniInk
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(swatch.backgroundColor)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "${CurrencyFormatter.formatPercentage(state.percentageOfMonthType)} dari total",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = swatch.foregroundTint
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (state.groupedTransactions.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = NiteniSurface,
                        border = BorderStroke(1.dp, NiteniBorder)
                    ) {
                        Text(
                            text = "Belum ada mutasi pada kategori ini di ${state.monthLabel}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NiteniInkSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        )
                    }
                }
            } else {
                items(
                    items = state.groupedTransactions,
                    key = { it.dateKey.toString() }
                ) { group ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = group.headerLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = NiteniInkSecondary,
                            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
                        )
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

    if (showEditDialog && category != null) {
        EditCategoryDialog(
            category = category,
            onDismiss = { showEditDialog = false },
            onSave = { newName, newColorHex, newIconName ->
                onUpdateCategory(category, newName, newColorHex, newIconName)
            }
        )
    }

    if (showDeleteDialog && category != null) {
        DeleteCategoryConfirmDialog(
            categoryName = category.name,
            onDismiss = { showDeleteDialog = false },
            onConfirmDelete = {
                onDeleteCategory(category)
                onBack()
            }
        )
    }
}
