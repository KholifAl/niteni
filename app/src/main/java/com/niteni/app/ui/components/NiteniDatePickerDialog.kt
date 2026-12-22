package com.niteni.app.ui.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.niteni.app.ui.theme.NiteniDivider
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniMaroon
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.util.DateMetricsCalculator
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NiteniDatePickerDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = DateMetricsCalculator.localDateToUtcPickerMillis(initialDate)
    )
    val pickerColors = DatePickerDefaults.colors(
        containerColor = NiteniSurface,
        titleContentColor = NiteniInkSecondary,
        headlineContentColor = NiteniInk,
        weekdayContentColor = NiteniInkSecondary,
        subheadContentColor = NiteniInkSecondary,
        navigationContentColor = NiteniInk,
        yearContentColor = NiteniInk,
        currentYearContentColor = NiteniInk,
        selectedYearContentColor = Color.White,
        selectedYearContainerColor = NiteniMaroon,
        dayContentColor = NiteniInk,
        selectedDayContentColor = Color.White,
        selectedDayContainerColor = NiteniMaroon,
        todayContentColor = NiteniMaroon,
        todayDateBorderColor = NiteniMaroon,
        dividerColor = NiteniDivider
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        colors = pickerColors,
        confirmButton = {
            Button(
                onClick = {
                    datePickerState.selectedDateMillis?.let { utcMillis ->
                        onConfirm(DateMetricsCalculator.utcPickerMillisToLocalDate(utcMillis))
                    }
                    onDismiss()
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NiteniMaroon,
                    contentColor = Color.White
                )
            ) {
                Text(text = "Pilih", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Batal", color = NiteniInkSecondary)
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            colors = pickerColors
        )
    }
}
