package com.niteni.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.niteni.app.ui.theme.NiteniInk
import com.niteni.app.ui.theme.NiteniInkMuted
import com.niteni.app.ui.theme.NiteniInkSecondary
import com.niteni.app.ui.theme.NiteniSurfaceSubtle
import com.niteni.app.ui.viewmodel.CategorySummaryItem
import com.niteni.app.util.CategoryCatalog
import com.niteni.app.util.CurrencyFormatter
import kotlin.math.atan2
import kotlin.math.hypot

private data class DonutArcGeometry(
    val index: Int,
    val startAngle: Float,
    val sweepAngle: Float
)

@Composable
fun InteractiveDonutChartSection(
    slices: List<CategorySummaryItem>,
    totalAmount: Long,
    centerTitle: String,
    selectedIndex: Int?,
    onSelectIndex: (Int?) -> Unit,
    isPrivacyMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    var animationTriggered by remember(slices) { mutableStateOf(false) }
    LaunchedEffect(slices) {
        animationTriggered = true
    }

    val sweepProgress by animateFloatAsState(
        targetValue = if (animationTriggered) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "donutSweep"
    )

    val arcGeometries = remember(slices) {
        if (slices.isEmpty()) {
            emptyList()
        } else {
            val gapDegrees = if (slices.size > 1) 2.5f else 0f
            var currentAngle = -90f
            slices.mapIndexed { idx, item ->
                val rawSweep = (item.percentage / 100f) * 360f
                val adjustedSweep = (rawSweep - gapDegrees).coerceAtLeast(1.5f)
                val geom = DonutArcGeometry(
                    index = idx,
                    startAngle = currentAngle,
                    sweepAngle = adjustedSweep
                )
                currentAngle += rawSweep
                geom
            }
        }
    }

    val selectedSlice = selectedIndex?.let { slices.getOrNull(it) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(224.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(224.dp)
                    .pointerInput(arcGeometries, selectedIndex) {
                        detectTapGestures { tapOffset ->
                            if (arcGeometries.isEmpty()) return@detectTapGestures
                            val centerX = size.width / 2f
                            val centerY = size.height / 2f
                            val dx = tapOffset.x - centerX
                            val dy = tapOffset.y - centerY
                            val dist = hypot(dx, dy)
                            val outerRadius = minOf(size.width, size.height).toFloat() / 2f
                            val innerRadius = outerRadius * 0.45f

                            if (dist < innerRadius || dist > outerRadius) {
                                onSelectIndex(null)
                                return@detectTapGestures
                            }

                            var angleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                            if (angleDeg < -90f) angleDeg += 360f

                            val hit = arcGeometries.firstOrNull { arc ->
                                angleDeg >= arc.startAngle && angleDeg <= arc.startAngle + arc.sweepAngle + 2.5f
                            }
                            if (hit != null) {
                                onSelectIndex(if (selectedIndex == hit.index) null else hit.index)
                            } else {
                                onSelectIndex(null)
                            }
                        }
                    }
            ) {
                val baseStrokePx = 26.dp.toPx()
                val activeStrokePx = 32.dp.toPx()
                val padding = activeStrokePx / 2f + 4.dp.toPx()
                val arcSize = Size(size.width - padding * 2f, size.height - padding * 2f)
                val topLeft = Offset(padding, padding)

                if (arcGeometries.isEmpty()) {
                    drawArc(
                        color = NiteniSurfaceSubtle,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStrokePx)
                    )
                } else {
                    arcGeometries.forEach { arc ->
                        val item = slices[arc.index]
                        val swatch = CategoryCatalog.resolveColorSwatch(item.colorHex)
                        val isSelected = selectedIndex == arc.index
                        val isDimmed = selectedIndex != null && !isSelected

                        val sliceColor = if (isDimmed) {
                            swatch.foregroundTint.copy(alpha = 0.24f)
                        } else {
                            swatch.foregroundTint.copy(alpha = 0.95f)
                        }

                        drawArc(
                            color = sliceColor,
                            startAngle = arc.startAngle,
                            sweepAngle = arc.sweepAngle * sweepProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(
                                width = if (isSelected) activeStrokePx else baseStrokePx,
                                cap = StrokeCap.Butt
                            )
                        )
                    }
                }
            }

            // Center readout
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 36.dp)
            ) {
                if (selectedSlice != null) {
                    Text(
                        text = selectedSlice.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = NiteniInkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = CurrencyFormatter.formatPercentage(selectedSlice.percentage),
                        style = MaterialTheme.typography.headlineMedium,
                        color = NiteniInk,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = CurrencyFormatter.formatRupiahMasked(selectedSlice.totalAmount, isPrivacyMode),
                        style = MaterialTheme.typography.labelLarge,
                        color = NiteniInkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = centerTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = NiteniInkSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = CurrencyFormatter.formatRupiahMasked(totalAmount, isPrivacyMode),
                        style = MaterialTheme.typography.titleLarge,
                        color = NiteniInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (slices.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                slices.forEachIndexed { index, item ->
                    val swatch = CategoryCatalog.resolveColorSwatch(item.colorHex)
                    val icon = CategoryCatalog.resolveIcon(item.iconName)
                    val isSelected = selectedIndex == index

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) swatch.backgroundColor.copy(alpha = 0.6f)
                                else NiteniSurfaceSubtle.copy(alpha = 0.45f)
                            )
                            .clickable {
                                onSelectIndex(if (isSelected) null else index)
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(swatch.backgroundColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = swatch.foregroundTint,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = NiteniInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.transactionCount} transaksi",
                                style = MaterialTheme.typography.bodySmall,
                                color = NiteniInkMuted
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = CurrencyFormatter.formatRupiahMasked(item.totalAmount, isPrivacyMode),
                                style = MaterialTheme.typography.titleSmall,
                                color = NiteniInk
                            )
                            Text(
                                text = CurrencyFormatter.formatPercentage(item.percentage),
                                style = MaterialTheme.typography.labelSmall,
                                color = swatch.foregroundTint
                            )
                        }
                    }
                }
            }
        }
    }
}
