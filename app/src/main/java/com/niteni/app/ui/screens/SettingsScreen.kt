package com.niteni.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.niteni.app.R
import com.niteni.app.ui.components.MascotMood
import com.niteni.app.ui.components.MonthSelectorHeader
import com.niteni.app.ui.components.NiteniDatePickerDialog
import com.niteni.app.ui.components.NiteniMascot
import com.niteni.app.ui.theme.NiteniApricot
import com.niteni.app.ui.theme.NiteniApricotSoft
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniCanvas
import com.niteni.app.ui.theme.NiteniIncome
import com.niteni.app.ui.theme.NiteniIncomeSoft
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkMuted
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniLavender
import com.niteni.app.ui.theme.NiteniLavenderSoft
import com.niteni.app.ui.theme.NiteniMaroon
import com.niteni.app.ui.theme.NiteniMaroonBright
import com.niteni.app.ui.theme.NiteniMaroonDeep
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
fun SettingsScreen(
    dashboardState: DashboardUiState,
    categoryCount: Int,
    isExporting: Boolean,
    onSelectDefaultPeriodMode: (DashboardPeriodMode) -> Unit,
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
        // Header
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Pengaturan",
                    style = MaterialTheme.typography.headlineLarge,
                    color = NiteniInk
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Unduh laporan keuangan & kelola preferensi Niteni",
                    style = MaterialTheme.typography.bodySmall,
                    color = NiteniInkSecondary
                )
            }
        }

        // Maroon Brand Showcase Card with logo_niteni_putih & Cute Smiling Mascot
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = NiteniMaroon,
                shadowElevation = 3.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(NiteniMaroonBright, NiteniMaroon, NiteniMaroonDeep)
                            )
                        )
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = NiteniApricot.copy(alpha = 0.14f),
                            radius = size.width * 0.30f,
                            center = Offset(size.width * 0.88f, size.height * 0.22f)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .padding(9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.logo_niteni_putih),
                                    contentDescription = "Logo Niteni Putih",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Niteni",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "Keuangan rapi & terukur",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFFFE5EC)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f))
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "Versi 1.0.0",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        NiteniMascot(
                            mood = MascotMood.HAPPY,
                            size = 60.dp,
                            onDarkSurface = true
                        )
                    }
                }
            }
        }

        // Export Laporan Section (PDF & Excel moved here)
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Unduh Laporan",
                                style = MaterialTheme.typography.headlineSmall,
                                color = NiteniInk
                            )
                            Text(
                                text = "Simpan atau bagikan dalam format PDF & Excel",
                                style = MaterialTheme.typography.bodySmall,
                                color = NiteniInkSecondary
                            )
                        }
                        if (isExporting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = NiteniMaroon
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Period Mode Switcher (Bulanan | Harian)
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

                    // Live Preview Summary Bar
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
                                    text = CurrencyFormatter.formatRupiah(activeRequest.netBalance),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NiteniMaroon
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // PDF Card
                    ExportActionCard(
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

                    // Excel Card
                    ExportActionCard(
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

        // Preferensi & Info Section (Ref 2 layered card style)
        item {
            Text(
                text = "Preferensi & Informasi",
                style = MaterialTheme.typography.headlineSmall,
                color = NiteniInk
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = NiteniSurface,
                border = BorderStroke(1.dp, NiteniBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(NiteniApricotSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = NiteniMaroon,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Mode Beranda",
                                style = MaterialTheme.typography.titleSmall,
                                color = NiteniInk
                            )
                            Text(
                                text = "Tampilan harian atau bulanan",
                                style = MaterialTheme.typography.bodySmall,
                                color = NiteniInkSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(NiteniSurfaceSubtle)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        DashboardPeriodMode.entries.forEach { mode ->
                            val selected = dashboardState.periodMode == mode
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) NiteniMaroon else Color.Transparent)
                                    .clickable { onSelectDefaultPeriodMode(mode) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White else NiteniInkSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            SettingsInfoCard(
                icon = Icons.Rounded.Category,
                iconBg = NiteniLavenderSoft,
                iconTint = NiteniLavender,
                title = "Ringkasan Data",
                subtitle = "$categoryCount kategori aktif · ${dashboardState.monthTransactions.size} transaksi di ${dashboardState.monthLabel}"
            )
        }

        item {
            SettingsInfoCard(
                icon = Icons.Rounded.Lock,
                iconBg = NiteniIncomeSoft,
                iconTint = NiteniIncome,
                title = "Penyimpanan Lokal & Privat",
                subtitle = "Semua catatan keuangan tersimpan 100% offline dan aman di perangkatmu."
            )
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
private fun ExportActionCard(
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

@Composable
private fun SettingsInfoCard(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = NiteniSurface,
        border = BorderStroke(1.dp, NiteniBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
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
                    style = MaterialTheme.typography.titleSmall,
                    color = NiteniInk
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = NiteniInkSecondary
                )
            }
        }
    }
}
