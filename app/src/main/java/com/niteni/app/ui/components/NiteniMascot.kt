package com.niteni.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.niteni.app.ui.theme.NiteniApricot
import com.niteni.app.ui.theme.NiteniMaroonBright
import com.niteni.app.ui.theme.NiteniMaroonSoft

enum class MascotMood {
    HAPPY,
    CHEERFUL,
    CALM,
    CAREFUL
}

/**
 * Adorable animated Niteni mascot ("Teni") — a chubby scalloped mochi-cloud
 * inspired by the smiling characters in the design references, styled in Niteni's
 * warm apricot & blush-maroon palette.
 */
@Composable
fun NiteniMascot(
    mood: MascotMood = MascotMood.HAPPY,
    size: Dp = 72.dp,
    onDarkSurface: Boolean = false,
    animate: Boolean = true,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "niteniMascot")

    val floatOffsetDp by infiniteTransition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotFloat"
    )

    val eyeScaleY by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3600
                1f at 0
                1f at 3250
                0.12f at 3370
                1f at 3520
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "mascotBlink"
    )

    val effectiveOffset = if (animate) floatOffsetDp.dp else 0.dp
    val effectiveEyeScale = if (animate) eyeScaleY else 1f

    Box(
        modifier = modifier
            .size(size)
            .offset(y = effectiveOffset),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val cy = h * 0.52f

            // Soft ambient glow halo behind the mascot
            val haloColor = if (onDarkSurface) {
                NiteniApricot.copy(alpha = 0.28f)
            } else {
                NiteniMaroonSoft.copy(alpha = 0.95f)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(haloColor, Color.Transparent),
                    center = Offset(cx, cy),
                    radius = w * 0.52f
                ),
                radius = w * 0.52f,
                center = Offset(cx, cy)
            )

            // Chubby scalloped mochi-cloud body (overlapping soft puffs)
            val bodyBrush = if (onDarkSurface) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFD8A8),
                        NiteniApricot,
                        Color(0xFFF39752)
                    ),
                    startY = h * 0.14f,
                    endY = h * 0.88f
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFE4C4),
                        NiteniApricot,
                        Color(0xFFF59D56)
                    ),
                    startY = h * 0.14f,
                    endY = h * 0.88f
                )
            }

            // Top crown puff + side puffs + plump base = cute scalloped cloud silhouette
            drawCircle(brush = bodyBrush, radius = w * 0.22f, center = Offset(cx, h * 0.30f))
            drawCircle(brush = bodyBrush, radius = w * 0.21f, center = Offset(w * 0.29f, h * 0.45f))
            drawCircle(brush = bodyBrush, radius = w * 0.21f, center = Offset(w * 0.71f, h * 0.45f))
            drawCircle(brush = bodyBrush, radius = w * 0.22f, center = Offset(w * 0.31f, h * 0.65f))
            drawCircle(brush = bodyBrush, radius = w * 0.22f, center = Offset(w * 0.69f, h * 0.65f))
            drawRoundRect(
                brush = bodyBrush,
                topLeft = Offset(w * 0.18f, h * 0.36f),
                size = Size(w * 0.64f, h * 0.48f),
                cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
            )

            // Soft top highlight sheen
            drawOval(
                color = Color.White.copy(alpha = 0.32f),
                topLeft = Offset(w * 0.38f, h * 0.18f),
                size = Size(w * 0.22f, h * 0.09f)
            )

            // Cute rosy cheeks
            val cheekColor = NiteniMaroonBright.copy(alpha = 0.38f)
            drawOval(
                color = cheekColor,
                topLeft = Offset(w * 0.22f, h * 0.56f),
                size = Size(w * 0.14f, h * 0.085f)
            )
            drawOval(
                color = cheekColor,
                topLeft = Offset(w * 0.64f, h * 0.56f),
                size = Size(w * 0.14f, h * 0.085f)
            )

            // Eyes & Mouth
            val faceInk = Color(0xFF2D0A15)
            val eyeY = h * 0.50f
            val leftEyeX = w * 0.38f
            val rightEyeX = w * 0.62f

            when (mood) {
                MascotMood.CHEERFUL -> {
                    // Happy smiling crescent eyes (^ ^)
                    val eyeStroke = Stroke(width = w * 0.042f, cap = StrokeCap.Round)
                    drawHappyArcEye(leftEyeX, eyeY, w * 0.06f, faceInk, eyeStroke)
                    drawHappyArcEye(rightEyeX, eyeY, w * 0.06f, faceInk, eyeStroke)
                }

                MascotMood.HAPPY, MascotMood.CALM, MascotMood.CAREFUL -> {
                    val eyeW = w * 0.095f
                    val eyeH = (w * 0.105f) * effectiveEyeScale
                    drawOval(
                        color = faceInk,
                        topLeft = Offset(leftEyeX - eyeW / 2f, eyeY - eyeH / 2f),
                        size = Size(eyeW, eyeH)
                    )
                    drawOval(
                        color = faceInk,
                        topLeft = Offset(rightEyeX - eyeW / 2f, eyeY - eyeH / 2f),
                        size = Size(eyeW, eyeH)
                    )
                    // Glossy white eye sparkles when eyes are open
                    if (effectiveEyeScale > 0.5f) {
                        val sparkleR = w * 0.02f
                        drawCircle(
                            color = Color.White,
                            radius = sparkleR,
                            center = Offset(leftEyeX - w * 0.018f, eyeY - w * 0.022f)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = sparkleR,
                            center = Offset(rightEyeX - w * 0.018f, eyeY - w * 0.022f)
                        )
                    }
                }
            }

            // Gentle supportive brows for CAREFUL mood
            if (mood == MascotMood.CAREFUL) {
                val browStroke = Stroke(width = w * 0.026f, cap = StrokeCap.Round)
                drawLine(
                    color = faceInk.copy(alpha = 0.75f),
                    start = Offset(leftEyeX - w * 0.045f, eyeY - w * 0.085f),
                    end = Offset(leftEyeX + w * 0.03f, eyeY - w * 0.105f),
                    strokeWidth = browStroke.width,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = faceInk.copy(alpha = 0.75f),
                    start = Offset(rightEyeX - w * 0.03f, eyeY - w * 0.105f),
                    end = Offset(rightEyeX + w * 0.045f, eyeY - w * 0.085f),
                    strokeWidth = browStroke.width,
                    cap = StrokeCap.Round
                )
            }

            // Cute smiling mouth
            val mouthStroke = Stroke(width = w * 0.042f, cap = StrokeCap.Round)
            val mouthPath = Path().apply {
                when (mood) {
                    MascotMood.HAPPY, MascotMood.CHEERFUL -> {
                        moveTo(w * 0.43f, h * 0.59f)
                        quadraticTo(cx, h * 0.69f, w * 0.57f, h * 0.59f)
                    }

                    MascotMood.CALM -> {
                        moveTo(w * 0.44f, h * 0.60f)
                        quadraticTo(cx, h * 0.66f, w * 0.56f, h * 0.60f)
                    }

                    MascotMood.CAREFUL -> {
                        moveTo(w * 0.45f, h * 0.61f)
                        quadraticTo(cx, h * 0.645f, w * 0.55f, h * 0.61f)
                    }
                }
            }
            drawPath(path = mouthPath, color = faceInk, style = mouthStroke)

            // Tiny decorative sparkle star top-right
            val starColor = if (onDarkSurface) Color(0xFFFFE9C8) else NiteniMaroonBright.copy(alpha = 0.65f)
            drawFourPointStar(
                center = Offset(w * 0.84f, h * 0.22f),
                radius = w * 0.065f,
                color = starColor
            )
            drawCircle(
                color = starColor.copy(alpha = 0.7f),
                radius = w * 0.022f,
                center = Offset(w * 0.16f, h * 0.26f)
            )
        }
    }
}

private fun DrawScope.drawHappyArcEye(
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    stroke: Stroke
) {
    val path = Path().apply {
        moveTo(cx - radius, cy + radius * 0.25f)
        quadraticTo(cx, cy - radius * 0.85f, cx + radius, cy + radius * 0.25f)
    }
    drawPath(path = path, color = color, style = stroke)
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner * 0.35f, center.y - inner * 0.35f, center.x + radius, center.y)
        quadraticTo(center.x + inner * 0.35f, center.y + inner * 0.35f, center.x, center.y + radius)
        quadraticTo(center.x - inner * 0.35f, center.y + inner * 0.35f, center.x - radius, center.y)
        quadraticTo(center.x - inner * 0.35f, center.y - inner * 0.35f, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color)
}
