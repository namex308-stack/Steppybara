package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.core.Accessories
import com.example.ui.theme.SteppyColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Tasteful, unlockable code-drawn accessories rendered cleanly in sync with the companion's
 * breathing/bobbing transform so they feel like part of the character art.
 */
@Composable
fun AccessoryOverlay(
    accessoryKey: String,
    modifier: Modifier = Modifier
) {
    if (accessoryKey == Accessories.KEY_NONE || accessoryKey.isBlank()) return

    val reduceMotion = rememberReduceMotion()
    val infinite = rememberInfiniteTransition(label = "accessory_motion")
    val sway by if (!reduceMotion) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "accessory_sway"
        )
    } else remember { mutableFloatStateOf(0f) }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.50f
        val headTopY = h * 0.16f

        when (accessoryKey) {
            Accessories.KEY_SPROUT -> {
                val tipX = cx + sin(sway) * w * 0.015f
                val stemPath = Path().apply {
                    moveTo(cx, headTopY + h * 0.05f)
                    quadraticTo(cx, headTopY - h * 0.02f, tipX, headTopY - h * 0.055f)
                }
                drawPath(
                    stemPath,
                    color = Color(0xFF4C9A5F),
                    style = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
                )
                rotate(-28f + sin(sway) * 6f, pivot = Offset(tipX - w * 0.04f, headTopY - h * 0.045f)) {
                    drawOval(
                        color = Color(0xFF6AB878),
                        topLeft = Offset(tipX - w * 0.095f, headTopY - h * 0.072f),
                        size = Size(w * 0.09f, h * 0.048f)
                    )
                }
                rotate(24f + sin(sway) * 6f, pivot = Offset(tipX + w * 0.04f, headTopY - h * 0.05f)) {
                    drawOval(
                        color = Color(0xFF4C9A5F),
                        topLeft = Offset(tipX + w * 0.005f, headTopY - h * 0.078f),
                        size = Size(w * 0.088f, h * 0.046f)
                    )
                }
            }

            Accessories.KEY_YUZU -> {
                val orangeCenter = Offset(cx, headTopY - h * 0.005f + sin(sway) * 1.5f)
                val r = w * 0.078f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFB74D), Color(0xFFF57C00)),
                        center = Offset(orangeCenter.x - r * 0.3f, orangeCenter.y - r * 0.3f),
                        radius = r * 1.6f
                    ),
                    radius = r,
                    center = orangeCenter
                )
                drawLine(
                    color = Color(0xFF5D4037),
                    start = Offset(orangeCenter.x, orangeCenter.y - r * 0.85f),
                    end = Offset(orangeCenter.x + r * 0.1f, orangeCenter.y - r * 1.25f),
                    strokeWidth = w * 0.014f,
                    cap = StrokeCap.Round
                )
                rotate(-20f, pivot = Offset(orangeCenter.x - r * 0.35f, orangeCenter.y - r * 1.05f)) {
                    drawOval(
                        color = Color(0xFF4C9A5F),
                        topLeft = Offset(orangeCenter.x - r * 0.95f, orangeCenter.y - r * 1.28f),
                        size = Size(r * 0.85f, r * 0.44f)
                    )
                }
            }

            Accessories.KEY_BLOSSOM -> {
                val center = Offset(cx + w * 0.10f, headTopY + h * 0.02f)
                val petalR = w * 0.036f
                repeat(5) { i ->
                    val angle = i * (2f * PI.toFloat() / 5f) + sin(sway) * 0.05f
                    val px = center.x + cos(angle) * petalR * 1.05f
                    val py = center.y + sin(angle) * petalR * 1.05f
                    drawCircle(color = Color(0xFFFFFBF2), radius = petalR, center = Offset(px, py))
                }
                drawCircle(color = Color(0xFFE5B54D), radius = petalR * 0.72f, center = center)
            }

            Accessories.KEY_SCARF -> {
                // Cozy sage-forest ribbon badge accent tucked gently at the lower side
                val ribbonY = h * 0.68f
                drawRoundRect(
                    color = Color(0xCC4C9A5F),
                    topLeft = Offset(cx - w * 0.16f, ribbonY),
                    size = Size(w * 0.32f, h * 0.048f),
                    cornerRadius = CornerRadius(99f, 99f)
                )
                drawRoundRect(
                    color = Color(0xFF3A7B4A),
                    topLeft = Offset(cx + w * 0.08f, ribbonY + h * 0.02f),
                    size = Size(w * 0.065f, h * 0.095f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = SteppyColors.GoldLight,
                    topLeft = Offset(cx + w * 0.08f, ribbonY + h * 0.095f),
                    size = Size(w * 0.065f, h * 0.014f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }

            Accessories.KEY_HALO -> {
                val haloY = headTopY - h * 0.055f + sin(sway) * h * 0.012f
                drawOval(
                    color = SteppyColors.Gold.copy(alpha = 0.25f),
                    topLeft = Offset(cx - w * 0.18f, haloY - h * 0.018f),
                    size = Size(w * 0.36f, h * 0.075f),
                    style = Stroke(width = w * 0.042f)
                )
                drawOval(
                    color = Color(0xFFE5BE5B),
                    topLeft = Offset(cx - w * 0.17f, haloY - h * 0.01f),
                    size = Size(w * 0.34f, h * 0.06f),
                    style = Stroke(width = w * 0.02f)
                )
            }

            Accessories.KEY_STARS -> {
                val spots = listOf(
                    Triple(cx - w * 0.26f, headTopY + h * 0.02f, w * 0.042f),
                    Triple(cx + w * 0.28f, headTopY + h * 0.06f, w * 0.036f),
                    Triple(cx, headTopY - h * 0.045f, w * 0.048f)
                )
                spots.forEachIndexed { idx, (sx, sy, r) ->
                    val pulse = 0.72f + 0.28f * sin(sway * 2f + idx * 1.4f)
                    val oy = sy + cos(sway + idx) * h * 0.012f
                    drawSparkleStar(Offset(sx, oy), r * pulse, Color(0xFFE5B54D))
                }
            }

            Accessories.KEY_CROWN -> {
                val baseY = headTopY + h * 0.01f + sin(sway) * 2f
                val leftX = cx - w * 0.145f
                val rightX = cx + w * 0.145f
                val crownPath = Path().apply {
                    moveTo(leftX, baseY)
                    lineTo(leftX - w * 0.02f, baseY - h * 0.105f)
                    lineTo(cx - w * 0.06f, baseY - h * 0.055f)
                    lineTo(cx, baseY - h * 0.13f)
                    lineTo(cx + w * 0.06f, baseY - h * 0.055f)
                    lineTo(rightX + w * 0.02f, baseY - h * 0.105f)
                    lineTo(rightX, baseY)
                    close()
                }
                drawPath(
                    crownPath,
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFF3D477), Color(0xFFA8873A))
                    )
                )
                drawPath(
                    crownPath,
                    color = Color(0xFF8C6E28),
                    style = Stroke(width = w * 0.012f)
                )
                // Tiny gem pearl tips
                drawCircle(Color(0xFFFFFCF2), radius = w * 0.017f, center = Offset(cx, baseY - h * 0.13f))
                drawCircle(Color(0xFFFFFCF2), radius = w * 0.013f, center = Offset(leftX - w * 0.02f, baseY - h * 0.105f))
                drawCircle(Color(0xFFFFFCF2), radius = w * 0.013f, center = Offset(rightX + w * 0.02f, baseY - h * 0.105f))
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkleStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val inner = radius * 0.3f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path, color = color)
}
