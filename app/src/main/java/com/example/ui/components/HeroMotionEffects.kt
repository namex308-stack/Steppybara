package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.feedback.SteppyFeedback
import com.example.ui.theme.SteppyColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private class SparkleParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var life: Float,
    val maxLife: Float,
    val color: Color,
    val isRing: Boolean = false
)

/**
 * Full-screen interactive living capybara hero with:
 * - Ken Burns slow breathing zoom and gentle organic pan
 * - Rotating volumetric golden sunbeams & layered atmospheric bokeh
 * - Swaying botanical leaves & meadow breeze motes
 * - Tap-to-pet physics particle burst + haptic feedback + spring squish
 */
@Composable
fun FullScreenCapyHero(
    @DrawableRes imageResId: Int = R.drawable.img_welcome_hero_1797952352947,
    contentDescription: String,
    modifier: Modifier = Modifier,
    onTapAt: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val reduceMotion = rememberReduceMotion()

    var squishActive by remember { mutableStateOf(false) }
    val particles = remember { mutableStateListOf<SparkleParticle>() }
    var frameTick by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(squishActive) {
        if (squishActive) {
            delay(150)
            squishActive = false
        }
    }

    // Physics update loop only ticks frames while active tap particles exist
    LaunchedEffect(particles.size > 0) {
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
                    if (p.life >= p.maxLife) {
                        iter.remove()
                    } else if (p.isRing) {
                        p.size += 360f * dt
                    } else {
                        p.x += p.vx * dt
                        p.y += p.vy * dt
                        p.vy += 260f * dt // gentle floaty gravity
                        p.vx *= 0.96f
                    }
                }
                frameTick += dt
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "hero_ambient")
    val slowPhase by if (!reduceMotion) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "slow_phase"
        )
    } else remember { mutableFloatStateOf(0f) }

    val breathe by if (!reduceMotion) {
        infinite.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.045f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "hero_breathe"
        )
    } else remember { mutableFloatStateOf(1f) }

    val shimmerShift by if (!reduceMotion) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer"
        )
    } else remember { mutableFloatStateOf(0f) }

    val squishX by animateFloatAsState(
        targetValue = if (squishActive) 1.045f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "hero_squish_x"
    )
    val squishY by animateFloatAsState(
        targetValue = if (squishActive) 0.965f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "hero_squish_y"
    )
    val hopY by animateFloatAsState(
        targetValue = if (squishActive) -14f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "hero_hop"
    )

    val moteSpecs = remember {
        val rng = Random(108)
        List(24) {
            MoteSpec(
                x = rng.nextFloat(),
                y = rng.nextFloat() * 0.85f,
                radius = 2.5f + rng.nextFloat() * 6.5f,
                speed = 0.6f + rng.nextFloat() * 1.4f,
                phase = rng.nextFloat() * 6.28f,
                isBokeh = it % 4 == 0
            )
        }
    }

    val isPreview = LocalInspectionMode.current
    val heroBitmap by produceState<ImageBitmap?>(initialValue = null, imageResId, isPreview) {
        if (!isPreview) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    val opts = BitmapFactory.Options().apply {
                        inPreferredConfig = Bitmap.Config.RGB_565
                    }
                    BitmapFactory.decodeResource(context.resources, imageResId, opts)?.asImageBitmap()
                }.getOrNull()
            }
        }
    }
    val heroAlpha by animateFloatAsState(
        targetValue = if (isPreview || heroBitmap != null) 1f else 0f,
        animationSpec = tween(durationMillis = 280),
        label = "hero_fade_in"
    )
    val leafAnchors = remember {
        listOf(
            Triple(0.12f, 0.20f, 0.0f),
            Triple(0.86f, 0.26f, 1.8f),
            Triple(0.16f, 0.58f, 3.3f),
            Triple(0.88f, 0.54f, 4.9f)
        )
    }
    val scrimBrush = remember {
        Brush.verticalGradient(
            0.0f to Color(0x38FFFDF9),
            0.12f to Color.Transparent,
            0.62f to Color.Transparent,
            0.80f to Color(0xD6FAF6EE),
            1.0f to Color(0xF5FAF6EE)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SteppyColors.Cream)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    squishActive = true
                    SteppyFeedback.playPet(context)
                    spawnTapBurst(particles, offset)
                    onTapAt?.invoke()
                }
            }
            .testTag("welcome_hero_surface")
    ) {
        // Layer 1: Full-bleed vibrant 9:16 joyful hero illustration decoded off main thread
        // Reading animation floats strictly inside graphicsLayer skips recomposition every frame.
        val imageModifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val panX = sin(slowPhase) * 6f
                val panY = cos(slowPhase * 0.7f) * 6f
                alpha = heroAlpha
                scaleX = (breathe + 0.03f) * squishX
                scaleY = (breathe + 0.03f) * squishY
                translationX = panX * density
                translationY = (panY + hopY) * density
            }
        if (isPreview) {
            Image(
                painter = painterResource(id = imageResId),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = imageModifier
            )
        } else {
            val loaded = heroBitmap
            if (loaded != null) {
                Image(
                    bitmap = loaded,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = imageModifier
                )
            }
        }

        // Layer 2: Cached volumetric sun rays path (zero per-frame Path allocations)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val sunCenter = Offset(w * 0.5f, h * 0.34f)
                    val combinedRays = Path().apply {
                        val rayCount = 10
                        val halfSpread = w * 0.075f
                        val topY = -h * 0.18f
                        repeat(rayCount) { i ->
                            val angleRad = (i * 36.0) * PI / 180.0
                            val cosA = cos(angleRad).toFloat()
                            val sinA = sin(angleRad).toFloat()
                            val dx1 = -halfSpread
                            val dy1 = topY - sunCenter.y
                            val dx2 = halfSpread
                            val dy2 = topY - sunCenter.y
                            moveTo(sunCenter.x, sunCenter.y)
                            lineTo(sunCenter.x + dx1 * cosA - dy1 * sinA, sunCenter.y + dx1 * sinA + dy1 * cosA)
                            lineTo(sunCenter.x + dx2 * cosA - dy2 * sinA, sunCenter.y + dx2 * sinA + dy2 * cosA)
                            close()
                        }
                    }
                    onDrawBehind {
                        rotate(degrees = (slowPhase * 180f / PI.toFloat()) * 0.22f, pivot = sunCenter) {
                            drawPath(combinedRays, color = Color(0x14FFE6A3))
                        }
                    }
                }
        )

        // Layer 3: Cached light sweep shader & zero-allocation layered bokeh, dust motes & leaves
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val sweepHalfWidth = w * 0.22f
                    val sweepBrush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, Color(0x16FFF9E6), Color.Transparent),
                        start = Offset(-sweepHalfWidth, 0f),
                        end = Offset(sweepHalfWidth, h)
                    )
                    onDrawBehind {
                        if (!reduceMotion) {
                            val sweepX = (shimmerShift * 2.2f - 0.6f) * w
                            translate(left = sweepX) {
                                drawRect(
                                    brush = sweepBrush,
                                    topLeft = Offset(-sweepHalfWidth, 0f),
                                    size = Size(sweepHalfWidth * 2f, h)
                                )
                            }
                        }

                        moteSpecs.forEach { m ->
                            val dx = sin(slowPhase * m.speed + m.phase) * 18f * density
                            val dy = cos(slowPhase * m.speed * 0.7f + m.phase) * 22f * density
                            val twinkle = 0.45f + 0.55f * sin(slowPhase * 2.5f + m.phase)
                            val cx = m.x * w + dx
                            val cy = m.y * h + dy
                            if (m.isBokeh) {
                                val r = m.radius * 3.4f * density
                                drawCircle(
                                    color = Color(0xFFFDE8AC).copy(alpha = 0.08f * twinkle),
                                    radius = r,
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    color = Color(0xFFFDE8AC).copy(alpha = 0.14f * twinkle),
                                    radius = r * 0.62f,
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    color = Color(0xFFFFF8E2).copy(alpha = 0.22f * twinkle),
                                    radius = r * 0.28f,
                                    center = Offset(cx, cy)
                                )
                            } else {
                                drawCircle(
                                    color = Color(0xFFFFF8E2).copy(alpha = 0.75f * twinkle),
                                    radius = m.radius * density,
                                    center = Offset(cx, cy)
                                )
                            }
                        }

                        leafAnchors.forEach { (fx, fy, ph) ->
                            val lx = w * fx + sin(slowPhase + ph) * 16f * density
                            val ly = h * fy + cos(slowPhase * 1.2f + ph) * 14f * density
                            val rot = sin(slowPhase * 1.5f + ph) * 24f + 22f
                            rotate(degrees = rot, pivot = Offset(lx, ly)) {
                                drawOval(
                                    color = SteppyColors.Green.copy(alpha = 0.24f),
                                    topLeft = Offset(lx - 13f * density, ly - 6f * density),
                                    size = Size(26f * density, 12f * density)
                                )
                            }
                        }
                    }
                }
        )

        // Layer 4: Interactive tap-to-pet physics sparkles & expanding rings
        if (particles.isNotEmpty()) {
            // Read frameTick so Canvas redraws each animation frame
            val tick = frameTick
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (tick < 0f) return@Canvas
                particles.forEach { p ->
                    val alpha = (1f - (p.life / p.maxLife)).coerceIn(0f, 1f)
                    if (p.isRing) {
                        drawCircle(
                            color = p.color.copy(alpha = alpha * 0.65f),
                            radius = p.size,
                            center = Offset(p.x, p.y),
                            style = Stroke(width = 4f * alpha + 1f)
                        )
                    } else {
                        val s = p.size * (0.5f + 0.5f * alpha)
                        val star = Path().apply {
                            moveTo(p.x, p.y - s)
                            lineTo(p.x + s * 0.28f, p.y - s * 0.28f)
                            lineTo(p.x + s, p.y)
                            lineTo(p.x + s * 0.28f, p.y + s * 0.28f)
                            lineTo(p.x, p.y + s)
                            lineTo(p.x - s * 0.28f, p.y + s * 0.28f)
                            lineTo(p.x - s, p.y)
                            lineTo(p.x - s * 0.28f, p.y - s * 0.28f)
                            close()
                        }
                        drawPath(star, color = p.color.copy(alpha = alpha))
                    }
                }
            }
        }

        // Layer 5: Soft editorial top & bottom scrims so top-right button & welcome message stay crystal clear
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimBrush)
        )
    }
}

