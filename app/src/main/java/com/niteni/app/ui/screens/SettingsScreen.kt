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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.niteni.app.R
import com.niteni.app.data.preferences.UserPreferences
import com.niteni.app.ui.components.UserAvatarBadge
import com.niteni.app.ui.theme.NiteniApricot
import com.niteni.app.ui.theme.NiteniApricotSoft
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
import com.niteni.app.ui.theme.NiteniMaroonBright
import com.niteni.app.ui.theme.NiteniMaroonDeep
import com.niteni.app.ui.theme.NiteniMaroonSoft
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.ui.viewmodel.DashboardPeriodMode
import com.niteni.app.ui.viewmodel.DashboardUiState
import com.niteni.app.util.DateMetricsCalculator

@Composable
fun SettingsScreen(
    dashboardState: DashboardUiState,
    userPreferences: UserPreferences,
    categoryCount: Int,
    totalTransactionCount: Int,
    onSelectDefaultPeriodMode: (DashboardPeriodMode) -> Unit,
    onTogglePrivacyMode: (Boolean) -> Unit,
    onToggleShowQuickActions: (Boolean) -> Unit,
    onUpdateUserName: (String) -> Unit,
    onPickProfilePhoto: () -> Unit,
    onRemoveProfilePhoto: () -> Unit,
    onOpenManageCategories: () -> Unit,
    onOpenExportReport: () -> Unit,
    onOpenBackupRestore: () -> Unit,
    onDeleteAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }

    val displayName = userPreferences.userName.trim().ifBlank { "Pengguna Niteni" }
    val lastBackupSubtitle = when {
        userPreferences.connectedDriveEmail != null && userPreferences.lastBackupMillis != null ->
            "Drive: ${userPreferences.connectedDriveEmail} · ${DateMetricsCalculator.formatBackupTimestampId(userPreferences.lastBackupMillis)}"
        userPreferences.connectedDriveEmail != null ->
            "Drive terhubung: ${userPreferences.connectedDriveEmail}"
        userPreferences.lastBackupMillis != null ->
            "Terakhir: ${DateMetricsCalculator.formatBackupTimestampId(userPreferences.lastBackupMillis)}"
        else ->
            "Lokal & Google Drive · Belum dicadangkan"
    }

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
                    text = "Kelola profil, privasi, kategori, laporan & cadangan data",
                    style = MaterialTheme.typography.bodySmall,
                    color = NiteniInkSecondary
                )
            }
        }

        // Hero Profile & Brand Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .clickable { showEditProfileDialog = true },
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
                            UserAvatarBadge(
                                photoPath = userPreferences.profilePhotoPath,
                                photoVersion = userPreferences.profilePhotoVersion,
                                userName = userPreferences.userName,
                                size = 56.dp,
                                onDarkSurface = true
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Niteni · Versi 1.0.0",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFFFE5EC)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.18f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Ubah Profil & Foto",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.logo_niteni_putih),
                                    contentDescription = "Logo Niteni",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 1: Tampilan & Privasi
        item {
            SettingsSectionLabel("Tampilan & Privasi")
            Spacer(modifier = Modifier.height(8.dp))
            SettingsGroupCard {
                // Mode Privasi Toggle Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTogglePrivacyMode(!userPreferences.isPrivacyMode) }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(NiteniLavenderSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VisibilityOff,
                                contentDescription = null,
                                tint = NiteniLavender,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Mode Privasi",
                                style = MaterialTheme.typography.titleSmall,
                                color = NiteniInk
                            )
                            Text(
                                text = "Sembunyikan saldo & nominal transaksi",
                                style = MaterialTheme.typography.bodySmall,
                                color = NiteniInkSecondary
                            )
                        }
                    }

                    Switch(
                        checked = userPreferences.isPrivacyMode,
                        onCheckedChange = onTogglePrivacyMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = NiteniMaroon,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = NiteniBorder
                        )
                    )
                }

                HorizontalDivider(
                    color = NiteniDivider,
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                // Aksi Cepat Toggle Row (default OFF)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleShowQuickActions(!userPreferences.showQuickActions) }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(NiteniApricotSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = NiteniMaroon,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Aksi Cepat",
                                style = MaterialTheme.typography.titleSmall,
                                color = NiteniInk
                            )
                            Text(
                                text = "Tampilkan pintasan cepat di halaman Beranda",
                                style = MaterialTheme.typography.bodySmall,
                                color = NiteniInkSecondary
                            )
                        }
                    }

                    Switch(
                        checked = userPreferences.showQuickActions,
                        onCheckedChange = onToggleShowQuickActions,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = NiteniMaroon,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = NiteniBorder
                        )
                    )
                }

                HorizontalDivider(
                    color = NiteniDivider,
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                // Mode Beranda Switcher Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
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

        // Section 2: Kelola & Laporan
        item {
            SettingsSectionLabel("Kelola & Laporan")
            Spacer(modifier = Modifier.height(8.dp))
            SettingsGroupCard {
                SettingsMenuRow(
                    icon = Icons.Rounded.Category,
                    iconBg = NiteniLavenderSoft,
                    iconTint = NiteniLavender,
                    title = "Kelola Kategori",
                    subtitle = "$categoryCount kategori aktif · Tambah, ubah & hapus",
                    onClick = onOpenManageCategories
                )

                HorizontalDivider(
                    color = NiteniDivider,
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                SettingsMenuRow(
                    icon = Icons.Rounded.PictureAsPdf,
                    iconBg = NiteniMaroonSoft,
                    iconTint = NiteniMaroon,
                    title = "Unduh Laporan",
                    subtitle = "Simpan atau bagikan laporan PDF & Excel",
                    onClick = onOpenExportReport
                )
            }
        }

        // Section 3: Cadangan & Data
        item {
            SettingsSectionLabel("Cadangan & Data")
            Spacer(modifier = Modifier.height(8.dp))
            SettingsGroupCard {
                SettingsMenuRow(
                    icon = Icons.Rounded.CloudUpload,
                    iconBg = NiteniIncomeSoft,
                    iconTint = NiteniIncome,
                    title = "Backup & Restore JSON",
                    subtitle = lastBackupSubtitle,
                    onClick = onOpenBackupRestore
                )

                HorizontalDivider(
                    color = NiteniDivider,
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                SettingsMenuRow(
                    icon = Icons.Rounded.DeleteForever,
                    iconBg = NiteniExpenseSoft,
                    iconTint = NiteniDanger,
                    title = "Hapus Semua Data",
                    subtitle = "Hapus seluruh transaksi & kategori tersimpan",
                    titleColor = NiteniDanger,
                    onClick = { showDeleteAllDialog = true }
                )
            }
        }

        // Section 4: Informasi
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(NiteniIncomeSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = NiteniIncome,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Penyimpanan Lokal & Privat",
                            style = MaterialTheme.typography.titleSmall,
                            color = NiteniInk
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$categoryCount kategori · $totalTransactionCount total transaksi tersimpan aman di perangkatmu.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NiteniInkSecondary
                        )
                    }
                }
            }
        }
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            currentName = userPreferences.userName,
            photoPath = userPreferences.profilePhotoPath,
            photoVersion = userPreferences.profilePhotoVersion,
            onDismiss = { showEditProfileDialog = false },
            onPickPhoto = onPickProfilePhoto,
            onRemovePhoto = onRemoveProfilePhoto,
            onSaveName = { newName ->
                onUpdateUserName(newName)
                showEditProfileDialog = false
            }
        )
    }

    if (showDeleteAllDialog) {
        DeleteAllDataConfirmDialog(
            totalTransactionCount = totalTransactionCount,
            onDismiss = { showDeleteAllDialog = false },
            onConfirmDeleteAll = {
                showDeleteAllDialog = false
                onDeleteAllData()
            }
        )
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = NiteniInkSecondary,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun SettingsGroupCard(
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = NiteniSurface,
        border = BorderStroke(1.dp, NiteniBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun SettingsMenuRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    titleColor: Color = NiteniInk,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(13.dp))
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
                color = titleColor
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = NiteniInkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = NiteniInkMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun EditProfileDialog(
    currentName: String,
    photoPath: String?,
    photoVersion: Long,
    onDismiss: () -> Unit,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onSaveName: (String) -> Unit
) {
    var nameInput by remember(currentName) { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NiteniSurface,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = "Profil Pengguna",
                style = MaterialTheme.typography.headlineSmall,
                color = NiteniInk
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                UserAvatarBadge(
                    photoPath = photoPath,
                    photoVersion = photoVersion,
                    userName = nameInput,
                    size = 84.dp,
                    onDarkSurface = false,
                    onClick = onPickPhoto
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onPickPhoto,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, NiteniMaroon.copy(alpha = 0.4f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = NiteniMaroon
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (photoPath != null) "Ganti Foto" else "Pilih Foto",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    if (photoPath != null) {
                        TextButton(onClick = onRemovePhoto) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = NiteniDanger,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Hapus",
                                style = MaterialTheme.typography.labelMedium,
                                color = NiteniDanger
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Nama Sapaan",
                        style = MaterialTheme.typography.labelMedium,
                        color = NiteniInkSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 32) nameInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "Masukkan nama panggilanmu",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NiteniInkMuted
                            )
                        },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NiteniMaroon,
                            unfocusedBorderColor = NiteniBorder
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveName(nameInput) },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NiteniMaroon,
                    contentColor = Color.White
                )
            ) {
                Text("Simpan", color = Color.White)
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
private fun DeleteAllDataConfirmDialog(
    totalTransactionCount: Int,
    onDismiss: () -> Unit,
    onConfirmDeleteAll: () -> Unit
) {
    var isConfirmed by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NiteniSurface,
        shape = RoundedCornerShape(26.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(NiteniExpenseSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = NiteniDanger,
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        title = {
            Text(
                text = "Hapus Semua Data?",
                style = MaterialTheme.typography.headlineSmall,
                color = NiteniInk
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Seluruh $totalTransactionCount catatan transaksi dan semua kategori akan dihapus permanen. Disarankan melakukan Backup JSON terlebih dahulu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NiteniInkSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { isConfirmed = !isConfirmed }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isConfirmed,
                        onCheckedChange = { isConfirmed = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = NiteniDanger,
                            checkmarkColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Saya paham data yang dihapus tidak dapat dikembalikan.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = NiteniInk
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmDeleteAll,
                enabled = isConfirmed,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NiteniDanger,
                    contentColor = Color.White,
                    disabledContainerColor = NiteniSurfaceSubtle,
                    disabledContentColor = NiteniInkMuted
                )
            ) {
                Text(
                    text = "Hapus Semua",
                    color = if (isConfirmed) Color.White else NiteniInkMuted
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
