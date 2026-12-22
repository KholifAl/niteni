package com.niteni.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniCanvas
import com.niteni.app.ui.theme.NiteniExpense
import com.niteni.app.ui.theme.NiteniExpenseSoft
import com.niteni.app.ui.theme.NiteniIncome
import com.niteni.app.ui.theme.NiteniIncomeSoft
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkMuted
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.util.ExportFormat
import com.niteni.app.util.ExportReportRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportReportBottomSheet(
    primaryRequest: ExportReportRequest,
    unfilteredRequest: ExportReportRequest? = null,
    isExporting: Boolean,
    onDismiss: () -> Unit,
    onSaveToDevice: (ExportReportRequest, ExportFormat) -> Unit,
    onShareFile: (ExportReportRequest, ExportFormat) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var useFilteredScope by remember(primaryRequest, unfilteredRequest) {
        mutableStateOf(true)
    }

    val activeRequest = if (useFilteredScope || unfilteredRequest == null) {
        primaryRequest
    } else {
        unfilteredRequest
    }
    val hasData = activeRequest.transactions.isNotEmpty()

    ModalBottomSheet(
        onDismissRequest = { if (!isExporting) onDismiss() },
        sheetState = sheetState,
        containerColor = NiteniSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Export Laporan",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NiteniInk
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val summaryLine = buildString {
                        append(activeRequest.periodLabel)
                        if (!activeRequest.filterSubtitle.isNullOrBlank()) {
                            append(" · ")
                            append(activeRequest.filterSubtitle)
                        }
                        append(" · ")
                        append("${activeRequest.transactions.size} transaksi")
                    }
                    Text(
                        text = summaryLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = NiteniInkSecondary
                    )
                }

                if (isExporting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = NiteniInk
                    )
                }
            }

            if (unfilteredRequest != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(NiteniSurfaceSubtle)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    ScopeOptionPill(
                        label = "Sesuai Filter (${primaryRequest.transactions.size})",
                        selected = useFilteredScope,
                        onClick = { useFilteredScope = true },
                        modifier = Modifier.weight(1f)
                    )
                    ScopeOptionPill(
                        label = "Semua Bulan Ini (${unfilteredRequest.transactions.size})",
                        selected = !useFilteredScope,
                        onClick = { useFilteredScope = false },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!hasData) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NiteniCanvas,
                    border = BorderStroke(1.dp, NiteniBorder)
                ) {
                    Text(
                        text = "Belum ada transaksi pada periode ini untuk di-export.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NiteniInkSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            ExportFormatCard(
                title = "Export ke PDF",
                subtitle = "Laporan rapi siap baca & cetak (.pdf)",
                icon = Icons.Rounded.PictureAsPdf,
                iconTint = NiteniExpense,
                iconBg = NiteniExpenseSoft,
                enabled = hasData && !isExporting,
                onSaveClick = { onSaveToDevice(activeRequest, ExportFormat.PDF) },
                onShareClick = { onShareFile(activeRequest, ExportFormat.PDF) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            ExportFormatCard(
                title = "Export ke Excel (.xlsx)",
                subtitle = "Tabel data untuk Microsoft Excel & Sheets",
                icon = Icons.Rounded.TableChart,
                iconTint = NiteniIncome,
                iconBg = NiteniIncomeSoft,
                enabled = hasData && !isExporting,
                onSaveClick = { onSaveToDevice(activeRequest, ExportFormat.EXCEL) },
                onShareClick = { onShareFile(activeRequest, ExportFormat.EXCEL) }
            )
        }
    }
}

@Composable
private fun ExportFormatCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    enabled: Boolean,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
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
                        .size(40.dp)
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
                        containerColor = NiteniInk,
                        contentColor = NiteniCanvas,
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
                        text = "Simpan",
                        color = if (enabled) NiteniCanvas else NiteniInkMuted
                    )
                }

                OutlinedButton(
                    onClick = onShareClick,
                    enabled = enabled,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (enabled) NiteniBorder else NiteniSurfaceSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = NiteniSurface,
                        contentColor = NiteniInk,
                        disabledContentColor = NiteniInkMuted
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Bagikan",
                        color = if (enabled) NiteniInk else NiteniInkMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun ScopeOptionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (selected) NiteniInk else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color.White else NiteniInkSecondary
        )
    }
}
