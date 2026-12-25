package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import com.example.content.CopyDeck
import com.example.core.AppLanguage
import com.example.core.CapyPose
import com.example.core.MotionActivityState
import com.example.core.StepEngine
import com.example.feedback.SteppyFeedback
import com.example.health.HealthConnectStepsProvider
import com.example.health.HealthSdkStatus
import com.example.ui.components.AmbientMagicParticles
import com.example.ui.components.CapybaraCompanion
import com.example.ui.components.CelebrationConfetti
import com.example.ui.components.CelebrationKind
import com.example.ui.components.CelebrationParticleBurst
import com.example.ui.components.EvolutionSceneBackdrop
import com.example.ui.components.GoalProgressBar
import com.example.ui.components.MilestoneReactionBanner
import com.example.ui.components.PillButton
import com.example.ui.components.PreviewModeBanner
import com.example.ui.components.SecondaryPillButton
import com.example.ui.components.SoftCard
import com.example.ui.components.SpeechBubble
import com.example.ui.components.StatusPill
import com.example.ui.components.rememberReduceMotion
import com.example.ui.theme.SteppyColors
import com.example.viewmodel.MainUiState
import com.example.viewmodel.MilestoneEventType
import com.example.viewmodel.SharePayload
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    state: MainUiState,
    requiredPermissions: Set<String>,
    onRefresh: () -> Unit,
    onTapCompanion: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenEvolution: () -> Unit,
    onOpenShare: (SharePayload) -> Unit,
    onExitPreview: () -> Unit = {},
    onDismissMilestone: () -> Unit = {}
) {
    val context = LocalContext.current
    val lang = state.profile.language
    val s = CopyDeck.strings(lang)

    // Auto-refresh Health Connect totals every 30s while Today is visible
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            onRefresh()
        }
    }

    // Auto-dismiss transient milestone banner after a gentle pause
    LaunchedEffect(state.milestoneEvent?.id) {
        if (state.milestoneEvent != null) {
            delay(3800)
            onDismissMilestone()
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) {
        onRefresh()
    }

    val locale = if (lang == AppLanguage.AR) Locale.forLanguageTag("ar-EG-u-nu-latn") else Locale.US
    val displaySteps = state.displayTodaySteps
    val todayDate = remember(displaySteps, state.isRefreshing) { LocalDate.now() }
    val dateLabel = remember(todayDate, locale) {
        todayDate.format(DateTimeFormatter.ofPattern("EEE, MMM d", locale))
    }

    val reduceMotion = rememberReduceMotion()
    val animatedDisplaySteps by animateIntAsState(
        targetValue = displaySteps,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 450),
        label = "today_steps_counter"
    )
    val displayLifetime = state.displayLifetimeSteps
    val displayStage = state.displayStageProgress
    val displayMotion = state.displayMotionActivity
    val displayPose = state.displayPose
    val displayMood = state.displayMood

    val isRunning = displayMotion == MotionActivityState.RUNNING
    val isMoving = displayMotion != MotionActivityState.STILL
    val goalReached = displaySteps >= state.profile.goal
    val remainingSteps = (state.profile.goal - displaySteps).coerceAtLeast(0)
    val progress = (displaySteps.toFloat() / state.profile.goal.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val percent = (progress * 100f).toInt().coerceIn(0, 100)

    var prevGoalReached by remember { mutableStateOf(goalReached) }
    var localGoalTransitionSeq by remember { mutableLongStateOf(0L) }
    LaunchedEffect(goalReached) {
        if (goalReached && !prevGoalReached) {
            localGoalTransitionSeq++
        }
        prevGoalReached = goalReached
    }

    val goalBurstTrigger = state.goalCelebrationSeq + localGoalTransitionSeq +
        (if (state.milestoneEvent?.type == MilestoneEventType.GOAL_REACHED) state.milestoneEvent.id else 0L)
    val evoBurstTrigger = state.evolutionCelebrationSeq
    val activeCelebrationKind = if (evoBurstTrigger > 0L && evoBurstTrigger >= goalBurstTrigger) {
        CelebrationKind.EVOLUTION_MILESTONE
    } else {
        CelebrationKind.DAILY_GOAL
    }
    val combinedBurstTrigger = when {
        goalBurstTrigger == 0L && evoBurstTrigger == 0L -> 0L
        else -> evoBurstTrigger * 1_000_003L + goalBurstTrigger
    }

    val deckBounceScale = remember { Animatable(1f) }
    LaunchedEffect(combinedBurstTrigger, reduceMotion) {
        if (combinedBurstTrigger > 0L && !reduceMotion) {
            deckBounceScale.snapTo(0.96f)
            deckBounceScale.animateTo(
                targetValue = 1.045f,
                animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
            )
            deckBounceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val (statusText, statusColor, statusIcon) = when (displayMotion) {
        MotionActivityState.RUNNING -> Triple(s.statusRunningMotion, SteppyColors.Green, Icons.Filled.Bolt)
        MotionActivityState.WALKING -> Triple(
            s.statusWalkingMotion,
            SteppyColors.Green,
            Icons.AutoMirrored.Filled.DirectionsWalk
        )
        MotionActivityState.STILL -> Triple(
            s.statusStill,
            if (goalReached) SteppyColors.Gold else SteppyColors.Muted,
            Icons.Outlined.Spa
        )
    }

    val speechText = CopyDeck.speechLine(
        lang = lang,
        mood = displayMood,
        tone = state.profile.tone,
        petName = state.profile.petName,
        variantIndex = state.speechVariant
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val viewportHeight = maxHeight.coerceAtLeast(440.dp)

        // Full-screen atmospheric scene backdrop behind synchronized companion
        EvolutionSceneBackdrop(
            stageNumber = displayStage.currentStage.number,
            modifier = Modifier.fillMaxSize()
        )
        AmbientMagicParticles(
            accentColor = if (goalReached) SteppyColors.Gold else SteppyColors.Green,
            modifier = Modifier.fillMaxSize()
        )
        if (goalReached) {
            CelebrationConfetti(
                visible = true,
                kind = activeCelebrationKind,
                modifier = Modifier.fillMaxSize()
            )
        }
        CelebrationParticleBurst(
            triggerKey = combinedBurstTrigger,
            kind = activeCelebrationKind,
            originBiasY = 0.43f,
            modifier = Modifier.fillMaxSize()
        )

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Full-screen companion showcase with step counter anchored underneath
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(viewportHeight)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (state.preview.enabled) {
                            PreviewModeBanner(
                                label = s.previewModeBanner,
                                exitLabel = s.previewExitBtn,
                                onExit = onExitPreview
                            )
                            Spacer(Modifier.height(6.dp))
                        }

                        // Compact floating top header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = dateLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SteppyColors.Muted
                                )
                                Text(
                                    text = state.profile.petName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = SteppyColors.Ink
                                )
                            }

                            StatusPill(
                                label = statusText,
                                accentColor = statusColor,
                                icon = statusIcon,
                                modifier = Modifier.testTag("today_motion_status_pill")
                            )

                            Spacer(Modifier.width(4.dp))

                            IconButton(
                                onClick = {
                                    SteppyFeedback.playSoftPop(context)
                                    onRefresh()
                                },
                                enabled = !state.isRefreshing,
                                modifier = Modifier.testTag("today_refresh_button")
                            ) {
                                if (state.isRefreshing) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = SteppyColors.Green,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = s.refreshStepsDesc,
                                        tint = SteppyColors.Muted,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = s.settingsTitle,
                                    tint = SteppyColors.Ink,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        MilestoneReactionBanner(
                            event = state.milestoneEvent,
                            petName = state.profile.petName,
                            lang = lang,
                            onDismiss = onDismissMilestone,
                            modifier = Modifier.padding(top = 6.dp)
                        )

                        // Full-screen synchronized animal stage filling available vertical + horizontal space
                        val milestonePulseKey = (state.milestoneEvent?.id ?: 0L) + localGoalTransitionSeq + state.goalCelebrationSeq
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CapybaraCompanion(
                                pose = displayPose,
                                contentDescription = state.profile.petName,
                                fillContainer = true,
                                scaleMultiplier = displayStage.currentStage.scale.coerceIn(0.92f, 1.08f),
                                isWalkingOrRunning = isMoving,
                                isRunning = isRunning,
                                mood = displayMood,
                                personality = state.profile.personality,
                                accessoryKey = state.equippedAccessoryKey,
                                milestonePulseKey = milestonePulseKey,
                                evolutionPulseKey = evoBurstTrigger,
                                celebrationKind = activeCelebrationKind,
                                onTap = onTapCompanion,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(Modifier.height(6.dp))

                        // Prominent step counter deck shown directly underneath the animal
                        SoftCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    scaleX = deckBounceScale.value
                                    scaleY = deckBounceScale.value
                                }
                                .testTag("today_step_counter_deck"),
                            containerColor = SteppyColors.CardWhite.copy(alpha = 0.94f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = StepEngine.formatNumber(animatedDisplaySteps),
                                                style = MaterialTheme.typography.displayLarge,
                                                color = SteppyColors.Ink,
                                                modifier = Modifier.testTag("today_steps_number")
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = if (goalReached) SteppyColors.GoldLight else SteppyColors.CreamSurface,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (goalReached) SteppyColors.Gold else SteppyColors.CreamDeep
                                                )
                                            ) {
                                                Text(
                                                    text = "$percent%",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (goalReached) SteppyColors.Gold else SteppyColors.Ink,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = CopyDeck.formatGoal(state.profile.goal, lang),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = SteppyColors.Muted
                                            )
                                            Text(
                                                text = "·",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = SteppyColors.Muted
                                            )
                                            if (goalReached) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.CheckCircle,
                                                        contentDescription = null,
                                                        tint = SteppyColors.Gold,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = s.goalReachedBadge,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = SteppyColors.Gold,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    text = CopyDeck.format(
                                                        s.stepsRemainingToGoal,
                                                        mapOf("remaining" to StepEngine.formatNumber(remainingSteps))
                                                    ),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = SteppyColors.Muted
                                                )
                                            }
                                        }
                                    }

                                    IconButton(
                                        onClick = {
                                            onOpenShare(
                                                SharePayload(
                                                    steps = displaySteps,
                                                    pose = when {
                                                        goalReached -> CapyPose.FLEX
                                                        displaySteps > 0 -> displayPose
                                                        else -> CapyPose.PORTRAIT
                                                    }
                                                )
                                            )
                                        },
                                        modifier = Modifier.testTag(
                                            if (goalReached) "today_share_goal_button" else "today_share_button"
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.IosShare,
                                            contentDescription = s.shareBtn,
                                            tint = if (goalReached) SteppyColors.Gold else SteppyColors.Green,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(10.dp))
                                GoalProgressBar(
                                    progress = progress,
                                    height = 8.dp,
                                    fillColor = if (goalReached) SteppyColors.Gold else SteppyColors.Green
                                )
                            }
                        }
                    }
                }

                // Secondary companion details reachable smoothly on scroll below the full-screen stage
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier.widthIn(max = 560.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SpeechBubble(
                            text = speechText,
                            pointUp = true,
                            onClick = {
                                SteppyFeedback.playSoftPop(context)
                                onTapCompanion()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        when {
                            state.sdkStatus == HealthSdkStatus.AVAILABLE && !state.hasHealthPermission -> {
                                Spacer(Modifier.height(14.dp))
                                SoftCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = SteppyColors.CreamSurface
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = s.permDeniedTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = SteppyColors.Ink
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = CopyDeck.format(
                                                s.permDeniedBody,
                                                mapOf("name" to state.profile.petName)
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SteppyColors.Muted,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        PillButton(
                                            text = s.allowAccessBtn,
                                            onClick = {
                                                runCatching { permLauncher.launch(requiredPermissions) }
                                                    .onFailure {
                                                        HealthConnectStepsProvider.openHealthConnectSettings(context)
                                                    }
                                            },
                                            testTag = "today_allow_access_button"
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        SecondaryPillButton(
                                            text = s.openSettingsBtn,
                                            onClick = {
                                                HealthConnectStepsProvider.openHealthConnectSettings(context)
                                            },
                                            testTag = "today_open_hc_settings_button"
                                        )
                                    }
                                }
                            }
                            state.sdkStatus == HealthSdkStatus.UPDATE_REQUIRED -> {
                                Spacer(Modifier.height(14.dp))
                                SoftCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = SteppyColors.CreamSurface
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = s.hcUpdateTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = SteppyColors.Ink
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = s.hcUpdateBody,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SteppyColors.Muted,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        PillButton(
                                            text = s.installHealthConnectBtn,
                                            onClick = {
                                                HealthConnectStepsProvider.openPlayStoreForHealthConnect(context)
                                            },
                                            testTag = "today_install_hc_button"
                                        )
                                    }
                                }
                            }
                            state.sdkStatus == HealthSdkStatus.UNAVAILABLE -> {
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = SteppyColors.CreamSurface,
                                    border = BorderStroke(1.dp, SteppyColors.CreamDeep)
                                ) {
                                    Text(
                                        text = s.hcUnavailableShort,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SteppyColors.Muted,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        SoftCard(
                            onClick = onOpenEvolution,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("today_evolution_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = s.lifetimeLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SteppyColors.Muted
                                        )
                                        Text(
                                            text = StepEngine.formatNumber(displayLifetime),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = SteppyColors.Ink,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.AutoAwesome,
                                            contentDescription = null,
                                            tint = SteppyColors.Gold,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = CopyDeck.format(
                                                    s.stageLabel,
                                                    mapOf("num" to displayStage.currentStage.number.toString())
                                                ),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SteppyColors.Gold
                                            )
                                            Text(
                                                text = displayStage.currentStage.title(lang),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = SteppyColors.Ink
                                            )
                                        }
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = SteppyColors.Muted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                GoalProgressBar(
                                    progress = displayStage.progressFraction,
                                    height = 6.dp,
                                    fillColor = if (displayStage.currentStage.number >= 6) {
                                        SteppyColors.Gold
                                    } else {
                                        SteppyColors.Green
                                    }
                                )
                                Spacer(Modifier.height(6.dp))
                                val nextStage = displayStage.nextStage
                                Text(
                                    text = if (nextStage != null) {
                                        CopyDeck.format(
                                            s.evoRemaining,
                                            mapOf(
                                                "remaining" to StepEngine.formatNumber(displayStage.remainingSteps),
                                                "nextStage" to nextStage.title(lang)
                                            )
                                        )
                                    } else {
                                        CopyDeck.format(s.evoMaxReached, mapOf("name" to state.profile.petName))
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SteppyColors.Muted
                                )
                            }
                        }

                        Spacer(Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}
