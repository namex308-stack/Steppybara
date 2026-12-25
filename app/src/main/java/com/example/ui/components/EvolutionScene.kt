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
import com.example.ui.theme.SteppyColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Rich, layered code-only evolution stage backdrop scenes (zero extra image assets).
 * 1: Warm cream + gentle floating dust motes
 * 2: Soft grass hills + tiny wildflowers
 * 3: Park canopy gradient + curving pebble path + drifting leaves
 * 4: Warm sunrise glow + soft radiating rays
 * 5: Layered misty forest hills + distant pine silhouettes
 * 6: Golden horizon shimmer + warm bokeh orbs
 * 7: Floating luminous sparkles + breeze ribbons
 * 8: Celestial golden double halo + slow sun rays
 */
@Composable
fun EvolutionSceneBackdrop(
    stageNumber: Int,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    val infinite = rememberInfiniteTransition(label = "scene_anim")
    val drift by if (!reduceMotion) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "particles_drift"
        )
    } else remember { mutableFloatStateOf(0f) }

    val particles = remember {
        List(18) { i ->
            Triple(
                (i * 0.083f + 0.05f) % 0.9f + 0.05f,
                (i * 0.127f + 0.08f) % 0.68f + 0.06f,
                (i % 3) * 2.0f + 2.6f
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Sky / atmospheric gradient by stage
        when {
            stageNumber >= 8 -> drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFDF3D7), SteppyColors.Cream, Color(0xFFF1E2B8))
                )
            )
            stageNumber >= 6 -> drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFAF0D8), SteppyColors.Cream, Color(0xFFEBE4CE))
                )
            )
            stageNumber >= 5 -> drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFE2EDE0), SteppyColors.Cream, Color(0xFFDDE8D4))
                )
            )
            stageNumber >= 3 -> drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFE6F0E3), SteppyColors.Cream, Color(0xFFEBEFE0))
                )
            )
            stageNumber >= 2 -> drawRect(
                brush = Brush.verticalGradient(
                    listOf(SteppyColors.Cream, Color(0xFFF1EDE0))
                )
            )
            else -> drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFCF6), SteppyColors.Cream),
                    center = Offset(w / 2f, h * 0.36f),
                    radius = w * 0.85f
                )
            )
        }

        // Stage 4+ morning sunshine glow & Stage 8 rotating celestial rays
        if (stageNumber >= 4) {
            val rayCenter = Offset(w / 2f, h * 0.40f)
            if (stageNumber >= 8) {
                rotate(degrees = (drift * 180f / PI.toFloat()) * 0.16f, pivot = rayCenter) {
                    repeat(12) { i ->
                        rotate(degrees = i * 30f, pivot = rayCenter) {
                            val ray = Path().apply {
                                moveTo(rayCenter.x, rayCenter.y)
                                lineTo(rayCenter.x - w * 0.06f, -h * 0.15f)
                                lineTo(rayCenter.x + w * 0.06f, -h * 0.15f)
                                close()
                            }
                            drawPath(ray, color = Color(0x16D9B24F))
                        }
                    }
                }
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (stageNumber >= 8) Color(0xAAF7DC8D)
                        else if (stageNumber >= 6) Color(0x88F7E3A6)
                        else Color(0x70FBE9BA),
                        Color.Transparent
                    ),
                    center = rayCenter,
                    radius = w * if (stageNumber >= 8) 0.62f else 0.50f
                ),
                center = rayCenter,
                radius = w * if (stageNumber >= 8) 0.62f else 0.50f
            )
        }

        // Stage 8 golden double aura halo
        if (stageNumber >= 8) {
            drawCircle(
                color = SteppyColors.Gold.copy(alpha = 0.24f),
                radius = w * 0.37f,
                center = Offset(w / 2f, h * 0.40f),
                style = Stroke(width = 3.5f)
            )
            drawCircle(
                color = SteppyColors.Gold.copy(alpha = 0.12f),
                radius = w * 0.43f,
                center = Offset(w / 2f, h * 0.40f),
                style = Stroke(width = 2f)
            )
        }

        // Stage 5+ misty distant ridge & forest silhouettes
        if (stageNumber >= 5) {
            val farHill = Path().apply {
                moveTo(0f, h * 0.72f)
                quadraticTo(w * 0.24f, h * 0.57f, w * 0.52f, h * 0.69f)
                quadraticTo(w * 0.80f, h * 0.59f, w, h * 0.70f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(farHill, color = SteppyColors.ForestDark.copy(alpha = 0.11f))

            // Soft minimal pine trees on horizon
            val trees = listOf(0.11f, 0.18f, 0.83f, 0.90f)
            trees.forEachIndexed { idx, fx ->
                val tx = w * fx
                val baseY = h * (if (idx % 2 == 0) 0.73f else 0.71f)
                val tw = w * 0.048f
                val th = h * (if (idx % 2 == 0) 0.085f else 0.068f)
                val tree = Path().apply {
                    moveTo(tx, baseY - th)
                    lineTo(tx - tw, baseY)
                    lineTo(tx + tw, baseY)
                    close()
                }
                drawPath(tree, color = SteppyColors.ForestDark.copy(alpha = 0.18f))
            }
        }

        // Stage 2+ soft rolling foreground grass hill
        if (stageNumber >= 2) {
            val grassPath = Path().apply {
                moveTo(0f, h * 0.81f)
                quadraticTo(w * 0.5f, h * 0.73f, w, h * 0.82f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                grassPath,
                color = when {
                    stageNumber >= 6 -> Color(0x2EA8873A)
                    stageNumber >= 3 -> SteppyColors.GrassMid.copy(alpha = 0.24f)
                    else -> SteppyColors.GrassSoft.copy(alpha = 0.30f)
                }
            )

            // Tiny wildflowers
            val flowers = listOf(0.15f to 0.82f, 0.27f to 0.80f, 0.74f to 0.81f, 0.86f to 0.83f)
            flowers.forEachIndexed { i, (fx, fy) ->
                val color = if (i % 2 == 0) Color(0xFFFFFCF2) else Color(0xFFF3D487)
                drawCircle(color = color.copy(alpha = 0.75f), radius = 4.5f * density, center = Offset(w * fx, h * fy))
            }
        }

        // Stage 3+ gentle garden pebble trail & swaying leaves
        if (stageNumber >= 3) {
            val pathPebbles = listOf(0.50f to 0.82f, 0.48f to 0.87f, 0.53f to 0.92f)
            pathPebbles.forEachIndexed { idx, (fx, fy) ->
                drawOval(
                    color = SteppyColors.CreamDeep.copy(alpha = 0.5f),
                    topLeft = Offset(w * fx - (22f + idx * 8f), h * fy),
                    size = Size(44f + idx * 16f, 14f + idx * 4f)
                )
            }
            val leafSpots = listOf(
                Offset(w * 0.14f, h * 0.24f),
                Offset(w * 0.84f, h * 0.22f),
                Offset(w * 0.19f, h * 0.68f),
                Offset(w * 0.82f, h * 0.66f)
            )
            leafSpots.forEachIndexed { i, pos ->
                val bob = sin(drift * 2f + i * 1.3f) * 8f
                rotate(degrees = (if (i % 2 == 0) -24f else 28f) + bob, pivot = Offset(pos.x, pos.y + bob)) {
                    drawOval(
                        color = SteppyColors.Green.copy(alpha = 0.26f),
                        topLeft = Offset(pos.x - 13f, pos.y + bob - 6f),
                        size = Size(26f, 12f)
                    )
                }
            }
        }

        // Stage 6+ warm golden bokeh circles
        if (stageNumber >= 6) {
            val orbs = listOf(
                Triple(0.18f, 0.32f, 24f),
                Triple(0.82f, 0.38f, 30f),
                Triple(0.28f, 0.58f, 18f),
                Triple(0.76f, 0.56f, 22f)
            )
            orbs.forEachIndexed { idx, (ox, oy, rad) ->
                val shiftY = cos(drift + idx) * 14f
                drawCircle(
                    color = SteppyColors.Gold.copy(alpha = 0.08f),
                    radius = rad * density,
                    center = Offset(w * ox, h * oy + shiftY)
                )
            }
        }

        // Stage 1 gentle dust motes / Stage 7+ luminous sparkles
        val particleCount = if (stageNumber >= 7) particles.size else 5
        val particleColor = if (stageNumber >= 7) SteppyColors.Gold.copy(alpha = 0.42f) else SteppyColors.Gold.copy(alpha = 0.16f)
        for (idx in 0 until particleCount) {
            val (px, py, r) = particles[idx]
            val dx = sin(drift * 2f + idx) * 10f
            val dy = cos(drift * 1.5f + idx * 0.8f) * 12f
            drawCircle(
                color = particleColor,
                radius = r * density,
                center = Offset(px * w + dx, py * h + dy)
            )
        }

        // Stage 7+ soft wind ribbon arc
        if (stageNumber >= 7) {
            val waveOffset = sin(drift) * 14f
            val ribbon = Path().apply {
                moveTo(w * 0.06f, h * 0.34f + waveOffset)
                quadraticTo(w * 0.25f, h * 0.30f - waveOffset, w * 0.42f, h * 0.35f + waveOffset * 0.5f)
            }
            drawPath(
                ribbon,
                color = SteppyColors.Gold.copy(alpha = 0.18f),
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )
        }
    }
}

/** Lightweight <= 36-particle confetti celebration overlay with fluttering ribbons, stars, and dots. */
@Composable
fun CelebrationConfetti(
    visible: Boolean,
    modifier: Modifier = Modifier,
    kind: CelebrationKind = CelebrationKind.DAILY_GOAL
) {
    val reduceMotion = rememberReduceMotion()
    if (!visible || reduceMotion) return

    val infinite = rememberInfiniteTransition(label = "confetti")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (kind == CelebrationKind.EVOLUTION_MILESTONE) 2800 else 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_fall"
    )

    val specs = remember(kind) {
        val rng = Random(if (kind == CelebrationKind.EVOLUTION_MILESTONE) 99 else 42)
        val palette = if (kind == CelebrationKind.EVOLUTION_MILESTONE) {
            listOf(
                SteppyColors.Gold,
                Color(0xFFFFF2B8),
                SteppyColors.Green,
                Color(0xFFE88B4E),
                Color(0xFFE7B64C)
            )
        } else {
            listOf(
                SteppyColors.Gold,
                SteppyColors.Green,
                Color(0xFFE88B4E),
                Color(0xFFF3D487),
                Color(0xFF9AC589)
            )
        }
        List(36) { idx ->
            ConfettiPiece(
                x = rng.nextFloat(),
                speed = 0.7f + rng.nextFloat() * 0.8f,
                phase = rng.nextFloat(),
                size = 3.5f + rng.nextFloat() * 4.5f,
                color = palette[rng.nextInt(palette.size)],
                rotationSpeed = (rng.nextFloat() - 0.5f) * 360f,
                shapeKind = idx % 4
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        specs.forEach { p ->
            val t = (progress * p.speed + p.phase) % 1f
            val cx = p.x * size.width + sin(t * 6.28f + p.phase * 6.28f) * 18f * density
            val cy = t * size.height * 1.1f - 20f * density
            val alpha = (1f - t * 0.45f).coerceIn(0f, 1f)
            val sz = p.size * density
            rotate(degrees = t * p.rotationSpeed, pivot = Offset(cx, cy)) {
                when (p.shapeKind) {
                    0 -> {
                        val star = Path().apply {
                            moveTo(cx, cy - sz)
                            lineTo(cx + sz * 0.3f, cy - sz * 0.3f)
                            lineTo(cx + sz, cy)
                            lineTo(cx + sz * 0.3f, cy + sz * 0.3f)
                            lineTo(cx, cy + sz)
                            lineTo(cx - sz * 0.3f, cy + sz * 0.3f)
                            lineTo(cx - sz, cy)
                            lineTo(cx - sz * 0.3f, cy - sz * 0.3f)
                            close()
                        }
                        drawPath(star, color = p.color.copy(alpha = alpha))
                    }
                    1 -> drawCircle(
                        color = p.color.copy(alpha = alpha * 0.85f),
                        radius = sz * 0.65f,
                        center = Offset(cx, cy)
                    )
                    else -> drawRoundRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(cx - sz, cy - sz * 0.45f),
                        size = Size(sz * 2f, sz * 0.9f),
                        cornerRadius = CornerRadius(2.5f * density, 2.5f * density)
                    )
                }
            }
        }
    }
}

private data class ConfettiPiece(
    val x: Float,
    val speed: Float,
    val phase: Float,
    val size: Float,
    val color: Color,
    val rotationSpeed: Float,
    val shapeKind: Int
)
