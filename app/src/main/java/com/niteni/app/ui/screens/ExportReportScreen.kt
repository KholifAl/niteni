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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.niteni.app.ui.components.MonthSelectorHeader
import com.niteni.app.ui.components.NiteniDatePickerDialog
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniCanvas
import com.niteni.app.ui.theme.NiteniIncome
import com.niteni.app.ui.theme.NiteniIncomeSoft
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkMuted
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniMaroon
import com.niteni.app.ui.theme.NiteniMaroonSoft
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.ui.viewmodel.DashboardPeriodMode
import com.niteni.app.ui.viewmodel.DashboardUiState
import com.niteni.app.util.CurrencyFormatter
import com.niteni.app.util.ExportFormat
import com.niteni.app.util.ExportReportRequest
import com.niteni.app.util.TransactionReportExporter
import java.time.LocalDate

@Composable
fun ExportReportScreen(
    dashboardState: DashboardUiState,
    isExporting: Boolean,
    onBack: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onSaveReport: (ExportReportRequest, ExportFormat) -> Unit,
    onShareReport: (ExportReportRequest, ExportFormat) -> Unit,
    modifier: Modifier = Modifier
) {
    var exportMode by remember { mutableStateOf(DashboardPeriodMode.MONTHLY) }
    var showDatePicker by remember { mutableStateOf(false) }

    val activeRequest = remember(dashboardState, exportMode) {
        if (exportMode == DashboardPeriodMode.DAILY) {
            ExportReportRequest(
                title = "Laporan Harian",
                periodLabel = dashboardState.dateLabel,
                fileBaseName = TransactionReportExporter.buildExportFileBaseName(dashboardState.dateLabel),
                transactions = dashboardState.dailyTransactions,
                totalIncome = dashboardState.dailyTotalIncome,
                totalExpense = dashboardState.dailyTotalExpense,
                netBalance = dashboardState.dailyNetBalance
            )
        } else {
            ExportReportRequest(
                title = "Laporan Bulanan",
                periodLabel = dashboardState.monthLabel,
                fileBaseName = TransactionReportExporter.buildExportFileBaseName(dashboardState.monthLabel),
                transactions = dashboardState.monthTransactions,
                totalIncome = dashboardState.totalIncome,
                totalExpense = dashboardState.totalExpense,
                netBalance = dashboardState.netBalance
            )
        }
    }
    val hasData = activeRequest.transactions.isNotEmpty()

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
                text = "Unduh Laporan",
                style = MaterialTheme.typography.titleLarge,
                color = NiteniInk
            )

            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isExporting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = NiteniMaroon
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 6.dp,
                bottom = 40.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = NiteniSurface,
                    border = BorderStroke(1.dp, NiteniBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Pilih Periode Laporan",
                            style = MaterialTheme.typography.headlineSmall,
                            color = NiteniInk
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Simpan ke perangkat atau bagikan langsung dalam format PDF & Excel",
                            style = MaterialTheme.typography.bodySmall,
                            color = NiteniInkSecondary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .background(NiteniSurfaceSubtle)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            listOf(DashboardPeriodMode.MONTHLY, DashboardPeriodMode.DAILY).forEach { mode ->
                                val selected = exportMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .background(if (selected) NiteniMaroon else Color.Transparent)
                                        .clickable { exportMode = mode }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Laporan ${mode.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else NiteniInkSecondary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (exportMode == DashboardPeriodMode.DAILY) {
                            MonthSelectorHeader(
                                monthLabel = dashboardState.dateLabel,
                                onPreviousMonth = onPreviousDay,
                                onNextMonth = onNextDay,
                                onLabelClick = { showDatePicker = true },
                                previousContentDescription = "Hari sebelumnya",
                                nextContentDescription = "Hari berikutnya"
                            )
                        } else {
                            MonthSelectorHeader(
                                monthLabel = dashboardState.monthLabel,
                                onPreviousMonth = onPreviousMonth,
                                onNextMonth = onNextMonth
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = NiteniCanvas,
                            border = BorderStroke(1.dp, NiteniBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (hasData) {
                                        "${activeRequest.transactions.size} transaksi siap diunduh"
                                    } else {
                                        "Belum ada transaksi pada periode ini"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (hasData) NiteniInk else NiteniInkMuted
                                )
                                if (hasData) {
                                    Text(
                                        text = CurrencyFormatter.formatRupiahMasked(
                                            activeRequest.netBalance,
                                            dashboardState.isPrivacyMode
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NiteniMaroon
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        ExportFormatCard(
                            title = "Download PDF",
                            subtitle = "Laporan rapi siap baca & cetak (.pdf)",
                            icon = Icons.Rounded.PictureAsPdf,
                            iconTint = NiteniMaroon,
                            iconBg = NiteniMaroonSoft,
                            primaryLabel = "Simpan PDF",
                            enabled = hasData && !isExporting,
                            onSaveClick = { onSaveReport(activeRequest, ExportFormat.PDF) },
                            onShareClick = { onShareReport(activeRequest, ExportFormat.PDF) }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        ExportFormatCard(
                            title = "Download Excel (.xlsx)",
                            subtitle = "Tabel data untuk Microsoft Excel & Sheets",
                            icon = Icons.Rounded.TableChart,
                            iconTint = NiteniIncome,
                            iconBg = NiteniIncomeSoft,
                            primaryLabel = "Simpan Excel",
                            enabled = hasData && !isExporting,
                            onSaveClick = { onSaveReport(activeRequest, ExportFormat.EXCEL) },
                            onShareClick = { onShareReport(activeRequest, ExportFormat.EXCEL) }
                        )
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        NiteniDatePickerDialog(
            initialDate = dashboardState.selectedDate,
            onDismiss = { showDatePicker = false },
            onConfirm = onSelectDate
        )
    }
}

@Composable
private fun ExportFormatCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    primaryLabel: String,
    enabled: Boolean,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = NiteniCanvas,
        border = BorderStroke(1.dp, NiteniBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = NiteniInk,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = NiteniInkSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSaveClick,
                    enabled = enabled,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NiteniMaroon,
                        contentColor = Color.White,
                        disabledContainerColor = NiteniSurfaceSubtle,
                        disabledContentColor = NiteniInkMuted
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = primaryLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (enabled) Color.White else NiteniInkMuted
                    )
                }

                OutlinedButton(
                    onClick = onShareClick,
                    enabled = enabled,
                    shape = CircleShape,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (enabled) NiteniMaroon.copy(alpha = 0.35f) else NiteniSurfaceSubtle
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = NiteniSurface,
                        contentColor = NiteniMaroon,
                        disabledContentColor = NiteniInkMuted
                    ),
                    modifier = Modifier.weight(0.85f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Bagikan",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (enabled) NiteniMaroon else NiteniInkMuted
                    )
                }
            }
        }
    }
}
