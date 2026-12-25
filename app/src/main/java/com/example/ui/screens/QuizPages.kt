package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.content.CopyDeck
import com.example.core.AppLanguage
import com.example.core.CapyPose
import com.example.core.CheerTone
import com.example.core.Personality
import com.example.core.StepEngine
import com.example.core.WalkMotive
import com.example.core.WalkTime
import com.example.feedback.SteppyFeedback
import com.example.ui.components.CapybaraCompanion
import com.example.ui.theme.SteppyColors
import java.util.Locale

/**
 * Animated linear capsule progress track with step counter badge ("1 of 5").
 */
@Composable
fun QuizProgressBar(
    stepNumber: Int,
    totalSteps: Int = 5,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val s = CopyDeck.strings(lang)
    val targetFraction = (stepNumber.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "quiz_progress"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(SteppyColors.CreamDeep)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(SteppyColors.Green, SteppyColors.Gold)
                        )
                    )
            )
        }
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = SteppyColors.CardWhite,
            border = BorderStroke(1.dp, SteppyColors.CreamDeep)
        ) {
            Text(
                text = CopyDeck.format(
                    s.quizStepOf,
                    mapOf("step" to stepNumber.toString(), "total" to totalSteps.toString())
                ),
                style = MaterialTheme.typography.labelSmall,
                color = SteppyColors.Ink,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

/**
 * Editorial quiz header pairing a reactive Capybara coach medallion with eyebrow, bold headline,
 * and helpful contextual subtitle.
 */
@Composable
fun QuizHeroHeader(
    eyebrow: String,
    title: String,
    subtitle: String,
    companionPose: CapyPose,
    showCompanion: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (showCompanion) {
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFFFF8E5), SteppyColors.GoldLight)
                            )
                        )
                        .border(1.5.dp, SteppyColors.CreamDeep, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    CapybaraCompanion(
                        pose = companionPose,
                        contentDescription = title,
                        size = 70.dp,
                        onTap = {}
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SteppyColors.GoldLight.copy(alpha = 0.85f)
                ) {
                    Text(
                        text = eyebrow,
                        style = MaterialTheme.typography.labelSmall,
                        color = SteppyColors.Gold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = SteppyColors.Ink,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = SteppyColors.Muted
        )
    }
}

@Composable
fun QuizGoalPage(
    selectedGoal: Int,
    lang: AppLanguage,
    onSelectGoal: (Int) -> Unit
) {
    val s = CopyDeck.strings(lang)
    val coachPose = when {
        selectedGoal >= 10_000 -> CapyPose.FLEX
        selectedGoal >= 8_000 -> CapyPose.RUN_A
        selectedGoal >= 6_000 -> CapyPose.WALK
        else -> CapyPose.IDLE_STAND
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        QuizHeroHeader(
            eyebrow = s.quizQ1Eyebrow,
            title = s.quizQ1,
            subtitle = s.quizQ1Subtitle,
            companionPose = coachPose
        )
        Spacer(Modifier.height(20.dp))

        val goals = listOf(4000, 6000, 8000, 10000)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            goals.forEachIndexed { idx, goalVal ->
                val isSelected = selectedGoal == goalVal
                val iconTint = when (idx) {
                    0 -> Color(0xFF6B9B76)
                    1 -> SteppyColors.Green
                    2 -> SteppyColors.Gold
                    else -> Color(0xFFD97C36)
                }
                val iconBg = iconTint.copy(alpha = 0.14f)

                FlagshipOptionCard(
                    title = "${StepEngine.formatNumber(goalVal)} ${s.stepsUnit}",
                    subtitle = CopyDeck.goalSubtitle(goalVal, lang),
                    badge = if (goalVal == 6000) s.quizRecommended else null,
                    icon = when (idx) {
                        0 -> Icons.Outlined.Spa
                        1 -> Icons.AutoMirrored.Filled.DirectionsWalk
                        2 -> Icons.Filled.Bolt
                        else -> Icons.Outlined.Celebration
                    },
                    iconTint = iconTint,
                    iconBg = iconBg,
                    selected = isSelected,
                    trailingContent = {
                        PaceDots(activeCount = idx + 1, selected = isSelected)
                    },
                    onClick = { onSelectGoal(goalVal) },
                    testTag = "quiz_goal_$goalVal"
                )
            }
        }
    }
}

