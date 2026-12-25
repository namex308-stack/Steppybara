package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import com.example.ui.theme.SteppyColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class CelebrationKind {
    DAILY_GOAL,
    EVOLUTION_MILESTONE
}

private enum class CelebrationParticleShape {
    RING,
    STAR,
    RIBBON,
    ORB,
    HEART
}

private class CelebrationParticle(
    var xDp: Float,
    var yDp: Float,
    var vxDp: Float,
    var vyDp: Float,
    var sizeDp: Float,
    var angleDeg: Float,
    var spinDegPerSec: Float,
    var flutterPhase: Float,
    var life: Float,
    val maxLife: Float,
    val delaySec: Float,
    val gravityDp: Float,
    val drag: Float,
    val color: Color,
    val shape: CelebrationParticleShape
)

/**
 * Physics-driven celebratory firework & confetti burst anchored around the companion.
 * Ticks frames strictly while particles are alive (zero idle overhead) and respects
 * the user's system reduce-motion setting.
 */
@Composable
fun CelebrationParticleBurst(
    triggerKey: Long,
    kind: CelebrationKind = CelebrationKind.DAILY_GOAL,
    originBiasY: Float = 0.44f,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    val particles = remember { mutableStateListOf<CelebrationParticle>() }
    var frameTick by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(triggerKey, kind, reduceMotion) {
        if (triggerKey <= 0L || reduceMotion) return@LaunchedEffect
        spawnCelebrationBurst(particles, kind)
    }

    LaunchedEffect(particles.isNotEmpty()) {
        if (particles.isEmpty()) return@LaunchedEffect
        var lastNanos = 0L
        while (particles.isNotEmpty()) {
            withFrameNanos { now ->
                if (lastNanos == 0L) lastNanos = now
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now
                val iter = particles.listIterator()
                while (iter.hasNext()) {
                    val p = iter.next()
                    p.life += dt
                    val activeTime = p.life - p.delaySec
                    if (activeTime < 0f) continue
                    if (activeTime >= p.maxLife) {
                        iter.remove()
                    } else if (p.shape == CelebrationParticleShape.RING) {
                        p.sizeDp += (if (kind == CelebrationKind.EVOLUTION_MILESTONE) 210f else 175f) * dt
                    } else {
                        p.xDp += p.vxDp * dt
                        p.yDp += p.vyDp * dt
                        p.vyDp += p.gravityDp * dt
                        val damping = (1f - p.drag * dt).coerceIn(0.85f, 1f)
                        p.vxDp *= damping
                        p.angleDeg += p.spinDegPerSec * dt
                    }
                }
                frameTick += dt
            }
        }
    }

    if (particles.isNotEmpty()) {
        val tick = frameTick
        Canvas(
            modifier = modifier
                .fillMaxSize()
                .testTag("celebration_particle_burst")
        ) {
            if (tick < 0f) return@Canvas
            val originX = size.width * 0.5f
            val originY = size.height * originBiasY

            particles.forEach { p ->
                val activeTime = p.life - p.delaySec
                if (activeTime < 0f) return@forEach
                val progress = (activeTime / p.maxLife).coerceIn(0f, 1f)
                val alpha = when {
                    progress < 0.12f -> progress / 0.12f
                    else -> (1f - ((progress - 0.12f) / 0.88f)).coerceIn(0f, 1f)
                }
                val flutterX = if (p.shape == CelebrationParticleShape.RIBBON) {
                    sin(activeTime * 9f + p.flutterPhase) * 6f * density
                } else 0f
                val center = Offset(
                    x = originX + p.xDp * density + flutterX,
                    y = originY + p.yDp * density
                )

                when (p.shape) {
                    CelebrationParticleShape.RING -> {
                        drawCircle(
                            color = p.color.copy(alpha = alpha * 0.68f),
                            radius = p.sizeDp * density,
                            center = center,
                            style = Stroke(width = (3.8f * alpha + 1.2f) * density)
                        )
                    }
                    CelebrationParticleShape.STAR -> {
                        val radius = p.sizeDp * (0.55f + 0.55f * (1f - progress * 0.5f)) * density
                        rotate(degrees = p.angleDeg, pivot = center) {
                            drawCelebrationStar(center, radius, p.color.copy(alpha = alpha))
                        }
                    }
                    CelebrationParticleShape.RIBBON -> {
                        val w = p.sizeDp * 1.65f * density
                        val h = p.sizeDp * 0.72f * density
                        val twistScale = 0.38f + 0.62f * kotlin.math.abs(cos(activeTime * 7f + p.flutterPhase))
                        rotate(degrees = p.angleDeg, pivot = center) {
                            drawRoundRect(
                                color = p.color.copy(alpha = alpha),
                                topLeft = Offset(center.x - w / 2f, center.y - (h * twistScale) / 2f),
                                size = Size(w, h * twistScale),
                                cornerRadius = CornerRadius(2.5f * density, 2.5f * density)
                            )
                        }
                    }
                    CelebrationParticleShape.ORB -> {
                        val radius = p.sizeDp * (0.6f + 0.4f * alpha) * density
                        drawCircle(
                            color = p.color.copy(alpha = alpha * 0.82f),
                            radius = radius,
                            center = center
                        )
                    }
                    CelebrationParticleShape.HEART -> {
                        val radius = p.sizeDp * (0.65f + 0.35f * alpha) * density
                        rotate(degrees = p.angleDeg * 0.25f, pivot = center) {
                            drawCelebrationHeart(center, radius, p.color.copy(alpha = alpha))
                        }
                    }
                }
            }
        }
    }
}

