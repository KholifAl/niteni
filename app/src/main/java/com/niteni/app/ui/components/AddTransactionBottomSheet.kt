package com.niteni.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.niteni.app.data.local.entity.CategoryEntity
import com.niteni.app.data.local.entity.TransactionType
import com.niteni.app.data.local.entity.TransactionWithCategory
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniCanvas
import com.niteni.app.ui.theme.NiteniDanger
import com.niteni.app.ui.theme.NiteniDivider
import com.niteni.app.ui.theme.NiteniExpense
import com.niteni.app.ui.theme.NiteniExpenseSoft
import com.niteni.app.ui.theme.NiteniIncome
import com.niteni.app.ui.theme.NiteniIncomeSoft
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkMuted
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniMaroon
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.ui.viewmodel.AutocompleteSuggestion
import com.niteni.app.util.CategoryCatalog
import com.niteni.app.util.CurrencyFormatter
import com.niteni.app.util.DateMetricsCalculator
import com.niteni.app.util.RupiahVisualTransformation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionBottomSheet(
    existingCategories: List<CategoryEntity>,
    historySuggestions: List<AutocompleteSuggestion>,
    editingTransaction: TransactionWithCategory? = null,
    prefillCategoryName: String? = null,
    prefillType: TransactionType = TransactionType.EXPENSE,
    prefillDate: LocalDate = LocalDate.now(),
    onDismiss: () -> Unit,
    onSave: (
        editingId: Long?,
        title: String,
        amount: Long,
        type: TransactionType,
        categoryName: String,
        dateMillis: Long,
        note: String
    ) -> Unit,
    onDelete: ((Long) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val isEditing = editingTransaction != null

    fun scrollOnInputFocus(scrollToTop: Boolean) {
        coroutineScope.launch {
            runCatching { sheetState.expand() }
            delay(80)
            if (scrollToTop) {
                scrollState.animateScrollTo(0)
            } else {
                scrollState.animateScrollTo(scrollState.maxValue)
            }
        }
    }

    var type by remember(editingTransaction, prefillType) {
        mutableStateOf(editingTransaction?.transaction?.type ?: prefillType)
    }
    var hasUserPickedType by remember(editingTransaction, prefillType) {
        mutableStateOf(editingTransaction != null)
    }
    var rawAmount by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.transaction?.amount?.toString() ?: "")
    }
    var title by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.transaction?.title ?: "")
    }
    var categoryInput by remember(editingTransaction, prefillCategoryName) {
        mutableStateOf(
            editingTransaction?.category?.name
                ?: prefillCategoryName
                ?: ""
        )
    }
    var note by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.transaction?.note ?: "")
    }
    var selectedDate by remember(editingTransaction, prefillDate) {
        mutableStateOf(
            editingTransaction?.transaction?.dateMillis?.let {
                DateMetricsCalculator.millisToLocalDate(it)
            } ?: prefillDate
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }

    val amountValue = rawAmount.toLongOrNull() ?: 0L
    val categoriesForType = remember(existingCategories, type) {
        existingCategories.filter { it.type == type }
    }

    val matchingSuggestions = remember(title, historySuggestions) {
        val query = title.trim()
        if (query.length < 2) {
            emptyList()
        } else {
            historySuggestions
                .filter { it.title.contains(query, ignoreCase = true) }
                .take(6)
        }
    }

    val matchedExistingCategory = remember(categoryInput, categoriesForType) {
        val clean = categoryInput.trim()
        if (clean.isEmpty()) null
        else categoriesForType.firstOrNull { it.name.equals(clean, ignoreCase = true) }
    }

    val isWillAutoCreateCategory = categoryInput.trim().isNotEmpty() && matchedExistingCategory == null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NiteniSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 16.dp)
            ) {
            // Sheet Title Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEditing) "Ubah Transaksi" else "Catat Transaksi",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NiteniInk
                )
                if (isEditing && onDelete != null) {
                    IconButton(
                        onClick = {
                            onDelete(editingTransaction!!.transaction.id)
                            onDismiss()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus transaksi",
                            tint = NiteniDanger
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Type Toggle Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(NiteniSurfaceSubtle)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TypeToggleSegment(
                    label = "Pengeluaran",
                    selected = type == TransactionType.EXPENSE,
                    activeBg = NiteniExpense,
                    activeText = Color.White,
                    onClick = {
                        type = TransactionType.EXPENSE
                        hasUserPickedType = true
                    },
                    modifier = Modifier.weight(1f)
                )
                TypeToggleSegment(
                    label = "Pemasukan",
                    selected = type == TransactionType.INCOME,
                    activeBg = NiteniIncome,
                    activeText = Color.White,
                    onClick = {
                        type = TransactionType.INCOME
                        hasUserPickedType = true
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Hero Nominal Input
            Text(
                text = "Nominal",
                style = MaterialTheme.typography.labelMedium,
                color = NiteniInkSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = rawAmount,
                onValueChange = { input ->
                    val digitsOnly = input.filter { it.isDigit() }.take(12)
                    rawAmount = digitsOnly.trimStart('0')
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (it.isFocused) scrollOnInputFocus(scrollToTop = true) },
                singleLine = true,
                placeholder = {
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                        color = NiteniInkMuted
                    )
                },
                prefix = {
                    Text(
                        text = "Rp ",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                        color = if (type == TransactionType.EXPENSE) NiteniExpense else NiteniIncome
                    )
                },
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (type == TransactionType.EXPENSE) NiteniExpense else NiteniIncome
                ),
                visualTransformation = remember { RupiahVisualTransformation() },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (type == TransactionType.EXPENSE) NiteniExpense else NiteniIncome,
                    unfocusedBorderColor = if (type == TransactionType.EXPENSE) NiteniExpense.copy(alpha = 0.35f) else NiteniIncome.copy(alpha = 0.35f),
                    focusedContainerColor = if (type == TransactionType.EXPENSE) NiteniExpenseSoft.copy(alpha = 0.45f) else NiteniIncomeSoft.copy(alpha = 0.45f),
                    unfocusedContainerColor = if (type == TransactionType.EXPENSE) NiteniExpenseSoft.copy(alpha = 0.35f) else NiteniIncomeSoft.copy(alpha = 0.35f)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // "Untuk Apa" + Autocomplete Suggestions
            Text(
                text = "Untuk Apa",
                style = MaterialTheme.typography.labelMedium,
                color = NiteniInkSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (it.isFocused) scrollOnInputFocus(scrollToTop = true) },
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Contoh: Jajan air mineral, Kopi susu...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NiteniInkMuted
                    )
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NiteniMaroon,
                    unfocusedBorderColor = NiteniBorder
                )
            )

            if (matchingSuggestions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    matchingSuggestions.forEach { suggestion ->
                        val swatch = CategoryCatalog.resolveColorSwatch(suggestion.categoryColorHex)
                        val chipText = if (rawAmount.isNotBlank()) {
                            "${suggestion.title} · ${suggestion.categoryName}"
                        } else {
                            "${suggestion.title} · ${CurrencyFormatter.formatRupiah(suggestion.amount)} · ${suggestion.categoryName}"
                        }
                        Surface(
                            shape = CircleShape,
                            color = swatch.backgroundColor,
                            border = BorderStroke(1.dp, swatch.foregroundTint.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    val wasAmountBlank = rawAmount.isBlank()
                                    title = suggestion.title
                                    if (wasAmountBlank) {
                                        rawAmount = suggestion.amount.toString()
                                    }
                                    if (!hasUserPickedType && wasAmountBlank) {
                                        type = suggestion.type
                                    }
                                    if (categoryInput.isBlank()) {
                                        categoryInput = suggestion.categoryName
                                    }
                                }
                        ) {
                            Text(
                                text = chipText,
                                style = MaterialTheme.typography.labelMedium,
                                color = NiteniInk,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Flexible Category Input (Type + Pick)
            Text(
                text = "Kategori",
                style = MaterialTheme.typography.labelMedium,
                color = NiteniInkSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = categoryInput,
                onValueChange = { categoryInput = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (it.isFocused) scrollOnInputFocus(scrollToTop = false) },
                singleLine = true,
                placeholder = {
                    Text(
                        text = if (categoriesForType.isEmpty()) {
                            "Ketik nama kategori (contoh: Makan, Gaji)"
                        } else {
                            "Ketik kategori baru atau pilih di bawah"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = NiteniInkMuted
                    )
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NiteniMaroon,
                    unfocusedBorderColor = NiteniBorder
                )
            )

            if (isWillAutoCreateCategory) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Kategori baru \"${categoryInput.trim()}\" akan dibuat otomatis dengan warna pastel.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NiteniIncome
                )
            }

            if (categoriesForType.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categoriesForType.forEach { cat ->
                        val isSelected = categoryInput.trim().equals(cat.name, ignoreCase = true)
                        val swatch = CategoryCatalog.resolveColorSwatch(cat.colorHex)
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) NiteniMaroon else swatch.backgroundColor.copy(alpha = 0.65f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) NiteniMaroon else NiteniBorder
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { categoryInput = cat.name }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = CategoryCatalog.resolveIcon(cat.iconName),
                                    contentDescription = null,
                                    tint = if (isSelected) NiteniCanvas else swatch.foregroundTint,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) NiteniCanvas else NiteniInk
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Date Picker Row
            Text(
                text = "Tanggal",
                style = MaterialTheme.typography.labelMedium,
                color = NiteniInkSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NiteniCanvas.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, NiteniBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showDatePicker = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = NiteniInkSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = DateMetricsCalculator.formatFullDateId(selectedDate),
                        style = MaterialTheme.typography.bodyLarge,
                        color = NiteniInk
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Optional Note
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { if (it.isFocused) scrollOnInputFocus(scrollToTop = false) },
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Catatan tambahan (opsional)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NiteniInkMuted
                    )
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NiteniMaroon,
                    unfocusedBorderColor = NiteniBorder
                )
            )
            }

            // Sticky Save Button Footer (always stays visible above the keyboard)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = NiteniSurface,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = NiteniDivider, thickness = 1.dp)
                    Button(
                        onClick = {
                            val millis = DateMetricsCalculator.localDateToSafeMillis(selectedDate)
                            onSave(
                                editingTransaction?.transaction?.id,
                                title,
                                amountValue,
                                type,
                                categoryInput,
                                millis,
                                note
                            )
                            onDismiss()
                        },
                        enabled = amountValue > 0L,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                            .height(52.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NiteniMaroon,
                            contentColor = Color.White,
                            disabledContainerColor = NiteniSurfaceSubtle,
                            disabledContentColor = NiteniInkMuted
                        )
                    ) {
                        Text(
                            text = if (isEditing) "Simpan Perubahan" else "Simpan Transaksi",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (amountValue > 0L) Color.White else NiteniInkMuted
                        )
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        NiteniDatePickerDialog(
            initialDate = selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = { pickedDate -> selectedDate = pickedDate }
        )
    }
}

@Composable
private fun TypeToggleSegment(
    label: String,
    selected: Boolean,
    activeBg: Color,
    activeText: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (selected) activeBg else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) activeText else NiteniInkSecondary
        )
    }
}
