package com.niteni.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.niteni.app.ui.theme.NiteniApricot
import com.niteni.app.ui.theme.NiteniMaroonBright
import com.niteni.app.ui.theme.NiteniMaroonSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class MascotMood {
    HAPPY,
    CHEERFUL,
    CALM,
    CAREFUL
}

/**
 * Adorable animated Niteni mascot ("Teni") — a chubby scalloped mochi-cloud
 * styled in Niteni's warm apricot & blush-maroon palette.
 * Supports privacy look-away ("pura-pura tidak melihat") and interactive tap reactions.
 */
@Composable
fun NiteniMascot(
    mood: MascotMood = MascotMood.HAPPY,
    size: Dp = 72.dp,
    onDarkSurface: Boolean = false,
    animate: Boolean = true,
    isPrivacyMode: Boolean = false,
    interactive: Boolean = false,
    onTap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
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

    val whistlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mascotWhistle"
    )

    val privacyProgress by animateFloatAsState(
        targetValue = if (isPrivacyMode) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 280f),
        label = "mascotPrivacy"
    )

    var tapCount by remember { mutableIntStateOf(0) }
    var reactionVariant by remember { mutableIntStateOf(0) }

    val tapScaleX = remember { Animatable(1f) }
    val tapScaleY = remember { Animatable(1f) }
    val tapJumpDp = remember { Animatable(0f) }
    val tapRotation = remember { Animatable(0f) }
    val reactionIntensity = remember { Animatable(0f) }

    LaunchedEffect(tapCount) {
        if (tapCount == 0) return@LaunchedEffect
        val wiggleTarget = if (tapCount % 2 == 0) -9f else 9f

        // 1. Quick playful squish
        launch { tapScaleX.animateTo(1.14f, animationSpec = tween(70)) }
        launch { tapScaleY.animateTo(0.86f, animationSpec = tween(70)) }
        launch { reactionIntensity.animateTo(1f, animationSpec = tween(120)) }
        delay(70)

        // 2. Pop up with slight wiggle
        launch { tapScaleX.animateTo(0.93f, animationSpec = tween(130)) }
        launch { tapScaleY.animateTo(1.09f, animationSpec = tween(130)) }
        launch { tapJumpDp.animateTo(-9f, animationSpec = tween(130)) }
        launch { tapRotation.animateTo(wiggleTarget, animationSpec = tween(130)) }
        delay(130)

        // 3. Spring settle back to rest
        val settleSpec = spring<Float>(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        )
        launch { tapScaleX.animateTo(1f, animationSpec = settleSpec) }
        launch { tapScaleY.animateTo(1f, animationSpec = settleSpec) }
        launch { tapJumpDp.animateTo(0f, animationSpec = settleSpec) }
        launch { tapRotation.animateTo(0f, animationSpec = settleSpec) }

        // 4. Hold facial expression briefly, then fade back
        delay(650)
        reactionIntensity.animateTo(0f, animationSpec = tween(260))
    }

    val effectiveOffsetDp = if (animate) floatOffsetDp else 0f
    val effectiveEyeScale = if (animate) eyeScaleY else 1f
    val effectiveWhistle = if (animate) whistlePhase else 0.3f

    val interactionSource = remember { MutableInteractionSource() }
    val clickModifier = if (interactive) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null
        ) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            reactionVariant = (reactionVariant + 1) % 3
            tapCount += 1
            onTap?.invoke()
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size)
            .then(clickModifier)
            .graphicsLayer {
                scaleX = tapScaleX.value
                scaleY = tapScaleY.value
                rotationZ = (7.5f * privacyProgress) + tapRotation.value
                translationX = (2.5.dp * privacyProgress).toPx()
                translationY = (effectiveOffsetDp.dp + tapJumpDp.value.dp).toPx()
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val cy = h * 0.52f
            val react = reactionIntensity.value

            // Soft ambient glow halo behind the mascot
            val haloColor = if (onDarkSurface) {
                NiteniApricot.copy(alpha = 0.28f + 0.14f * react)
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

            // Chubby scalloped mochi-cloud body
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

            // Cute rosy cheeks (rosier when pretending not to look or tapped)
            val cheekAlpha = (0.38f + 0.14f * privacyProgress + 0.18f * react).coerceAtMost(0.75f)
            val cheekColor = NiteniMaroonBright.copy(alpha = cheekAlpha)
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

            val faceInk = Color(0xFF2D0A15)
            val eyeY = h * 0.50f
            val leftEyeX = w * 0.38f
            val rightEyeX = w * 0.62f
            val eyeStroke = Stroke(width = w * 0.042f, cap = StrokeCap.Round)
            val mouthStroke = Stroke(width = w * 0.042f, cap = StrokeCap.Round)

            if (privacyProgress > 0.05f) {
                // Privacy mode: Teni looks casually up-right away from the balance
                val dartBoost = if (react > 0.1f) 1.35f else 1f
                val lookShiftX = w * 0.042f * privacyProgress * dartBoost
                val lookShiftY = -h * 0.022f * privacyProgress * dartBoost

                // White sclera ovals showing eyes glancing aside
                val scleraW = w * 0.12f
                val scleraH = h * 0.115f * (if (react > 0.2f) 1.08f else 1f)
                drawOval(
                    color = Color.White.copy(alpha = 0.92f * privacyProgress),
                    topLeft = Offset(leftEyeX - scleraW / 2f + w * 0.01f, eyeY - scleraH / 2f),
                    size = Size(scleraW, scleraH)
                )
                drawOval(
                    color = Color.White.copy(alpha = 0.92f * privacyProgress),
                    topLeft = Offset(rightEyeX - scleraW / 2f + w * 0.01f, eyeY - scleraH / 2f),
                    size = Size(scleraW, scleraH)
                )

                // Dark pupils shifted upper-right
                val pupilW = w * 0.075f
                val pupilH = (w * 0.085f) * effectiveEyeScale
                drawOval(
                    color = faceInk,
                    topLeft = Offset(leftEyeX + lookShiftX - pupilW / 2f, eyeY + lookShiftY - pupilH / 2f),
                    size = Size(pupilW, pupilH)
                )
                drawOval(
                    color = faceInk,
                    topLeft = Offset(rightEyeX + lookShiftX - pupilW / 2f, eyeY + lookShiftY - pupilH / 2f),
                    size = Size(pupilW, pupilH)
                )

                if (effectiveEyeScale > 0.5f) {
                    val sparkleR = w * 0.017f
                    drawCircle(
                        color = Color.White,
                        radius = sparkleR,
                        center = Offset(leftEyeX + lookShiftX - w * 0.012f, eyeY + lookShiftY - w * 0.016f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = sparkleR,
                        center = Offset(rightEyeX + lookShiftX - w * 0.012f, eyeY + lookShiftY - w * 0.016f)
                    )
                }

                // Innocent raised eyebrows
                val browStroke = w * 0.025f
                drawLine(
                    color = faceInk.copy(alpha = 0.65f * privacyProgress),
                    start = Offset(leftEyeX - w * 0.045f, eyeY - w * 0.095f),
                    end = Offset(leftEyeX + w * 0.04f, eyeY - w * 0.105f),
                    strokeWidth = browStroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = faceInk.copy(alpha = 0.65f * privacyProgress),
                    start = Offset(rightEyeX - w * 0.04f, eyeY - w * 0.105f),
                    end = Offset(rightEyeX + w * 0.045f, eyeY - w * 0.095f),
                    strokeWidth = browStroke,
                    cap = StrokeCap.Round
                )

                // Small whistling 'o' mouth shifted slightly right
                val whistleW = w * (0.068f + 0.015f * react)
                val whistleH = h * (0.058f + 0.015f * react)
                drawOval(
                    color = faceInk,
                    topLeft = Offset(w * 0.55f - whistleW / 2f, h * 0.61f - whistleH / 2f),
                    size = Size(whistleW, whistleH),
                    style = Stroke(width = w * 0.032f)
                )

                // Floating musical note (casual whistling!)
                if (privacyProgress > 0.55f) {
                    val noteAlpha = ((1f - effectiveWhistle) * 1.3f).coerceIn(0f, 1f) * privacyProgress
                    val noteColor = if (onDarkSurface) Color(0xFFFFF3DC) else NiteniMaroonBright
                    val noteX = w * (0.74f + 0.09f * effectiveWhistle)
                    val noteY = h * (0.34f - 0.18f * effectiveWhistle)
                    drawMusicNote(
                        center = Offset(noteX, noteY),
                        scale = w * 0.065f,
                        color = noteColor.copy(alpha = noteAlpha)
                    )
                }

                // Caught-peeking sweat-drop reaction when tapped during privacy mode
                if (react > 0.1f) {
                    val dropAlpha = react.coerceIn(0f, 1f)
                    drawSweatDrop(
                        top = Offset(w * 0.24f, h * 0.30f + h * 0.04f * (1f - react)),
                        size = w * 0.095f,
                        color = Color(0xFFB3E5FC).copy(alpha = dropAlpha)
                    )
                }
            } else {
                // Normal mode (or normal tap reactions)
                val showTapReaction = react > 0.2f
                if (showTapReaction) {
                    when (reactionVariant) {
                        0 -> {
                            // Giggle (^ ^)
                            drawHappyArcEye(leftEyeX, eyeY, w * 0.065f, faceInk, eyeStroke)
                            drawHappyArcEye(rightEyeX, eyeY, w * 0.065f, faceInk, eyeStroke)
                        }
                        1 -> {
                            // Playful wink
                            val eyeW = w * 0.095f
                            val eyeH = w * 0.105f
                            drawOval(
                                color = faceInk,
                                topLeft = Offset(leftEyeX - eyeW / 2f, eyeY - eyeH / 2f),
                                size = Size(eyeW, eyeH)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = w * 0.021f,
                                center = Offset(leftEyeX - w * 0.018f, eyeY - w * 0.022f)
                            )
                            drawHappyArcEye(rightEyeX, eyeY, w * 0.065f, faceInk, eyeStroke)
                        }
                        else -> {
                            // Delighted sparkly eyes
                            val eyeW = w * 0.108f
                            val eyeH = w * 0.12f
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
                            drawCircle(
                                color = Color.White,
                                radius = w * 0.025f,
                                center = Offset(leftEyeX - w * 0.018f, eyeY - w * 0.024f)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = w * 0.025f,
                                center = Offset(rightEyeX - w * 0.018f, eyeY - w * 0.024f)
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.85f),
                                radius = w * 0.012f,
                                center = Offset(leftEyeX + w * 0.02f, eyeY + w * 0.022f)
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.85f),
                                radius = w * 0.012f,
                                center = Offset(rightEyeX + w * 0.02f, eyeY + w * 0.022f)
                            )
                        }
                    }
                } else {
                    when (mood) {
                        MascotMood.CHEERFUL -> {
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
                }

                // Gentle supportive brows for CAREFUL mood (when not reacting)
                if (mood == MascotMood.CAREFUL && !showTapReaction) {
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

                // Mouth
                if (showTapReaction && reactionVariant == 2) {
                    drawOval(
                        color = faceInk,
                        topLeft = Offset(cx - w * 0.042f, h * 0.59f),
                        size = Size(w * 0.084f, h * 0.072f),
                        style = Stroke(width = w * 0.036f)
                    )
                } else {
                    val mouthPath = Path().apply {
                        if (showTapReaction) {
                            moveTo(w * 0.41f, h * 0.585f)
                            quadraticTo(cx, h * 0.71f, w * 0.59f, h * 0.585f)
                        } else {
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
                    }
                    drawPath(path = mouthPath, color = faceInk, style = mouthStroke)
                }

                // Extra sparkle burst particles when tapped
                if (react > 0.1f) {
                    val popColor = if (onDarkSurface) Color(0xFFFFF3DC) else NiteniMaroonBright
                    drawFourPointStar(
                        center = Offset(w * 0.18f, h * (0.20f - 0.06f * react)),
                        radius = w * 0.055f * react,
                        color = popColor.copy(alpha = react)
                    )
                    drawFourPointStar(
                        center = Offset(w * 0.85f, h * (0.14f - 0.05f * react)),
                        radius = w * 0.048f * react,
                        color = popColor.copy(alpha = react)
                    )
                }
            }

            // Tiny decorative sparkle star top-right
            val starColor = if (onDarkSurface) Color(0xFFFFE9C8) else NiteniMaroonBright.copy(alpha = 0.65f)
            drawFourPointStar(
                center = Offset(w * 0.84f, h * 0.22f),
                radius = w * (0.065f + 0.02f * react),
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

private fun DrawScope.drawMusicNote(
    center: Offset,
    scale: Float,
    color: Color
) {
    val headW = scale * 1.15f
    val headH = scale * 0.85f
    drawOval(
        color = color,
        topLeft = Offset(center.x - headW * 0.6f, center.y + scale * 0.4f),
        size = Size(headW, headH)
    )
    val stemX = center.x + headW * 0.38f
    val stemTopY = center.y - scale * 1.1f
    val stemBottomY = center.y + scale * 0.72f
    drawLine(
        color = color,
        start = Offset(stemX, stemBottomY),
        end = Offset(stemX, stemTopY),
        strokeWidth = scale * 0.28f,
        cap = StrokeCap.Round
    )
    val flagPath = Path().apply {
        moveTo(stemX, stemTopY)
        quadraticTo(stemX + scale * 0.9f, stemTopY + scale * 0.15f, stemX + scale * 0.65f, stemTopY + scale * 0.95f)
    }
    drawPath(
        path = flagPath,
        color = color,
        style = Stroke(width = scale * 0.26f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawSweatDrop(
    top: Offset,
    size: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(top.x, top.y)
        quadraticTo(top.x + size * 0.58f, top.y + size * 0.75f, top.x, top.y + size * 1.1f)
        quadraticTo(top.x - size * 0.58f, top.y + size * 0.75f, top.x, top.y)
        close()
    }
    drawPath(path = path, color = color)
}
