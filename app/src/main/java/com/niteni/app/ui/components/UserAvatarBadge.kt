package com.niteni.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.niteni.app.R
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniSurface
import com.niteni.app.util.ProfilePhotoStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun UserAvatarBadge(
    photoPath: String?,
    photoVersion: Long,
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
        Color.White.copy(alpha = 0.16f)
    } else {
        NiteniSurface
    }
    val borderStroke = if (onDarkSurface) {
        BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f))
    } else {
        BorderStroke(1.dp, NiteniBorder)
    }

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
                    .padding((size.value * 0.18f).dp)
            ) {
                Image(
                    painter = painterResource(
                        id = if (onDarkSurface) R.drawable.logo_niteni_putih else R.drawable.logo_niteni_warna
                    ),
                    contentDescription = "Logo Niteni",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