private data class MoteSpec(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speed: Float,
    val phase: Float,
    val isBokeh: Boolean
)

private fun spawnTapBurst(particles: MutableList<SparkleParticle>, origin: Offset) {
    val palette = listOf(
        Color(0xFFE5B13B),
        Color(0xFF4C9A5F),
        Color(0xFFF3974B),
        Color(0xFFFFFCF0)
    )
    // Expanding golden halo ring
    particles.add(
        SparkleParticle(
            x = origin.x,
            y = origin.y,
            vx = 0f,
            vy = 0f,
            size = 24f,
            life = 0f,
            maxLife = 0.55f,
            color = Color(0xFFD9A641),
            isRing = true
        )
    )
    val rng = Random(System.nanoTime())
    repeat(12) { idx ->
        val angle = (idx / 12f) * (2f * PI).toFloat() + (rng.nextFloat() - 0.5f) * 0.4f
        val speed = 130f + rng.nextFloat() * 210f
        particles.add(
            SparkleParticle(
                x = origin.x,
                y = origin.y,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed - 90f,
                size = 12f + rng.nextFloat() * 14f,
                life = 0f,
                maxLife = 0.65f + rng.nextFloat() * 0.4f,
                color = palette[idx % palette.size]
            )
        )
    }
}

/**
 * Ambient foreground sparkle layer for TodayScreen hero when users tap the capybara or view the stage.
 */
@Composable
fun AmbientMagicParticles(
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    if (reduceMotion) return

    val infinite = rememberInfiniteTransition(label = "today_magic")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "magic_phase"
    )
    val specks = remember {
        val rng = Random(77)
        List(14) {
            Triple(rng.nextFloat(), rng.nextFloat() * 0.65f, 3f + rng.nextFloat() * 4.5f)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        specks.forEachIndexed { idx, (fx, fy, r) ->
            val dx = sin(phase * (0.8f + idx * 0.08f) + idx) * 14f * density
            val dy = cos(phase * (0.6f + idx * 0.06f) + idx * 1.1f) * 16f * density
            val alpha = 0.16f + 0.24f * (0.5f + 0.5f * sin(phase * 2.1f + idx))
            drawCircle(
                color = accentColor.copy(alpha = alpha),
                radius = r * density,
                center = Offset(fx * w + dx, fy * h + dy)
            )
        }
    }
}