@Composable
fun QuizWalkTimePage(
    selectedWalkTime: WalkTime,
    lang: AppLanguage,
    onSelectWalkTime: (WalkTime) -> Unit
) {
    val s = CopyDeck.strings(lang)
    val coachPose = when (selectedWalkTime) {
        WalkTime.MORNING -> CapyPose.ORANGE
        WalkTime.AFTERNOON -> CapyPose.WALK
        WalkTime.EVENING -> CapyPose.LYING_LEAF
        WalkTime.ANY -> CapyPose.IDLE_STAND
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        QuizHeroHeader(
            eyebrow = s.quizQ2Eyebrow,
            title = s.quizQ2,
            subtitle = s.quizQ2Subtitle,
            companionPose = coachPose
        )
        Spacer(Modifier.height(22.dp))

        val items = WalkTime.entries
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { wt ->
                        val (icon, tint) = when (wt) {
                            WalkTime.MORNING -> Icons.Outlined.WbTwilight to Color(0xFFD98735)
                            WalkTime.AFTERNOON -> Icons.Outlined.WbSunny to SteppyColors.Gold
                            WalkTime.EVENING -> Icons.Outlined.NightsStay to Color(0xFF5D769D)
                            WalkTime.ANY -> Icons.Filled.AutoAwesome to SteppyColors.Green
                        }
                        TimeGridTile(
                            title = CopyDeck.walkTimeShort(wt, lang),
                            timeText = String.format(Locale.US, "%02d:%02d", wt.defaultHour, wt.defaultMinute),
                            subtitle = CopyDeck.walkTimeDesc(wt, lang).substringAfter("· ").trim(),
                            icon = icon,
                            tint = tint,
                            selected = selectedWalkTime == wt,
                            onClick = { onSelectWalkTime(wt) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            testTag = "quiz_time_${wt.key}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuizTonePage(
    selectedTone: CheerTone,
    lang: AppLanguage,
    onSelectTone: (CheerTone) -> Unit
) {
    val s = CopyDeck.strings(lang)
    val coachPose = when (selectedTone) {
        CheerTone.GENTLE -> CapyPose.IDLE_STAND
        CheerTone.PLAYFUL -> CapyPose.SHY
        CheerTone.ENERGETIC -> CapyPose.FLEX
        CheerTone.QUIET -> CapyPose.SLEEP_B
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        QuizHeroHeader(
            eyebrow = s.quizQ3Eyebrow,
            title = s.quizQ3,
            subtitle = s.quizQ3Subtitle,
            companionPose = coachPose
        )
        Spacer(Modifier.height(20.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CheerTone.entries.forEach { tone ->
                val (icon, tint) = when (tone) {
                    CheerTone.GENTLE -> Icons.Outlined.Spa to SteppyColors.Green
                    CheerTone.PLAYFUL -> Icons.Outlined.SentimentSatisfied to Color(0xFFD98735)
                    CheerTone.ENERGETIC -> Icons.Filled.Bolt to SteppyColors.Gold
                    CheerTone.QUIET -> Icons.Outlined.NotificationsOff to SteppyColors.Muted
                }
                FlagshipOptionCard(
                    title = CopyDeck.toneLabel(tone, lang),
                    subtitle = CopyDeck.toneSample(tone, lang),
                    subtitleItalic = true,
                    icon = icon,
                    iconTint = tint,
                    iconBg = tint.copy(alpha = 0.14f),
                    selected = selectedTone == tone,
                    onClick = { onSelectTone(tone) },
                    testTag = "quiz_tone_${tone.key}"
                )
            }
        }
    }
}

@Composable
fun QuizMotivePage(
    selectedMotive: WalkMotive,
    lang: AppLanguage,
    onSelectMotive: (WalkMotive) -> Unit
) {
    val s = CopyDeck.strings(lang)
    val coachPose = when (selectedMotive) {
        WalkMotive.HEALTH -> CapyPose.WALK
        WalkMotive.MIND -> CapyPose.ORANGE
        WalkMotive.HABIT -> CapyPose.IDLE_STAND
        WalkMotive.FUN -> CapyPose.PORTRAIT
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        QuizHeroHeader(
            eyebrow = s.quizQ4Eyebrow,
            title = s.quizQ4,
            subtitle = s.quizQ4Subtitle,
            companionPose = coachPose
        )
        Spacer(Modifier.height(20.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            WalkMotive.entries.forEach { motive ->
                val (icon, tint) = when (motive) {
                    WalkMotive.HEALTH -> Icons.Outlined.FavoriteBorder to Color(0xFFD16A5A)
                    WalkMotive.MIND -> Icons.Outlined.Spa to Color(0xFF5D8759)
                    WalkMotive.HABIT -> Icons.Outlined.CalendarToday to SteppyColors.Gold
                    WalkMotive.FUN -> Icons.Outlined.Celebration to Color(0xFFD98735)
                }
                FlagshipOptionCard(
                    title = CopyDeck.motiveLabel(motive, lang),
                    subtitle = CopyDeck.motiveDesc(motive, lang),
                    icon = icon,
                    iconTint = tint,
                    iconBg = tint.copy(alpha = 0.14f),
                    selected = selectedMotive == motive,
                    onClick = { onSelectMotive(motive) },
                    testTag = "quiz_motive_${motive.key}"
                )
            }
        }
    }
}

@Composable
fun QuizPersonalityPage(
    selectedPersonality: Personality,
    lang: AppLanguage,
    onSelectPersonality: (Personality) -> Unit
) {
    val s = CopyDeck.strings(lang)

    Column(modifier = Modifier.fillMaxWidth()) {
        QuizHeroHeader(
            eyebrow = s.quizQ5Eyebrow,
            title = s.quizQ5,
            subtitle = s.quizQ5Subtitle,
            companionPose = CapyPose.PORTRAIT,
            showCompanion = false
        )
        Spacer(Modifier.height(18.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Personality.entries.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { p ->
                        val previewPose = when (p) {
                            Personality.CALM -> CapyPose.IDLE_STAND
                            Personality.PLAYFUL -> CapyPose.SHY
                            Personality.BRAVE -> CapyPose.IDLE_BIG
                            Personality.SLEEPY -> CapyPose.SLEEP_B
                        }
                        val accent = when (p) {
                            Personality.CALM -> SteppyColors.Green
                            Personality.PLAYFUL -> Color(0xFFD98735)
                            Personality.BRAVE -> SteppyColors.Gold
                            Personality.SLEEPY -> Color(0xFF6B7F9E)
                        }
                        PersonalityGridCard(
                            title = CopyDeck.personalityLabel(p, lang),
                            trait = CopyDeck.personalityTrait(p, lang),
                            pose = previewPose,
                            accent = accent,
                            selected = selectedPersonality == p,
                            onClick = { onSelectPersonality(p) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            testTag = "quiz_personality_${p.key}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FlagshipOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    badge: String? = null,
    subtitleItalic: Boolean = false,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "opt_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) SteppyColors.GreenLight.copy(alpha = 0.72f) else SteppyColors.CardWhite,
        animationSpec = tween(200),
        label = "opt_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) SteppyColors.Green else SteppyColors.CreamDeep,
        animationSpec = tween(200),
        label = "opt_border"
    )

    Surface(
        onClick = {
            SteppyFeedback.playSoftPop(context)
            onClick()
        },
        interactionSource = interactionSource,
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 2.dp else 1.2.dp, borderColor),
        shadowElevation = if (selected) 4.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .heightIn(min = 74.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Leading icon medallion
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) iconTint.copy(alpha = 0.22f) else iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = SteppyColors.Ink,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (badge != null) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SteppyColors.GoldLight,
                            border = BorderStroke(1.dp, SteppyColors.Gold.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = SteppyColors.Gold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) SteppyColors.Ink.copy(alpha = 0.78f) else SteppyColors.Muted,
                    fontStyle = if (subtitleItalic) FontStyle.Italic else FontStyle.Normal
                )
                if (trailingContent != null) {
                    Spacer(Modifier.height(6.dp))
                    trailingContent()
                }
            }

            SelectionIndicator(selected = selected)
        }
    }
}

@Composable
private fun TimeGridTile(
    title: String,
    timeText: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "tile_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) SteppyColors.GreenLight.copy(alpha = 0.72f) else SteppyColors.CardWhite,
        animationSpec = tween(200),
        label = "tile_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) SteppyColors.Green else SteppyColors.CreamDeep,
        animationSpec = tween(200),
        label = "tile_border"
    )

    Surface(
        onClick = {
            SteppyFeedback.playSoftPop(context)
            onClick()
        },
        interactionSource = interactionSource,
        shape = RoundedCornerShape(24.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 2.dp else 1.2.dp, borderColor),
        shadowElevation = if (selected) 5.dp else 1.dp,
        modifier = modifier
            .scale(scale)
            .heightIn(min = 162.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(tint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(24.dp)
                    )
                }
                SelectionIndicator(selected = selected)
            }

            Spacer(Modifier.height(16.dp))

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = SteppyColors.Ink,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.labelLarge,
                    color = tint,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = SteppyColors.Muted,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun PersonalityGridCard(
    title: String,
    trait: String,
    pose: CapyPose,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "pers_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.13f) else SteppyColors.CardWhite,
        animationSpec = tween(220),
        label = "pers_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accent else SteppyColors.CreamDeep,
        animationSpec = tween(220),
        label = "pers_border"
    )

    Surface(
        onClick = {
            SteppyFeedback.playSoftPop(context)
            onClick()
        },
        interactionSource = interactionSource,
        shape = RoundedCornerShape(24.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 2.2.dp else 1.2.dp, borderColor),
        shadowElevation = if (selected) 6.dp else 1.dp,
        modifier = modifier
            .scale(scale)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                SelectionIndicator(selected = selected, activeColor = accent)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(102.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFFFFCF3), accent.copy(alpha = 0.14f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    CapybaraCompanion(
                        pose = pose,
                        contentDescription = title,
                        size = 92.dp
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = SteppyColors.Ink,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(4.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) accent.copy(alpha = 0.2f) else SteppyColors.CreamSurface
                ) {
                    Text(
                        text = trait,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) SteppyColors.Ink else SteppyColors.Muted,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PaceDots(activeCount: Int, selected: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(4) { idx ->
            val filled = idx < activeCount
            Box(
                modifier = Modifier
                    .size(width = if (filled && selected) 14.dp else 8.dp, height = 6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        when {
                            filled && selected -> SteppyColors.Green
                            filled -> SteppyColors.Gold.copy(alpha = 0.65f)
                            else -> SteppyColors.CreamDeep
                        }
                    )
            )
        }
    }
}

@Composable
private fun SelectionIndicator(
    selected: Boolean,
    activeColor: Color = SteppyColors.Green
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.85f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "check_scale"
    )
    if (selected) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = activeColor,
            modifier = Modifier
                .size(26.dp)
                .scale(scale)
        )
    } else {
        Box(
            modifier = Modifier
                .size(24.dp)
                .scale(scale)
                .border(1.8.dp, SteppyColors.NeutralBar, CircleShape)
        )
    }
}
