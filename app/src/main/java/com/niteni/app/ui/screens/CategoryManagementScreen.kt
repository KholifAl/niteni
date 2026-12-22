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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.niteni.app.data.local.entity.CategoryEntity
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.ui.components.CategoryEditorDialog
import com.niteni.app.ui.components.DeleteCategoryConfirmDialog
import com.niteni.app.ui.components.MascotMood
import com.niteni.app.ui.components.NiteniMascot
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniCanvas
import com.niteni.app.ui.theme.NiteniDanger
import com.niteni.app.ui.theme.NiteniExpense
import com.niteni.app.ui.theme.NiteniIncome
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniMaroon
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.util.CategoryCatalog

@Composable
fun CategoryManagementScreen(
    categories: List<CategoryEntity>,
    transactionCounts: Map<Long, Int>,
    onBack: () -> Unit,
    onCreateCategory: (name: String, type: TransactionType, colorHex: String, iconName: String) -> Unit,
    onUpdateCategory: (CategoryEntity, String, String, String) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var deletingCategory by remember { mutableStateOf<CategoryEntity?>(null) }

    val expenseCategories = remember(categories) {
        categories.filter { it.type == TransactionType.EXPENSE }
    }
    val incomeCategories = remember(categories) {
        categories.filter { it.type == TransactionType.INCOME }
    }
    val visibleCategories = if (selectedType == TransactionType.EXPENSE) {
        expenseCategories
    } else {
        incomeCategories
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NiteniCanvas)
    ) {
        // Top Bar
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
                text = "Kelola Kategori",
                style = MaterialTheme.typography.titleLarge,
                color = NiteniInk
            )

            Surface(
                shape = CircleShape,
                color = NiteniMaroon,
                modifier = Modifier.size(38.dp)
            ) {
                IconButton(onClick = { showCreateDialog = true }) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah kategori",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Expense / Income Tab Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp)
                .clip(CircleShape)
                .background(NiteniSurfaceSubtle)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CategoryTypeTab(
                label = "Pengeluaran (${expenseCategories.size})",
                selected = selectedType == TransactionType.EXPENSE,
                activeColor = NiteniExpense,
                onClick = { selectedType = TransactionType.EXPENSE },
                modifier = Modifier.weight(1f)
            )
            CategoryTypeTab(
                label = "Pemasukan (${incomeCategories.size})",
                selected = selectedType == TransactionType.INCOME,
                activeColor = NiteniIncome,
                onClick = { selectedType = TransactionType.INCOME },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 4.dp,
                bottom = 40.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (visibleCategories.isEmpty()) {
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
                                .padding(horizontal = 24.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            NiteniMascot(
                                mood = MascotMood.CALM,
                                size = 72.dp,
                                onDarkSurface = false
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Belum ada kategori",
                                style = MaterialTheme.typography.titleMedium,
                                color = NiteniInk
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ketuk tombol + di pojok kanan atas untuk menambahkan kategori baru.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NiteniInkSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(
                    items = visibleCategories,
                    key = { it.id }
                ) { category ->
                    val swatch = CategoryCatalog.resolveColorSwatch(category.colorHex)
                    val icon = CategoryCatalog.resolveIcon(category.iconName)
                    val txCount = transactionCounts[category.id] ?: 0

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = NiteniSurface,
                        border = BorderStroke(1.dp, NiteniBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(swatch.backgroundColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = category.name,
                                    tint = swatch.foregroundTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NiteniInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$txCount transaksi tercatat",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NiteniInkSecondary
                                )
                            }

                            IconButton(onClick = { editingCategory = category }) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit ${category.name}",
                                    tint = NiteniInkSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            IconButton(onClick = { deletingCategory = category }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Hapus ${category.name}",
                                    tint = NiteniDanger,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CategoryEditorDialog(
            category = null,
            initialType = selectedType,
            onDismiss = { showCreateDialog = false },
            onSave = { name, type, colorHex, iconName ->
                onCreateCategory(name, type, colorHex, iconName)
            }
        )
    }

    editingCategory?.let { cat ->
        CategoryEditorDialog(
            category = cat,
            initialType = cat.type,
            onDismiss = { editingCategory = null },
            onSave = { newName, _, newColorHex, newIconName ->
                onUpdateCategory(cat, newName, newColorHex, newIconName)
            }
        )
    }

    deletingCategory?.let { cat ->
        DeleteCategoryConfirmDialog(
            categoryName = cat.name,
            onDismiss = { deletingCategory = null },
            onConfirmDelete = { onDeleteCategory(cat) }
        )
    }
}

@Composable
private fun CategoryTypeTab(
    label: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (selected) activeColor else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else NiteniInkSecondary
        )
    }
}
