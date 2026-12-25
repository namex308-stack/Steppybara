package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.content.CopyDeck
import com.example.core.AppLanguage
import com.example.ui.theme.SteppyColors
import com.example.viewmodel.MilestoneEventType
import com.example.viewmodel.MilestoneFeedbackEvent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "pill_button",
    leadingIcon: (@Composable () -> Unit)? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SteppyColors.Pill,
            contentColor = SteppyColors.PillContent,
            disabledContainerColor = SteppyColors.NeutralBar,
            disabledContentColor = SteppyColors.Muted
        ),
        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
        modifier = modifier
            .heightIn(min = 52.dp)
            .testTag(testTag)
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun SecondaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "secondary_pill_button"
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, SteppyColors.CreamDeep),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SteppyColors.CardWhite,
            contentColor = SteppyColors.Ink
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

/**
 * Warm rounded companion speech bubble with a delicate pointer tail aimed at the capybara.
 */
@Composable
fun SpeechBubble(
    text: String,
    modifier: Modifier = Modifier,
    pointUp: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (pointUp) {
            SpeechTail(pointUp = true)
        }
        val cardModifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = SteppyColors.Shadow,
                spotColor = SteppyColors.Shadow
            )
        val bubbleContent: @Composable () -> Unit = {
            AnimatedContent(
                targetState = text,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                label = "speech_bubble_text"
            ) { animatedText ->
                Text(
                    text = animatedText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = SteppyColors.Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                )
            }
        }
        if (onClick != null) {
            Surface(
                onClick = onClick,
                modifier = cardModifier.testTag("speech_bubble_button"),
                shape = RoundedCornerShape(22.dp),
                color = SteppyColors.CardWhite,
                border = BorderStroke(1.dp, SteppyColors.CreamDeep),
                content = bubbleContent
            )
        } else {
            Surface(
                modifier = cardModifier,
                shape = RoundedCornerShape(22.dp),
                color = SteppyColors.CardWhite,
                border = BorderStroke(1.dp, SteppyColors.CreamDeep),
                content = bubbleContent
            )
        }
        if (!pointUp) {
            SpeechTail(pointUp = false)
        }
    }
}

@Composable
private fun SpeechTail(pointUp: Boolean) {
    Canvas(modifier = Modifier.size(width = 20.dp, height = 10.dp)) {
        val path = Path().apply {
            if (pointUp) {
                moveTo(0f, size.height)
                lineTo(size.width / 2f, 0f)
                lineTo(size.width, size.height)
            } else {
                moveTo(0f, 0f)
                lineTo(size.width / 2f, size.height)
                lineTo(size.width, 0f)
            }
            close()
        }
        drawPath(path, color = SteppyColors.CardWhite)
        val borderPath = Path().apply {
            if (pointUp) {
                moveTo(0f, size.height)
                lineTo(size.width / 2f, 0f)
                lineTo(size.width, size.height)
            } else {
                moveTo(0f, 0f)
                lineTo(size.width / 2f, size.height)
                lineTo(size.width, 0f)
            }
        }
        drawPath(borderPath, color = SteppyColors.CreamDeep, style = Stroke(width = 2f))
    }
}

@Composable
fun GoalProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    fillColor: Color = SteppyColors.Green,
    trackColor: Color = SteppyColors.CreamDeep
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 500),
        label = "goal_bar"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(999.dp))
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animated)
                .height(height)
                .clip(RoundedCornerShape(999.dp))
                .background(fillColor)
        )
    }
}

