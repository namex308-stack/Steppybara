package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.content.CopyDeck
import com.example.core.Accessories
import com.example.core.AppLanguage
import com.example.core.CapyPose
import com.example.core.MoodState
import com.example.core.StageDef
import com.example.core.Stages
import com.example.core.StepEngine
import com.example.feedback.SteppyFeedback
import com.example.ui.components.CapybaraCompanion
import com.example.ui.components.CelebrationConfetti
import com.example.ui.components.CelebrationKind
import com.example.ui.components.CelebrationParticleBurst
import com.example.ui.components.EvolutionSceneBackdrop
import com.example.ui.components.GoalProgressBar
import com.example.ui.components.PreviewModeBanner
import com.example.ui.components.SoftCard
import com.example.ui.components.StatusPill
import com.example.ui.components.rememberReduceMotion
import com.example.ui.theme.SteppyColors
import com.example.viewmodel.MainUiState
import kotlinx.coroutines.delay

@Composable
fun EvolutionScreen(
    state: MainUiState,
    onTapCompanion: () -> Unit,
    onSelectAccessory: (String) -> Unit = {},
    onExitPreview: () -> Unit = {}
) {
    val context = LocalContext.current
    val lang = state.profile.language
    val s = CopyDeck.strings(lang)
    val sp = state.displayStageProgress
    val lifetime = state.displayLifetimeSteps
    val current = sp.currentStage
    val next = sp.nextStage
    val listState = rememberLazyListState()
    val reduceMotion = rememberReduceMotion()
    var inspectedStageNumber by remember(current.number) { mutableIntStateOf(current.number) }
    var prevStageNumber by remember { mutableIntStateOf(current.number) }
    var localStageTransitionSeq by remember { mutableLongStateOf(0L) }
    var showRecentEvoConfetti by remember { mutableStateOf(false) }
    val pillScale = remember { Animatable(1f) }

    LaunchedEffect(current.number) {
        if (current.number > prevStageNumber) {
            localStageTransitionSeq++
        }
        prevStageNumber = current.number
        listState.animateScrollToItem((current.number - 1).coerceIn(0, Stages.ALL.lastIndex))
    }

    val evolutionTriggerKey = state.evolutionCelebrationSeq + localStageTransitionSeq
    LaunchedEffect(evolutionTriggerKey, reduceMotion) {
        if (evolutionTriggerKey > 0L) {
            showRecentEvoConfetti = true
            if (!reduceMotion) {
                pillScale.snapTo(0.88f)
                pillScale.animateTo(
                    targetValue = 1.12f,
                    animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
                )
                pillScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            delay(3200)
            showRecentEvoConfetti = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        EvolutionSceneBackdrop(
            stageNumber = current.number,
            modifier = Modifier.fillMaxSize()
        )
        if (showRecentEvoConfetti) {
            CelebrationConfetti(
                visible = true,
                kind = CelebrationKind.EVOLUTION_MILESTONE,
                modifier = Modifier.fillMaxSize()
            )
        }
        CelebrationParticleBurst(
            triggerKey = evolutionTriggerKey,
            kind = CelebrationKind.EVOLUTION_MILESTONE,
            originBiasY = 0.30f,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (state.preview.enabled) {
                    PreviewModeBanner(
                        label = s.previewModeBanner,
                        exitLabel = s.previewExitBtn,
                        onExit = onExitPreview
                    )
                    Spacer(Modifier.height(10.dp))
                }

                Text(
                    text = s.evoTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = SteppyColors.Ink,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))

                StatusPill(
                    label = CopyDeck.format(s.stageLabel, mapOf("num" to current.number.toString())),
                    accentColor = if (current.number >= 6) SteppyColors.Gold else SteppyColors.Green,
                    modifier = Modifier.graphicsLayer {
                        scaleX = pillScale.value
                        scaleY = pillScale.value
                    }
                )

                Spacer(Modifier.height(6.dp))

                CapybaraCompanion(
                    pose = if (current.number >= 6) CapyPose.FLEX else CapyPose.IDLE_BIG,
                    contentDescription = current.title(lang),
                    size = 240.dp,
                    scaleMultiplier = current.scale,
                    mood = if (current.number >= 6) MoodState.GOAL_REACHED else state.displayMood,
                    personality = state.profile.personality,
                    accessoryKey = state.equippedAccessoryKey,
                    milestonePulseKey = state.milestoneEvent?.id ?: 0L,
                    evolutionPulseKey = evolutionTriggerKey,
                    celebrationKind = CelebrationKind.EVOLUTION_MILESTONE,
                    onTap = onTapCompanion
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.graphicsLayer {
                        scaleX = pillScale.value
                        scaleY = pillScale.value
                    }
                ) {
                    if (current.number >= 8) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = SteppyColors.Gold,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = current.title(lang),
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (current.number >= 6) SteppyColors.Gold else SteppyColors.Ink,
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = "${StepEngine.formatNumber(lifetime)} ${s.stepsUnit}",
                    style = MaterialTheme.typography.titleMedium,
                    color = SteppyColors.Muted
                )

                Spacer(Modifier.height(18.dp))

                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        GoalProgressBar(
                            progress = sp.progressFraction,
                            height = 12.dp,
                            fillColor = if (current.number >= 6) SteppyColors.Gold else SteppyColors.Green
                        )
                        Spacer(Modifier.height(10.dp))
                        val progressText = if (next != null) {
                            CopyDeck.format(
                                s.evoRemaining,
                                mapOf(
                                    "remaining" to StepEngine.formatNumber(sp.remainingSteps),
                                    "nextStage" to next.title(lang)
                                )
                            )
                        } else {
                            CopyDeck.format(s.evoMaxReached, mapOf("name" to state.profile.petName))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = progressText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SteppyColors.Ink,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${(sp.progressFraction * 100f).toInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (current.number >= 6) SteppyColors.Gold else SteppyColors.Green,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                // Unlockable code-drawn accessories picker
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = s.evoAccessoriesTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = SteppyColors.Ink
                    )
                    Text(
                        text = s.evoAccessoriesHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = SteppyColors.Muted
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("accessories_row")
            ) {
                items(Accessories.ALL, key = { it.key }) { acc ->
                    val unlocked = Accessories.isUnlocked(acc.key, current.number) || state.preview.enabled
                    val selected = state.equippedAccessoryKey == acc.key
                    FilterChip(
                        selected = selected,
                        enabled = unlocked,
                        onClick = { onSelectAccessory(acc.key) },
                        label = { Text(acc.title(lang)) },
                        leadingIcon = if (!unlocked) {
                            {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = s.evoLocked,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SteppyColors.CardWhite,
                            selectedContainerColor = SteppyColors.Pill,
                            selectedLabelColor = SteppyColors.PillContent,
                            disabledContainerColor = SteppyColors.CreamSurface,
                            disabledLabelColor = SteppyColors.Muted
                        ),
                        modifier = Modifier.testTag("accessory_chip_${acc.key}")
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            Text(
                text = s.evoAllStages,
                style = MaterialTheme.typography.titleLarge,
                color = SteppyColors.Ink,
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            )

            Spacer(Modifier.height(12.dp))

            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("evolution_stages_row")
            ) {
                items(Stages.ALL, key = { it.number }) { stage ->
                    val unlocked = stage.number <= current.number
                    StageCard(
                        stage = stage,
                        isCurrent = stage.number == current.number,
                        isSelected = stage.number == inspectedStageNumber,
                        isUnlocked = unlocked,
                        lang = lang,
                        stepsTemplate = s.evoStepsReq,
                        unlockedText = s.evoUnlocked,
                        lockedText = s.evoLocked,
                        stageLabelTemplate = s.stageLabel,
                        onClick = {
                            SteppyFeedback.playSoftPop(context)
                            inspectedStageNumber = stage.number
                        }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            val inspectedStage = Stages.ALL.firstOrNull { it.number == inspectedStageNumber } ?: current

            AnimatedContent(
                targetState = inspectedStage,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "stage_spotlight",
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) { stage ->
                val isStageUnlocked = stage.number <= current.number
                val accessory = Accessories.ALL.firstOrNull { it.requiredStage == stage.number }
                val canEquipAccessory = accessory != null &&
                    (Accessories.isUnlocked(accessory.key, current.number) || state.preview.enabled)
                val isAccessoryEquipped = accessory != null && state.equippedAccessoryKey == accessory.key

                SoftCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("evolution_stage_spotlight"),
                    containerColor = if (stage.number == current.number) {
                        SteppyColors.GoldLight.copy(alpha = 0.45f)
                    } else {
                        SteppyColors.CardWhite
                    }
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = CopyDeck.format(
                                        s.stageLabel,
                                        mapOf("num" to stage.number.toString())
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isStageUnlocked) SteppyColors.Gold else SteppyColors.Muted,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = stage.title(lang),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SteppyColors.Ink
                                )
                            }
                            StatusPill(
                                label = if (isStageUnlocked) s.evoUnlocked else s.evoLocked,
                                accentColor = if (isStageUnlocked) SteppyColors.Green else SteppyColors.Muted,
                                icon = if (isStageUnlocked) Icons.Filled.CheckCircle else Icons.Outlined.Lock
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = CopyDeck.format(
                                    s.evoUnlockedAt,
                                    mapOf("steps" to StepEngine.formatNumber(stage.minSteps))
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SteppyColors.Muted
                            )
                            if (!isStageUnlocked) {
                                val stepsAway = (stage.minSteps - lifetime).coerceAtLeast(0L)
                                Text(
                                    text = CopyDeck.format(
                                        s.evoMoreToUnlock,
                                        mapOf("remaining" to StepEngine.formatNumber(stepsAway))
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SteppyColors.Gold,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        if (accessory != null && accessory.key != Accessories.KEY_NONE) {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = SteppyColors.Gold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = CopyDeck.format(
                                            s.evoSpotlightKeepsake,
                                            mapOf("item" to accessory.title(lang))
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SteppyColors.Ink
                                    )
                                }
                                if (canEquipAccessory) {
                                    FilterChip(
                                        selected = isAccessoryEquipped,
                                        onClick = { onSelectAccessory(accessory.key) },
                                        label = { Text(accessory.title(lang)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = SteppyColors.Cream,
                                            selectedContainerColor = SteppyColors.Pill,
                                            selectedLabelColor = SteppyColors.PillContent
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun StageCard(
    stage: StageDef,
    isCurrent: Boolean,
    isSelected: Boolean,
    isUnlocked: Boolean,
    lang: AppLanguage,
    stepsTemplate: String,
    unlockedText: String,
    lockedText: String,
    stageLabelTemplate: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .width(154.dp)
            .alpha(if (isUnlocked || isSelected) 1f else 0.68f)
            .testTag("stage_card_${stage.number}"),
        shape = RoundedCornerShape(22.dp),
        color = when {
            isCurrent -> SteppyColors.GoldLight
            isUnlocked -> SteppyColors.CardWhite
            else -> SteppyColors.CreamSurface
        },
        border = BorderStroke(
            width = if (isSelected || isCurrent) 2.dp else 1.dp,
            color = when {
                isSelected && !isCurrent -> SteppyColors.Ink
                isCurrent -> SteppyColors.Gold
                else -> SteppyColors.CreamDeep
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = CopyDeck.format(stageLabelTemplate, mapOf("num" to stage.number.toString())),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isCurrent) SteppyColors.Gold else SteppyColors.Muted,
                    fontWeight = FontWeight.SemiBold
                )
                if (!isUnlocked) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = lockedText,
                        tint = SteppyColors.Muted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = stage.title(lang),
                style = MaterialTheme.typography.titleMedium,
                color = SteppyColors.Ink,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = CopyDeck.format(stepsTemplate, mapOf("steps" to StepEngine.formatNumber(stage.minSteps))),
                style = MaterialTheme.typography.labelMedium,
                color = SteppyColors.Muted
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (isUnlocked) unlockedText else lockedText,
                style = MaterialTheme.typography.labelSmall,
                color = if (isUnlocked) SteppyColors.Green else SteppyColors.Muted
            )
        }
    }
}
