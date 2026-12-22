package com.niteni.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.niteni.app.ui.theme.NiteniBorder
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniMaroon
import com.niteni.app.ui.theme.NiteniMaroonSoft
import com.niteni.app.ui.theme.NiteniSurface

@Composable
fun MonthSelectorHeader(
    monthLabel: String,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier,
    onLabelClick: (() -> Unit)? = null,
    previousContentDescription: String = "Bulan sebelumnya",
    nextContentDescription: String = "Bulan berikutnya"
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = NiteniSurface,
        border = BorderStroke(1.dp, NiteniBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPreviousMonth,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(NiteniMaroonSoft)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = previousContentDescription,
                    tint = NiteniMaroon,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = monthLabel,
                style = MaterialTheme.typography.titleMedium,
                color = NiteniInk,
                modifier = if (onLabelClick != null) {
                    Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onLabelClick)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                } else {
                    Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                }
            )

            IconButton(
                onClick = onNextMonth,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(NiteniMaroonSoft)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = nextContentDescription,
                    tint = NiteniMaroon,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