@Composable
fun ThinGoalRing(
    progress: Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 6.dp,
    activeColor: Color = SteppyColors.Green,
    trackColor: Color = SteppyColors.CreamDeep,
    showMilestoneTicks: Boolean = false,
    celebratePulseKey: Long = 0L,
    content: @Composable () -> Unit
) {
    val reduceMotion = rememberReduceMotion()
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 600),
        label = "goal_ring"
    )
    val pulseAnim = remember { Animatable(0f) }
    LaunchedEffect(celebratePulseKey, reduceMotion) {
        if (celebratePulseKey > 0L && !reduceMotion) {
            pulseAnim.snapTo(0f)
            pulseAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val center = Offset(size.width / 2f, size.height / 2f)
            val ringRadius = (size.minDimension - strokePx) / 2f

            // Transient celebratory halo ripple when a milestone is reached
            val pulse = pulseAnim.value
            if (pulse > 0.01f && pulse < 0.99f) {
                drawCircle(
                    color = activeColor.copy(alpha = (1f - pulse) * 0.45f),
                    radius = ringRadius + pulse * 14.dp.toPx(),
                    center = center,
                    style = Stroke(width = 3.dp.toPx() * (1f - pulse * 0.5f))
                )
            }

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            if (animated > 0f) {
                drawArc(
                    color = activeColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animated,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            if (showMilestoneTicks) {
                listOf(0.25f, 0.50f, 0.75f).forEach { fraction ->
                    val angleRad = ((-90f + 360f * fraction) * PI / 180.0)
                    val pt = Offset(
                        center.x + (cos(angleRad) * ringRadius).toFloat(),
                        center.y + (sin(angleRad) * ringRadius).toFloat()
                    )
                    val passed = animated >= fraction
                    drawCircle(
                        color = if (passed) Color.White else trackColor,
                        radius = strokePx * 0.58f,
                        center = pt
                    )
                    drawCircle(
                        color = if (passed) activeColor else SteppyColors.Muted.copy(alpha = 0.35f),
                        radius = strokePx * 0.34f,
                        center = pt
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun MilestoneReactionBanner(
    event: MilestoneFeedbackEvent?,
    petName: String,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = CopyDeck.strings(lang)
    AnimatedVisibility(
        visible = event != null,
        enter = fadeIn(tween(240)) + slideInVertically(tween(280)) { -it / 2 } + expandVertically(),
        exit = fadeOut(tween(200)) + slideOutVertically(tween(220)) { -it / 2 } + shrinkVertically(),
        modifier = modifier
    ) {
        if (event != null) {
            val isGold = event.type == MilestoneEventType.GOAL_REACHED ||
                event.type == MilestoneEventType.ACHIEVEMENT_UNLOCKED
            val accent = if (isGold) SteppyColors.Gold else SteppyColors.Green
            val bg = if (isGold) SteppyColors.GoldLight else SteppyColors.GreenLight
            val icon = when (event.type) {
                MilestoneEventType.GOAL_REACHED,
                MilestoneEventType.ACHIEVEMENT_UNLOCKED -> Icons.Filled.EmojiEvents
                MilestoneEventType.HALF_GOAL,
                MilestoneEventType.THREE_QUARTER_GOAL -> Icons.Filled.AutoAwesome
                MilestoneEventType.QUARTER_GOAL -> Icons.Filled.Bolt
            }
            val title = when (event.type) {
                MilestoneEventType.QUARTER_GOAL -> s.milestoneQuarterTitle
                MilestoneEventType.HALF_GOAL -> s.milestoneHalfTitle
                MilestoneEventType.THREE_QUARTER_GOAL -> s.milestoneThreeQuarterTitle
                MilestoneEventType.GOAL_REACHED -> s.milestoneGoalTitle
                MilestoneEventType.ACHIEVEMENT_UNLOCKED ->
                    event.badgeTitle?.let { "${s.milestoneBadgeTitle} · $it" } ?: s.milestoneBadgeTitle
            }

            Surface(
                onClick = onDismiss,
                shape = RoundedCornerShape(18.dp),
                color = bg,
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("milestone_reaction_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SteppyColors.CardWhite),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = SteppyColors.Ink,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = CopyDeck.format(s.milestoneSubPraise, mapOf("name" to petName)),
                            style = MaterialTheme.typography.labelSmall,
                            color = SteppyColors.Muted
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    modifier: Modifier = Modifier,
    accentColor: Color = SteppyColors.Green,
    icon: ImageVector? = null
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = SteppyColors.CardWhite,
        border = BorderStroke(1.dp, SteppyColors.CreamDeep)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(15.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = SteppyColors.Ink
            )
        }
    }
}

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SteppyColors.CardWhite,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(22.dp),
            color = containerColor,
            border = BorderStroke(1.dp, SteppyColors.CreamDeep),
            content = content
        )
    } else {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(22.dp),
            color = containerColor,
            border = BorderStroke(1.dp, SteppyColors.CreamDeep),
            content = content
        )
    }
}

@Composable
fun PreviewModeBanner(
    label: String,
    exitLabel: String,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("preview_mode_banner"),
        shape = RoundedCornerShape(16.dp),
        color = SteppyColors.GoldLight,
        border = BorderStroke(1.dp, SteppyColors.Gold)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = SteppyColors.Ink,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = onExit,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, SteppyColors.Gold),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("preview_exit_button")
            ) {
                Text(
                    text = exitLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = SteppyColors.Ink
                )
            }
        }
    }
}
