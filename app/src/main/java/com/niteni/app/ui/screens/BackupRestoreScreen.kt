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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniCanvas
import com.niteni.app.ui.theme.NiteniDanger
import com.niteni.app.ui.theme.NiteniDivider
import com.niteni.app.ui.theme.NiteniExpenseSoft
import com.niteni.app.ui.theme.NiteniIncome
import com.niteni.app.ui.theme.NiteniIncomeSoft
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkMuted
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniLavender
import com.niteni.app.ui.theme.NiteniLavenderSoft
import com.niteni.app.ui.theme.NiteniMaroon
import com.niteni.app.ui.theme.NiteniMaroonSoft
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.util.DateMetricsCalculator
import com.niteni.app.util.DriveBackupFile
import com.niteni.app.util.GoogleDriveBackupClient

@Composable
fun BackupRestoreScreen(
    categoryCount: Int,
    totalTransactionCount: Int,
    lastBackupMillis: Long?,
    connectedDriveEmail: String?,
    connectedDriveName: String?,
    driveBackups: List<DriveBackupFile>,
    isLoadingDriveBackups: Boolean,
    driveErrorMessage: String?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onConnectGoogleDrive: () -> Unit,
    onDisconnectGoogleDrive: () -> Unit,
    onRefreshDriveBackups: () -> Unit,
    onBackupToGoogleDrive: () -> Unit,
    onRestoreFromDriveFile: (DriveBackupFile) -> Unit,
    onSaveBackupJson: () -> Unit,
    onRestoreFromJson: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDriveConnected = !connectedDriveEmail.isNullOrBlank()
    val lastBackupLabel = lastBackupMillis?.let {
        DateMetricsCalculator.formatBackupTimestampId(it)
    } ?: "Belum pernah dicadangkan"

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
                text = "Backup & Restore",
                style = MaterialTheme.typography.titleLarge,
                color = NiteniInk
            )

            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isBusy) {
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
            // 1. Data Status Card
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
                            text = "Status Data Lokal",
                            style = MaterialTheme.typography.titleMedium,
                            color = NiteniInk
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$categoryCount kategori · $totalTransactionCount transaksi tercatat",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NiteniInkSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = NiteniCanvas,
                            border = BorderStroke(1.dp, NiteniBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Backup terakhir",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NiteniInkSecondary
                                )
                                Text(
                                    text = lastBackupLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (lastBackupMillis != null) NiteniIncome else NiteniInkMuted
                                )
                            }
                        }
                    }
                }
            }

            // 2. Google Drive Account Card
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
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isDriveConnected) NiteniIncomeSoft else NiteniMaroonSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isDriveConnected) Icons.Rounded.CloudDone else Icons.Rounded.AccountCircle,
                                        contentDescription = null,
                                        tint = if (isDriveConnected) NiteniIncome else NiteniMaroon,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Akun Google Drive",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NiteniInk
                                    )
                                    Text(
                                        text = if (isDriveConnected) {
                                            connectedDriveEmail.orEmpty()
                                        } else {
                                            "Sambungkan untuk backup & restore cloud"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NiteniInkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (isDriveConnected) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(NiteniIncomeSoft)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Terhubung",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NiteniIncome,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        if (!isDriveConnected) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Backup disimpan aman di folder privat aplikasi pada Google Drive milikmu sehingga mudah dipulihkan kapan saja.",
                                style = MaterialTheme.typography.bodySmall,
                                color = NiteniInkSecondary
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onConnectGoogleDrive,
                                enabled = !isBusy,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NiteniMaroon,
                                    contentColor = Color.White,
                                    disabledContainerColor = NiteniSurfaceSubtle,
                                    disabledContentColor = NiteniInkMuted
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Sambungkan Akun Google Drive",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (!isBusy) Color.White else NiteniInkMuted
                                )
                            }
                        } else {
                            if (!connectedDriveName.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Masuk sebagai $connectedDriveName",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NiteniInkMuted
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = onBackupToGoogleDrive,
                                enabled = !isBusy,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NiteniMaroon,
                                    contentColor = Color.White,
                                    disabledContainerColor = NiteniSurfaceSubtle,
                                    disabledContentColor = NiteniInkMuted
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudUpload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Backup ke Google Drive",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (!isBusy) Color.White else NiteniInkMuted
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onRefreshDriveBackups,
                                    enabled = !isBusy && !isLoadingDriveBackups,
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, NiteniBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = NiteniInk
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Muat Ulang",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }

                                TextButton(
                                    onClick = onDisconnectGoogleDrive,
                                    enabled = !isBusy,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = NiteniDanger,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Putuskan",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NiteniDanger
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Restore from Google Drive Card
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
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(NiteniIncomeSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Restore,
                                    contentDescription = null,
                                    tint = NiteniIncome,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Restore dari Google Drive",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NiteniInk
                                )
                                Text(
                                    text = "Daftar backup yang tersimpan di akun Drive",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NiteniInkSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        when {
                            !isDriveConnected -> {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = NiteniCanvas,
                                    border = BorderStroke(1.dp, NiteniBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "Sambungkan akun Google Drive terlebih dahulu untuk melihat daftar backup.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NiteniInkSecondary
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        OutlinedButton(
                                            onClick = onConnectGoogleDrive,
                                            enabled = !isBusy,
                                            shape = CircleShape,
                                            border = BorderStroke(1.dp, NiteniMaroon.copy(alpha = 0.4f)),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = NiteniMaroon
                                            )
                                        ) {
                                            Text(
                                                text = "Sambungkan",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                            }

                            isLoadingDriveBackups -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = NiteniMaroon
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Memeriksa daftar backup di Google Drive...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NiteniInkSecondary
                                    )
                                }
                            }

                            !driveErrorMessage.isNullOrBlank() -> {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = NiteniExpenseSoft,
                                    border = BorderStroke(1.dp, NiteniDanger.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp)
                                    ) {
                                        Text(
                                            text = driveErrorMessage,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NiteniDanger
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        TextButton(
                                            onClick = onRefreshDriveBackups,
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text(
                                                text = "Coba Lagi",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = NiteniMaroon
                                            )
                                        }
                                    }
                                }
                            }

                            driveBackups.isEmpty() -> {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = NiteniCanvas,
                                    border = BorderStroke(1.dp, NiteniBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Belum ada backup di Google Drive untuk akun ini. Ketuk \"Backup ke Google Drive\" di atas untuk membuat cadangan pertama.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NiteniInkSecondary,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }

                            else -> {
                                val latestDriveBackupText = DateMetricsCalculator.formatBackupTimestampId(
                                    driveBackups.first().modifiedTimeMillis
                                )
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = NiteniIncomeSoft.copy(alpha = 0.65f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Backup Drive terakhir",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NiteniInkSecondary
                                        )
                                        Text(
                                            text = latestDriveBackupText,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = NiteniIncome
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                driveBackups.forEachIndexed { index, file ->
                                    DriveBackupRowItem(
                                        file = file,
                                        isLatest = index == 0,
                                        enabled = !isBusy,
                                        onRestoreClick = { onRestoreFromDriveFile(file) }
                                    )
                                    if (index < driveBackups.lastIndex) {
                                        HorizontalDivider(
                                            color = NiteniDivider,
                                            thickness = 1.dp,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Local JSON Backup & Restore Card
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
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(NiteniMaroonSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = null,
                                    tint = NiteniMaroon,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Backup & Restore Lokal (JSON)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NiteniInk
                                )
                                Text(
                                    text = "Simpan atau pulihkan file cadangan .json di perangkat",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NiteniInkSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedButton(
                            onClick = onSaveBackupJson,
                            enabled = !isBusy,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, NiteniMaroon.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = NiteniSurface,
                                contentColor = NiteniMaroon
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Simpan File JSON ke Perangkat",
                                style = MaterialTheme.typography.labelLarge,
                                color = NiteniMaroon
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = onRestoreFromJson,
                            enabled = !isBusy,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, NiteniIncome.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = NiteniSurface,
                                contentColor = NiteniIncome
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Restore,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Pilih File Backup JSON Lokal",
                                style = MaterialTheme.typography.labelLarge,
                                color = NiteniIncome
                            )
                        }
                    }
                }
            }

            // 5. Info Tip Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = NiteniSurface,
                    border = BorderStroke(1.dp, NiteniBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(NiteniLavenderSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = NiteniLavender,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Backup Google Drive disimpan di folder aplikasi privat (App Data) sehingga tidak memenuhi folder utama Drive-mu. Kamu tetap bisa menggunakan file JSON lokal kapan pun dibutuhkan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NiteniInkSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DriveBackupRowItem(
    file: DriveBackupFile,
    isLatest: Boolean,
    enabled: Boolean,
    onRestoreClick: () -> Unit
) {
    val dateText = DateMetricsCalculator.formatBackupTimestampId(file.modifiedTimeMillis)
    val sizeText = GoogleDriveBackupClient.formatFileSize(file.sizeBytes)
    val metaText = if (sizeText.isNotEmpty()) "${file.name} · $sizeText" else file.name

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.titleSmall,
                    color = NiteniInk
                )
                if (isLatest) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(NiteniIncomeSoft)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Terbaru",
                            style = MaterialTheme.typography.labelSmall,
                            color = NiteniIncome,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = metaText,
                style = MaterialTheme.typography.bodySmall,
                color = NiteniInkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Button(
            onClick = onRestoreClick,
            enabled = enabled,
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NiteniIncome,
                contentColor = Color.White,
                disabledContainerColor = NiteniSurfaceSubtle,
                disabledContentColor = NiteniInkMuted
            )
        ) {
            Text(
                text = "Pulihkan",
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) Color.White else NiteniInkMuted
            )
        }
    }
}
