package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import kotlin.math.min
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.Accessories
import com.example.core.CapyPose
import com.example.core.MoodState
import com.example.core.Personality
import com.example.feedback.SteppyFeedback
import com.example.ui.theme.SteppyColors
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        }.getOrDefault(1f)
        scale == 0f
    }
}

private enum class BurstShape {
    RING,
    STAR,
    HEART,
    RIBBON
}

private class CompanionBurstParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var angleDeg: Float,
    var spinDegPerSec: Float,
    var life: Float,
    val maxLife: Float,
    val color: Color,
    val shape: BurstShape
)

/**
 * Isolated, memoized animated capybara companion.
 * Features mood- and personality-driven idle motion (breathing squash-stretch, organic sway,
 * sleeping Zzz motes, walking puffs, milestone halo sparkles), interactive tap-to-pet bursts,
 * and multi-beat elastic celebration bounces when daily goals or evolution milestones are reached.
 */
@Composable
fun CapybaraCompanion(
    pose: CapyPose,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 240.dp,
    fillContainer: Boolean = false,
    scaleMultiplier: Float = 1f,
    isWalkingOrRunning: Boolean = false,
    isRunning: Boolean = false,
    mood: MoodState = defaultMoodForPose(pose),
    personality: Personality = Personality.CALM,
    accessoryKey: String = Accessories.KEY_NONE,
    milestonePulseKey: Long = 0L,
    evolutionPulseKey: Long = 0L,
    celebrationKind: CelebrationKind = CelebrationKind.DAILY_GOAL,
    onTap: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val reduceMotion = rememberReduceMotion()
    var squishActive by remember { mutableStateOf(false) }
    val particles = remember { mutableStateListOf<CompanionBurstParticle>() }
    var frameTick by remember { mutableFloatStateOf(0f) }
    val milestoneRingAnim = remember { Animatable(0f) }

    val celebrateYAnim = remember { Animatable(0f) }
    val celebrateScaleXAnim = remember { Animatable(1f) }
    val celebrateScaleYAnim = remember { Animatable(1f) }
    val celebrateTiltAnim = remember { Animatable(0f) }

    LaunchedEffect(squishActive) {
        if (squishActive) {
            delay(140)
            squishActive = false
        }
    }

    val combinedCelebrationTrigger = when {
        evolutionPulseKey > 0L && milestonePulseKey > 0L ->
            (evolutionPulseKey * 1_000_003L) + milestonePulseKey
        evolutionPulseKey > 0L -> evolutionPulseKey * 1_000_003L
        milestonePulseKey > 0L -> milestonePulseKey
        else -> 0L
    }
    val isMajorCelebration = evolutionPulseKey > 0L ||
        celebrationKind == CelebrationKind.EVOLUTION_MILESTONE ||
        mood == MoodState.GOAL_REACHED

    // Reactive multi-beat elastic bounce + golden burst whenever a goal or evolution milestone fires
    LaunchedEffect(combinedCelebrationTrigger, reduceMotion) {
        if (combinedCelebrationTrigger > 0L) {
            if (reduceMotion) {
                celebrateYAnim.snapTo(0f)
                celebrateScaleXAnim.snapTo(1f)
                celebrateScaleYAnim.snapTo(1f)
                celebrateTiltAnim.snapTo(0f)
                return@LaunchedEffect
            }

            spawnMilestoneBurst(particles, isMajorCelebration = isMajorCelebration)
            val firstPeakY = if (isMajorCelebration) -34f else -20f
            val secondPeakY = if (isMajorCelebration) -16f else -8f
            val stretchY = if (isMajorCelebration) 1.11f else 1.07f
            val stretchX = if (isMajorCelebration) 0.91f else 0.95f

            coroutineScope {
                launch {
                    milestoneRingAnim.snapTo(0f)
                    milestoneRingAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
                    )
                }
                launch {
                    // Anticipation -> Primary joyful jump -> Cushion land -> Happy second hop -> Settle
                    celebrateYAnim.animateTo(5f, tween(80, easing = FastOutSlowInEasing))
                    celebrateYAnim.animateTo(
                        firstPeakY,
                        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
                    )
                    celebrateYAnim.animateTo(4f, tween(130, easing = FastOutSlowInEasing))
                    celebrateYAnim.animateTo(
                        secondPeakY,
                        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
                    )
                    celebrateYAnim.animateTo(
                        0f,
                        spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
                    )
                }
                launch {
                    celebrateScaleXAnim.animateTo(1.09f, tween(80, easing = FastOutSlowInEasing))
                    celebrateScaleXAnim.animateTo(stretchX, tween(180, easing = FastOutSlowInEasing))
                    celebrateScaleXAnim.animateTo(1.08f, tween(130, easing = FastOutSlowInEasing))
                    celebrateScaleXAnim.animateTo(0.96f, tween(140, easing = FastOutSlowInEasing))
                    celebrateScaleXAnim.animateTo(
                        1f,
                        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
                    )
                }
                launch {
                    celebrateScaleYAnim.animateTo(0.89f, tween(80, easing = FastOutSlowInEasing))
                    celebrateScaleYAnim.animateTo(stretchY, tween(180, easing = FastOutSlowInEasing))
                    celebrateScaleYAnim.animateTo(0.91f, tween(130, easing = FastOutSlowInEasing))
                    celebrateScaleYAnim.animateTo(1.05f, tween(140, easing = FastOutSlowInEasing))
                    celebrateScaleYAnim.animateTo(
                        1f,
                        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
                    )
                }
                launch {
                    celebrateTiltAnim.animateTo(0f, tween(70))
                    celebrateTiltAnim.animateTo(if (isMajorCelebration) -5.5f else -3.2f, tween(170, easing = FastOutSlowInEasing))
                    celebrateTiltAnim.animateTo(if (isMajorCelebration) 4.0f else 2.2f, tween(150, easing = FastOutSlowInEasing))
                    celebrateTiltAnim.animateTo(if (isMajorCelebration) -2.2f else -1.2f, tween(140, easing = FastOutSlowInEasing))
                    celebrateTiltAnim.animateTo(
                        0f,
                        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
                    )
                }
            }
        }
    }

    // Transient frame loop only runs while tap/milestone burst particles are alive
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
                    if (p.life >= p.maxLife) {
                        iter.remove()
                    } else if (p.shape == BurstShape.RING) {
                        p.size += 260f * dt
                    } else {
                        p.x += p.vx * dt
                        p.y += p.vy * dt
                        p.vy += 170f * dt
                        p.vx *= 0.96f
                        p.angleDeg += p.spinDegPerSec * dt
                    }
                }
                frameTick += dt
            }
        }
    }

    val isSleepingPose = pose == CapyPose.SLEEP_A || pose == CapyPose.SLEEP_B || pose == CapyPose.LYING_LEAF
    val isGoalOrHalf = mood == MoodState.GOAL_REACHED || mood == MoodState.HALF_GOAL
    val showRichIdleOverlay = (fillContainer || size >= 140.dp) && !reduceMotion

    val infinite = rememberInfiniteTransition(label = "capy_motion")

    val breathDuration = when {
        isRunning -> 900
        isWalkingOrRunning -> 1500
        mood == MoodState.GOAL_REACHED -> 1700
        isSleepingPose -> 3200
        personality == Personality.PLAYFUL -> 2000
        else -> 2400
    }
    val breathTarget = when {
        isRunning -> 1.036f
        mood == MoodState.GOAL_REACHED -> 1.032f
        isSleepingPose -> 1.028f
        personality == Personality.BRAVE -> 1.026f
        else -> 1.022f
    }

    val breatheScale by infinite.animateFloat(
        initialValue = 1.00f,
        targetValue = if (reduceMotion) 1.008f else breathTarget,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = breathDuration, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    val idlePhase by if (!reduceMotion) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "idle_phase"
        )
    } else remember { mutableFloatStateOf(0f) }

    val activeStepMotion = isWalkingOrRunning || isRunning
    val bobAmplitude = if (isRunning) 10f else 5f
    val bobPeriodMs = if (isRunning) 200 else 360
    val bobRotAmplitude = if (isRunning) 3.4f else 1.8f

    val bobY by if (activeStepMotion && !reduceMotion) {
        infinite.animateFloat(
            initialValue = -bobAmplitude,
            targetValue = bobAmplitude,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = bobPeriodMs, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bob_y"
        )
    } else remember { mutableFloatStateOf(0f) }

    val bobRot by if (activeStepMotion && !reduceMotion) {
        infinite.animateFloat(
            initialValue = -bobRotAmplitude,
            targetValue = bobRotAmplitude,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = bobPeriodMs, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bob_rot"
        )
    } else remember { mutableFloatStateOf(0f) }

    val squishY by animateFloatAsState(
        targetValue = if (squishActive) 0.89f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "squish_y"
    )
    val squishX by animateFloatAsState(
        targetValue = if (squishActive) 1.07f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "squish_x"
    )

    val auraAlpha by animateFloatAsState(
        targetValue = when {
            mood == MoodState.GOAL_REACHED -> 0.42f
            mood == MoodState.HALF_GOAL -> 0.28f
            isWalkingOrRunning -> 0.20f
            else -> 0.08f
        },
        animationSpec = tween(durationMillis = 500),
        label = "mood_aura_alpha"
    )

    val tapModifier = if (onTap != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null
        ) {
            squishActive = true
            if (!reduceMotion && (fillContainer || size >= 110.dp)) {
                spawnTapHeartBurst(particles)
            }
            SteppyFeedback.playPet(context)
            onTap.invoke()
        }
    } else {
        Modifier
    }

    // Subtle organic sway + tilt parameters driven cleanly by idlePhase in draw/graphicsLayer phase
    val swayAmplitudeX = when {
        activeStepMotion -> 0f
        isSleepingPose -> 1.5f
        personality == Personality.PLAYFUL -> 3.4f
        else -> 2.3f
    }
    val tiltAmplitude = when {
        activeStepMotion -> 0f
        isSleepingPose -> 0.45f
        mood == MoodState.GOAL_REACHED -> 1.6f
        personality == Personality.PLAYFUL -> 1.4f
        else -> 0.8f
    }

    val auraColor = when (mood) {
        MoodState.GOAL_REACHED -> SteppyColors.Gold
        MoodState.HALF_GOAL, MoodState.ACTIVE_RUN, MoodState.WALKING -> SteppyColors.Green
        else -> Color(0xFFF3D487)
    }

    BoxWithConstraints(
        modifier = if (fillContainer) {
            modifier
                .fillMaxSize()
                .testTag("capybara_companion")
                .then(tapModifier)
        } else {
            modifier
                .size(size)
                .testTag("capybara_companion")
                .then(tapModifier)
        },
        contentAlignment = Alignment.Center
    ) {
        val showHalo = fillContainer || min(maxWidth.value, maxHeight.value) >= 110f
        // Ambient mood halo + subtle celebration rays behind the companion
        if (showHalo) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val pulseBoost = 0.88f + 0.12f * sin(idlePhase * 2f)
                val radius = this.size.minDimension * 0.48f * pulseBoost
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            auraColor.copy(alpha = auraAlpha),
                            auraColor.copy(alpha = auraAlpha * 0.35f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )

                // Expanding halo ring on milestone trigger
                val ringT = milestoneRingAnim.value
                if (ringT > 0.01f && ringT < 0.99f) {
                    val ringRadius = this.size.minDimension * (0.28f + 0.24f * ringT)
                    val ringAlpha = (1f - ringT).coerceIn(0f, 1f) * 0.72f
                    drawCircle(
                        color = if (mood == MoodState.GOAL_REACHED) SteppyColors.Gold.copy(alpha = ringAlpha)
                        else SteppyColors.Green.copy(alpha = ringAlpha),
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = 3.5.dp.toPx() * (1f - ringT * 0.6f))
                    )
                }

                // Subtle rotating sunburst rays when daily goal is reached
                if (mood == MoodState.GOAL_REACHED && !reduceMotion) {
                    val rotDeg = (idlePhase * 180f / PI.toFloat()) * 0.25f
                    rotate(degrees = rotDeg, pivot = center) {
                        val rayCount = 8
                        val innerR = this.size.minDimension * 0.30f
                        val outerR = this.size.minDimension * 0.48f
                        repeat(rayCount) { i ->
                            val angle = (i * (360f / rayCount)) * PI.toFloat() / 180f
                            val p1 = Offset(center.x + cos(angle) * innerR, center.y + sin(angle) * innerR)
                            val p2 = Offset(center.x + cos(angle) * outerR, center.y + sin(angle) * outerR)
                            drawLine(
                                color = SteppyColors.Gold.copy(alpha = 0.24f),
                                start = p1,
                                end = p2,
                                strokeWidth = 2.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }

        // Grounded ambient shadow ellipse scaled purely in draw phase (zero per-frame recomposition)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.58f)
                .height(22.dp)
                .offset(y = (-12).dp)
                .graphicsLayer {
                    val totalLift = bobY + celebrateYAnim.value
                    val s = (1f + (totalLift / 56f)).coerceIn(0.58f, 1.16f)
                    scaleX = s
                    scaleY = s
                }
                .drawWithCache {
                    val drawSize = this.size
                    val brush = Brush.radialGradient(
                        colors = listOf(Color(0x281A1A1A), Color.Transparent),
                        center = Offset(drawSize.width / 2f, drawSize.height / 2f),
                        radius = drawSize.width / 2f
                    )
                    onDrawBehind {
                        drawOval(
                            brush = brush,
                            topLeft = Offset.Zero,
                            size = drawSize
                        )
                    }
                }
        )

        // Outer layer composites the completed, feathered artwork onto the screen using Multiply
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val swayX = if (reduceMotion) 0f else sin(idlePhase) * swayAmplitudeX
                    val tilt = if (reduceMotion) 0f else sin(idlePhase * 1.3f) * tiltAmplitude
                    val squashBreatheX = if (isSleepingPose) 1f - (breatheScale - 1f) * 0.28f else breatheScale
                    scaleX = scaleMultiplier * squashBreatheX * squishX * celebrateScaleXAnim.value
                    scaleY = scaleMultiplier * breatheScale * squishY * celebrateScaleYAnim.value
                    translationX = swayX * density
                    translationY = (bobY + celebrateYAnim.value) * density
                    rotationZ = bobRot + tilt + celebrateTiltAnim.value
                    compositingStrategy = CompositingStrategy.Offscreen
                    blendMode = BlendMode.Multiply
                },
            contentAlignment = Alignment.Center
        ) {
            // Inner Crossfade draws opaque SrcOver image inside the offscreen buffer
            Crossfade(
                targetState = pose,
                animationSpec = tween(durationMillis = 250),
                label = "pose_crossfade"
            ) { currentPose ->
                Image(
                    painter = painterResource(id = CapyDrawableMapper.drawableFor(currentPose)),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            // Cached radial alpha feather mask dissolves extreme square corners into the backdrop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val drawSize = this.size
                        val radius = drawSize.minDimension * 0.5f
                        val maskBrush = Brush.radialGradient(
                            0.0f to Color.White,
                            0.76f to Color.White,
                            1.0f to Color.Transparent,
                            center = Offset(drawSize.width / 2f, drawSize.height / 2f),
                            radius = radius
                        )
                        onDrawBehind {
                            drawRect(brush = maskBrush, blendMode = BlendMode.DstIn)
                        }
                    }
            )
        }

        // Crisp code-drawn accessory layered on top (no Multiply so gold/orange stays luminous)
        if (accessoryKey != Accessories.KEY_NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val swayX = if (reduceMotion) 0f else sin(idlePhase) * swayAmplitudeX
                        val tilt = if (reduceMotion) 0f else sin(idlePhase * 1.3f) * tiltAmplitude
                        val squashBreatheX = if (isSleepingPose) 1f - (breatheScale - 1f) * 0.28f else breatheScale
                        scaleX = scaleMultiplier * squashBreatheX * squishX * celebrateScaleXAnim.value
                        scaleY = scaleMultiplier * breatheScale * squishY * celebrateScaleYAnim.value
                        translationX = swayX * density
                        translationY = (bobY + celebrateYAnim.value) * density
                        rotationZ = bobRot + tilt + celebrateTiltAnim.value
                    }
            ) {
                AccessoryOverlay(accessoryKey = accessoryKey)
            }
        }

        // Ambient mood cues above/around companion (sleep Zzz glyphs, milestone stars, running puffs)
        if (showRichIdleOverlay) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height
                when {
                    isGoalOrHalf && !isSleepingPose -> {
                        val starColor = if (mood == MoodState.GOAL_REACHED) SteppyColors.Gold else SteppyColors.Green
                        val anchors = listOf(
                            Triple(0.18f, 0.24f, 0f),
                            Triple(0.84f, 0.22f, 1.5f),
                            Triple(0.15f, 0.66f, 3.0f),
                            Triple(0.86f, 0.62f, 4.4f)
                        )
                        anchors.forEach { (fx, fy, ph) ->
                            val twinkle = (0.35f + 0.65f * (0.5f + 0.5f * sin(idlePhase * 3f + ph)))
                            val cx = w * fx + cos(idlePhase + ph) * 4f * density
                            val cy = h * fy + sin(idlePhase * 1.4f + ph) * 5f * density
                            val r = (5.5f + 2.5f * twinkle) * density
                            drawSparkleStar(Offset(cx, cy), r, starColor.copy(alpha = twinkle * 0.85f))
                        }
                    }
                    isSleepingPose && !activeStepMotion -> {
                        // Three softly rising dreamy Z glyphs near upper-right
                        repeat(3) { i ->
                            val t = ((idlePhase / (2f * PI).toFloat()) + i * 0.33f) % 1f
                            val zx = w * (0.68f + i * 0.04f) + sin(t * 6.28f) * 4f * density
                            val zy = h * (0.30f - t * 0.16f)
                            val zAlpha = sin(t * PI).toFloat().coerceIn(0f, 1f) * 0.68f
                            val zSize = (6.5f + t * 4.5f) * density
                            val zPath = Path().apply {
                                moveTo(zx - zSize * 0.5f, zy - zSize * 0.5f)
                                lineTo(zx + zSize * 0.5f, zy - zSize * 0.5f)
                                lineTo(zx - zSize * 0.5f, zy + zSize * 0.5f)
                                lineTo(zx + zSize * 0.5f, zy + zSize * 0.5f)
                            }
                            drawPath(
                                path = zPath,
                                color = Color(0xFF7B8FA8).copy(alpha = zAlpha),
                                style = Stroke(
                                    width = 1.8.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                    activeStepMotion -> {
                        // Gentle breeze / footstep dust motes near paws (brisker when running)
                        val count = if (isRunning) 5 else 3
                        val speedMul = if (isRunning) 4f else 2f
                        repeat(count) { i ->
                            val t = ((idlePhase * speedMul / (2f * PI).toFloat()) + i * (1f / count)) % 1f
                            val px = w * (0.26f - t * (if (isRunning) 0.18f else 0.10f))
                            val py = h * (0.76f - i * 0.025f - t * 0.05f)
                            val pAlpha = (1f - t) * (if (isRunning) 0.55f else 0.38f)
                            drawCircle(
                                color = SteppyColors.Gold.copy(alpha = pAlpha),
                                radius = ((if (isRunning) 4.2f else 3.2f) + t * 3.5f) * density,
                                center = Offset(px, py)
                            )
                        }
                    }
                }
            }
        }

        // Transient tap-to-pet & milestone celebration particles
        if (particles.isNotEmpty()) {
            val tick = frameTick
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (tick < 0f) return@Canvas
                val w = this.size.width
                val h = this.size.height
                particles.forEach { p ->
                    val alpha = (1f - (p.life / p.maxLife)).coerceIn(0f, 1f)
                    val center = Offset(w * 0.5f + p.x * density, h * 0.48f + p.y * density)
                    when (p.shape) {
                        BurstShape.RING -> drawCircle(
                            color = p.color.copy(alpha = alpha * 0.7f),
                            radius = p.size * density,
                            center = center,
                            style = Stroke(width = (3.5f * alpha + 1f) * density)
                        )
                        BurstShape.STAR -> drawSparkleStar(
                            center = center,
                            radius = p.size * (0.55f + 0.45f * alpha) * density,
                            color = p.color.copy(alpha = alpha)
                        )
                        BurstShape.HEART -> drawWarmHeart(
                            center = center,
                            radius = p.size * (0.65f + 0.35f * alpha) * density,
                            color = p.color.copy(alpha = alpha)
                        )
                        BurstShape.RIBBON -> {
                            val rw = p.size * 1.55f * density
                            val rh = p.size * 0.72f * density
                            rotate(degrees = p.angleDeg, pivot = center) {
                                drawRoundRect(
                                    color = p.color.copy(alpha = alpha),
                                    topLeft = Offset(center.x - rw / 2f, center.y - rh / 2f),
                                    size = Size(rw, rh),
                                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun defaultMoodForPose(pose: CapyPose): MoodState = when (pose) {
    CapyPose.FLEX -> MoodState.GOAL_REACHED
    CapyPose.RUN_A, CapyPose.RUN_B -> MoodState.ACTIVE_RUN
    CapyPose.WALK -> MoodState.WALKING
    CapyPose.LYING_LEAF -> MoodState.NIGHT_REST
    else -> MoodState.ZERO_STEPS
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkleStar(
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

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWarmHeart(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path().apply {
        val r = radius
        moveTo(center.x, center.y + r * 0.72f)
        cubicTo(
            center.x - r * 1.15f, center.y + r * 0.05f,
            center.x - r * 0.85f, center.y - r * 0.85f,
            center.x, center.y - r * 0.25f
        )
        cubicTo(
            center.x + r * 0.85f, center.y - r * 0.85f,
            center.x + r * 1.15f, center.y + r * 0.05f,
            center.x, center.y + r * 0.72f
        )
        close()
    }
    drawPath(path, color = color)
}

private fun spawnTapHeartBurst(particles: MutableList<CompanionBurstParticle>) {
    particles.add(
        CompanionBurstParticle(
            x = 0f,
            y = 0f,
            vx = 0f,
            vy = 0f,
            size = 22f,
            angleDeg = 0f,
            spinDegPerSec = 0f,
            life = 0f,
            maxLife = 0.45f,
            color = SteppyColors.Gold,
            shape = BurstShape.RING
        )
    )
    val palette = listOf(Color(0xFFE97E6B), SteppyColors.Gold, SteppyColors.Green, Color(0xFFF3974B))
    val rng = Random(System.nanoTime())
    repeat(9) { idx ->
        val angle = (-PI * 0.85 + (idx / 8.0) * PI * 0.7).toFloat() + (rng.nextFloat() - 0.5f) * 0.25f
        val speed = 62f + rng.nextFloat() * 58f
        particles.add(
            CompanionBurstParticle(
                x = (rng.nextFloat() - 0.5f) * 24f,
                y = -12f,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed - 22f,
                size = 6.5f + rng.nextFloat() * 4.5f,
                angleDeg = rng.nextFloat() * 360f,
                spinDegPerSec = (rng.nextFloat() - 0.5f) * 180f,
                life = 0f,
                maxLife = 0.55f + rng.nextFloat() * 0.25f,
                color = palette[idx % palette.size],
                shape = if (idx % 2 == 0) BurstShape.HEART else BurstShape.STAR
            )
        )
    }
}

private fun spawnMilestoneBurst(
    particles: MutableList<CompanionBurstParticle>,
    isMajorCelebration: Boolean = true
) {
    particles.add(
        CompanionBurstParticle(
            x = 0f,
            y = 0f,
            vx = 0f,
            vy = 0f,
            size = if (isMajorCelebration) 34f else 28f,
            angleDeg = 0f,
            spinDegPerSec = 0f,
            life = 0f,
            maxLife = 0.72f,
            color = SteppyColors.Gold,
            shape = BurstShape.RING
        )
    )
    if (isMajorCelebration) {
        particles.add(
            CompanionBurstParticle(
                x = 0f,
                y = 0f,
                vx = 0f,
                vy = 0f,
                size = 18f,
                angleDeg = 0f,
                spinDegPerSec = 0f,
                life = 0f,
                maxLife = 0.80f,
                color = SteppyColors.Green,
                shape = BurstShape.RING
            )
        )
    }
    val palette = listOf(
        SteppyColors.Gold,
        SteppyColors.Green,
        Color(0xFFF3974B),
        SteppyColors.Terracotta,
        Color(0xFFFFF5CC)
    )
    val rng = Random(System.nanoTime())
    val particleCount = if (isMajorCelebration) 28 else 18
    repeat(particleCount) { idx ->
        val angle = (idx.toFloat() / particleCount) * (2f * PI).toFloat() + (rng.nextFloat() - 0.5f) * 0.25f
        val speed = (if (isMajorCelebration) 92f else 76f) + rng.nextFloat() * 88f
        val shape = when {
            idx % 5 == 0 -> BurstShape.HEART
            idx % 2 == 0 -> BurstShape.STAR
            else -> BurstShape.RIBBON
        }
        particles.add(
            CompanionBurstParticle(
                x = 0f,
                y = -4f,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed - (if (isMajorCelebration) 42f else 26f),
                size = 6.5f + rng.nextFloat() * 6f,
                angleDeg = rng.nextFloat() * 360f,
                spinDegPerSec = (rng.nextFloat() - 0.5f) * 320f,
                life = 0f,
                maxLife = (if (isMajorCelebration) 0.92f else 0.72f) + rng.nextFloat() * 0.38f,
                color = palette[idx % palette.size],
                shape = shape
            )
        )
    }
}
