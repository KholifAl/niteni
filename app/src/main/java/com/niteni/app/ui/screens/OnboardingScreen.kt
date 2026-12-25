package com.niteni.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.niteni.app.R
import com.niteni.app.ui.components.UserAvatarBadge
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniCanvas
import com.niteni.app.ui.theme.NiteniDanger
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkMuted
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniMaroon
import com.niteni.app.ui.theme.NiteniMaroonSoft
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.util.UserInitialsFormatter

@Composable
fun OnboardingScreen(
    profilePhotoPath: String?,
    profilePhotoVersion: Long,
    onPickProfilePhoto: () -> Unit,
    onRemoveProfilePhoto: () -> Unit,
    onComplete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var nameInput by rememberSaveable { mutableStateOf("") }
    val trimmedName = nameInput.trim()
    val canContinue = trimmedName.isNotEmpty()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NiteniCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Top Brand Logo
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = NiteniSurface,
            border = BorderStroke(1.dp, NiteniBorder),
            shadowElevation = 2.dp,
            modifier = Modifier.size(56.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(11.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_niteni_warna),
                    contentDescription = "Logo Niteni",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = CircleShape,
            color = NiteniMaroonSoft
        ) {
            Text(
                text = "Selamat Datang di Niteni",
                style = MaterialTheme.typography.labelMedium,
                color = NiteniMaroon,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Yuk, kenalan dulu!",
            style = MaterialTheme.typography.headlineLarge,
            color = NiteniInk,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Masukkan namamu untuk mulai mencatat keuangan. Foto profil bersifat opsional dan akan menampilkan inisial namamu jika kosong.",
            style = MaterialTheme.typography.bodyMedium,
            color = NiteniInkSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Profile Setup Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = NiteniSurface,
            border = BorderStroke(1.dp, NiteniBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(116.dp),
                    contentAlignment = Alignment.Center
                ) {
                    UserAvatarBadge(
                        photoPath = profilePhotoPath,
                        photoVersion = profilePhotoVersion,
                        userName = nameInput,
                        size = 112.dp,
                        onDarkSurface = false,
                        onClick = onPickProfilePhoto
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(NiteniMaroon)
                            .border(2.dp, Color.White, CircleShape)
                            .clickable(onClick = onPickProfilePhoto),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = "Pilih foto profil",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = when {
                        profilePhotoPath != null -> "Foto profil dipilih"
                        trimmedName.isNotEmpty() -> "Foto opsional · Menggunakan inisial \"${UserInitialsFormatter.fromName(nameInput)}\""
                        else -> "Foto opsional · Otomatis memakai inisial namamu"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = NiteniInkSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onPickProfilePhoto,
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
                            text = if (profilePhotoPath != null) "Ganti Foto" else "Pilih Foto (Opsional)",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    if (profilePhotoPath != null) {
                        TextButton(onClick = onRemoveProfilePhoto) {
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

                Spacer(modifier = Modifier.height(22.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Nama Kamu",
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
                                text = "Contoh: Budi Santoso",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NiteniInkMuted
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (canContinue) {
                                    onComplete(trimmedName)
                                }
                            }
                        ),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NiteniMaroon,
                            unfocusedBorderColor = NiteniBorder
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Nama ini akan muncul di sapaan beranda dan halaman profil.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NiteniInkMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { onComplete(trimmedName) },
            enabled = canContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = NiteniMaroon,
                contentColor = Color.White,
                disabledContainerColor = NiteniSurfaceSubtle,
                disabledContentColor = NiteniInkMuted
            )
        ) {
            Text(
                text = "Mulai Menggunakan Niteni",
                style = MaterialTheme.typography.labelLarge,
                color = if (canContinue) Color.White else NiteniInkMuted
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
