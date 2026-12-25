package com.niteni.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.niteni.app.ui.theme.NiteniMaroon
import com.niteni.app.ui.theme.NiteniMaroonSoft
import com.niteni.app.util.ProfilePhotoStorage
import com.niteni.app.util.UserInitialsFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun UserAvatarBadge(
    photoPath: String?,
    photoVersion: Long,
    userName: String = "",
    size: Dp,
    onDarkSurface: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val bitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = photoPath,
        key2 = photoVersion
    ) {
        value = withContext(Dispatchers.IO) {
            ProfilePhotoStorage.loadProfileBitmap(photoPath)
        }
    }

    val containerColor = if (onDarkSurface) {
        Color.White.copy(alpha = 0.20f)
    } else {
        NiteniMaroonSoft
    }
    val borderStroke = if (onDarkSurface) {
        BorderStroke(1.5.dp, Color.White.copy(alpha = 0.42f))
    } else {
        BorderStroke(1.5.dp, NiteniMaroon.copy(alpha = 0.25f))
    }
    val textColor = if (onDarkSurface) Color.White else NiteniMaroon
    val initials = UserInitialsFormatter.fromName(userName)
    val fontSizeSp = (if (initials.length > 1) size.value * 0.34f else size.value * 0.40f).sp

    Surface(
        shape = CircleShape,
        color = containerColor,
        border = borderStroke,
        shadowElevation = if (onDarkSurface) 0.dp else 1.dp,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = "Foto Profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = fontSizeSp,
                        lineHeight = fontSizeSp * 1.15f,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    ),
                    color = textColor,
                    maxLines = 1
                )
            }
        }
    }
}