private fun spawnCelebrationBurst(
    particles: MutableList<CelebrationParticle>,
    kind: CelebrationKind
) {
    // Cap particle backlog if multiple triggers fire rapidly in succession
    if (particles.size > 90) {
        particles.clear()
    }

    val isEvolution = kind == CelebrationKind.EVOLUTION_MILESTONE
    val palette = if (isEvolution) {
        listOf(
            SteppyColors.Gold,
            SteppyColors.SunGlow,
            SteppyColors.Green,
            SteppyColors.Terracotta,
            Color(0xFFFFF8DF),
            Color(0xFFE7B64C)
        )
    } else {
        listOf(
            SteppyColors.Gold,
            SteppyColors.Green,
            SteppyColors.GrassMid,
            SteppyColors.Terracotta,
            Color(0xFFF3D487),
            Color(0xFFFFFCF0)
        )
    }

    // Concentric celebratory shockwave rings
    particles.add(
        CelebrationParticle(
            xDp = 0f,
            yDp = 0f,
            vxDp = 0f,
            vyDp = 0f,
            sizeDp = 24f,
            angleDeg = 0f,
            spinDegPerSec = 0f,
            flutterPhase = 0f,
            life = 0f,
            maxLife = 0.72f,
            delaySec = 0f,
            gravityDp = 0f,
            drag = 0f,
            color = SteppyColors.Gold,
            shape = CelebrationParticleShape.RING
        )
    )
    if (isEvolution) {
        particles.add(
            CelebrationParticle(
                xDp = 0f,
                yDp = 0f,
                vxDp = 0f,
                vyDp = 0f,
                sizeDp = 18f,
                angleDeg = 0f,
                spinDegPerSec = 0f,
                flutterPhase = 0f,
                life = 0f,
                maxLife = 0.78f,
                delaySec = 0.14f,
                gravityDp = 0f,
                drag = 0f,
                color = SteppyColors.Green,
                shape = CelebrationParticleShape.RING
            )
        )
    }

    val rng = Random(System.nanoTime())
    val count = if (isEvolution) 42 else 30

    repeat(count) { idx ->
        val angle = (idx.toFloat() / count) * (2f * PI).toFloat() + (rng.nextFloat() - 0.5f) * 0.28f
        val speed = (if (isEvolution) 105f else 90f) + rng.nextFloat() * 145f
        val shape = when {
            idx % 6 == 0 -> CelebrationParticleShape.HEART
            idx % 3 == 0 -> CelebrationParticleShape.STAR
            idx % 4 == 1 -> CelebrationParticleShape.ORB
            else -> CelebrationParticleShape.RIBBON
        }
        particles.add(
            CelebrationParticle(
                xDp = (rng.nextFloat() - 0.5f) * 18f,
                yDp = (rng.nextFloat() - 0.5f) * 14f,
                vxDp = cos(angle) * speed,
                vyDp = sin(angle) * speed - (if (isEvolution) 72f else 58f),
                sizeDp = when (shape) {
                    CelebrationParticleShape.STAR -> 7.5f + rng.nextFloat() * 5.5f
                    CelebrationParticleShape.HEART -> 7.0f + rng.nextFloat() * 3.5f
                    CelebrationParticleShape.ORB -> 3.8f + rng.nextFloat() * 3.2f
                    else -> 6.5f + rng.nextFloat() * 4.5f
                },
                angleDeg = rng.nextFloat() * 360f,
                spinDegPerSec = (rng.nextFloat() - 0.5f) * 340f,
                flutterPhase = rng.nextFloat() * (2f * PI).toFloat(),
                life = 0f,
                maxLife = (if (isEvolution) 1.35f else 1.15f) + rng.nextFloat() * 0.45f,
                delaySec = if (isEvolution && idx >= count / 2) 0.12f else 0f,
                gravityDp = if (shape == CelebrationParticleShape.ORB) 115f else 210f,
                drag = 0.85f,
                color = palette[idx % palette.size],
                shape = shape
            )
        )
    }
}

private fun DrawScope.drawCelebrationStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius * 0.28f, center.y - radius * 0.28f)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + radius * 0.28f, center.y + radius * 0.28f)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius * 0.28f, center.y + radius * 0.28f)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - radius * 0.28f, center.y - radius * 0.28f)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawCelebrationHeart(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y + radius * 0.72f)
        cubicTo(
            center.x - radius * 1.15f, center.y + radius * 0.05f,
            center.x - radius * 0.85f, center.y - radius * 0.85f,
            center.x, center.y - radius * 0.25f
        )
        cubicTo(
            center.x + radius * 0.85f, center.y - radius * 0.85f,
            center.x + radius * 1.15f, center.y + radius * 0.05f,
            center.x, center.y + radius * 0.72f
        )
        close()
    }
    drawPath(path, color = color)
}
