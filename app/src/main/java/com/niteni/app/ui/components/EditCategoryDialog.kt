package com.niteni.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.niteni.app.data.local.entity.CategoryEntity
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniDanger
import com.niteni.app.ui.theme.NiteniExpense
import com.niteni.app.ui.theme.NiteniIncome
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkMuted
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniMaroon
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.util.CategoryCatalog

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditCategoryDialog(
    category: CategoryEntity,
    onDismiss: () -> Unit,
    onSave: (newName: String, newColorHex: String, newIconName: String) -> Unit
) {
    CategoryEditorDialog(
        category = category,
        initialType = category.type,
        onDismiss = onDismiss,
        onSave = { newName, _, newColorHex, newIconName ->
            onSave(newName, newColorHex, newIconName)
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorDialog(
    category: CategoryEntity?,
    initialType: TransactionType = TransactionType.EXPENSE,
    onDismiss: () -> Unit,
    onSave: (name: String, type: TransactionType, colorHex: String, iconName: String) -> Unit
) {
    val isEditing = category != null
    var name by remember(category) { mutableStateOf(category?.name ?: "") }
    var selectedType by remember(category, initialType) { mutableStateOf(category?.type ?: initialType) }
    var selectedHex by remember(category) {
        mutableStateOf(category?.colorHex ?: CategoryCatalog.pastelSwatches.first().hex)
    }
    var selectedIcon by remember(category) {
        mutableStateOf(category?.iconName ?: CategoryCatalog.iconOptions.first().key)
    }

    val activeSwatch = CategoryCatalog.resolveColorSwatch(selectedHex)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NiteniSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (isEditing) "Edit Kategori" else "Tambah Kategori",
                style = MaterialTheme.typography.headlineSmall,
                color = NiteniInk
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                if (!isEditing) {
                    Text(
                        text = "Tipe Kategori",
                        style = MaterialTheme.typography.labelMedium,
                        color = NiteniInkSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(NiteniSurfaceSubtle)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        listOf(
                            TransactionType.EXPENSE to "Pengeluaran",
                            TransactionType.INCOME to "Pemasukan"
                        ).forEach { (typeOption, label) ->
                            val selected = selectedType == typeOption
                            val activeBg = if (typeOption == TransactionType.EXPENSE) NiteniExpense else NiteniIncome
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .background(if (selected) activeBg else Color.Transparent)
                                    .clickable { selectedType = typeOption }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else NiteniInkSecondary
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                Text(
                    text = "Nama Kategori",
                    style = MaterialTheme.typography.labelMedium,
                    color = NiteniInkSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NiteniMaroon,
                        unfocusedBorderColor = NiteniBorder
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Warna Pastel",
                    style = MaterialTheme.typography.labelMedium,
                    color = NiteniInkSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryCatalog.pastelSwatches.forEach { swatch ->
                        val isSelected = selectedHex.equals(swatch.hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(swatch.backgroundColor)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) NiteniMaroon else NiteniBorder,
                                    shape = CircleShape
                                )
                                .clickable { selectedHex = swatch.hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = swatch.label,
                                    tint = swatch.foregroundTint,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Ikon",
                    style = MaterialTheme.typography.labelMedium,
                    color = NiteniInkSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryCatalog.iconOptions.forEach { option ->
                        val isSelected = selectedIcon.equals(option.key, ignoreCase = true)
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) activeSwatch.backgroundColor else NiteniSurfaceSubtle,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) NiteniMaroon else NiteniBorder
                            ),
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { selectedIcon = option.key }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = option.icon,
                                    contentDescription = option.label,
                                    tint = if (isSelected) activeSwatch.foregroundTint else NiteniInkSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isNotEmpty()) {
                        onSave(name.trim(), selectedType, selectedHex, selectedIcon)
                        onDismiss()
                    }
                },
                enabled = name.trim().isNotEmpty(),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NiteniMaroon,
                    contentColor = Color.White,
                    disabledContainerColor = NiteniSurfaceSubtle,
                    disabledContentColor = NiteniInkMuted
                )
            ) {
                Text(
                    text = if (isEditing) "Simpan" else "Tambah",
                    color = if (name.trim().isNotEmpty()) Color.White else NiteniInkMuted
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = NiteniInkSecondary)
            }
        }
    )
}

@Composable
fun DeleteCategoryConfirmDialog(
    categoryName: String,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NiteniSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Hapus Kategori \"$categoryName\"?",
                style = MaterialTheme.typography.headlineSmall,
                color = NiteniInk
            )
        },
        text = {
            Text(
                text = "Transaksi yang sudah tercatat tidak akan terhapus dan tetap aman di riwayat mutasi Anda.",
                style = MaterialTheme.typography.bodyMedium,
                color = NiteniInkSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmDelete()
                    onDismiss()
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NiteniDanger,
                    contentColor = NiteniSurface
                )
            ) {
                Text(
                    text = "Hapus",
                    color = NiteniSurface
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = NiteniInkSecondary)
            }
        }
    )
}
