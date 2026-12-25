package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.content.CopyDeck
import com.example.core.CapyPose
import com.example.core.MoodState
import com.example.core.StageDef
import com.example.core.StepEngine
import com.example.feedback.SteppyFeedback
import com.example.share.ShareCardRenderer
import com.example.ui.components.CapybaraCompanion
import com.example.ui.components.CelebrationConfetti
import com.example.ui.components.CelebrationKind
import com.example.ui.components.CelebrationParticleBurst
import com.example.ui.components.EvolutionSceneBackdrop
import com.example.ui.components.PillButton
import com.example.ui.components.SecondaryPillButton
import com.example.ui.components.StatusPill
import com.example.ui.components.rememberReduceMotion
import com.example.ui.theme.SteppyColors
import com.example.viewmodel.MainUiState
import com.example.viewmodel.SharePayload
import kotlinx.coroutines.launch

@Composable
fun ShareCardModal(
    state: MainUiState,
    payload: SharePayload,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lang = state.profile.language
    val s = CopyDeck.strings(lang)
    val stageTitle = state.displayStageProgress.currentStage.title(lang)
    val headline = payload.headlineOverride ?: CopyDeck.format(
        s.shareHeadline,
        mapOf(
            "name" to state.profile.petName,
            "steps" to StepEngine.formatNumber(payload.steps)
        )
    )
    var isExporting by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SteppyColors.Ink.copy(alpha = 0.55f))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Live 4:5 preview card matching generated 1080x1350 bitmap
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = SteppyColors.Cream,
                    border = BorderStroke(2.dp, SteppyColors.CreamDeep),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 5f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = s.brand,
                            style = MaterialTheme.typography.labelLarge,
                            color = SteppyColors.Gold,
                            fontWeight = FontWeight.Bold
                        )
                        CapybaraCompanion(
                            pose = payload.pose,
                            contentDescription = state.profile.petName,
                            size = 185.dp,
                            accessoryKey = state.equippedAccessoryKey
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = StepEngine.formatNumber(payload.steps),
                                style = MaterialTheme.typography.displayMedium,
                                color = SteppyColors.Ink,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = headline,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SteppyColors.Ink,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = SteppyColors.Pill
                            ) {
                                Text(
                                    text = "${state.profile.petName} · $stageTitle",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SteppyColors.PillContent,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = s.tagline,
                                style = MaterialTheme.typography.labelSmall,
                                color = SteppyColors.Muted
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                PillButton(
                    text = if (isExporting) s.shareGenerating else s.shareBtn,
                    enabled = !isExporting,
                    onClick = {
                        isExporting = true
                        scope.launch {
                            runCatching {
                                ShareCardRenderer.renderAndShare(
                                    context = context,
                                    language = lang,
                                    petName = state.profile.petName,
                                    steps = payload.steps,
                                    stageTitle = stageTitle,
                                    headline = headline,
                                    tagline = s.tagline,
                                    pose = payload.pose,
                                    accessoryKey = state.equippedAccessoryKey
                                )
                            }
                            isExporting = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "share_card_export_button",
                    leadingIcon = {
                        if (isExporting) {
                            CircularProgressIndicator(
                                color = SteppyColors.PillContent,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.IosShare,
                                contentDescription = s.shareBtn,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
                SecondaryPillButton(
                    text = s.closeBtn,
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "share_card_close_button"
                )
            }
        }
    }
}

@Composable
fun StageUnlockOverlay(
    state: MainUiState,
    stage: StageDef,
    onContinue: () -> Unit,
    onShare: () -> Unit
) {
    val context = LocalContext.current
    val lang = state.profile.language
    val s = CopyDeck.strings(lang)
    val reduceMotion = rememberReduceMotion()
    var tapCelebrateCount by remember(stage.number) { mutableLongStateOf(0L) }
    val entranceScale = remember(stage.number) { Animatable(if (reduceMotion) 1f else 0.86f) }

    val burstTriggerKey = maxOf(state.evolutionCelebrationSeq, stage.number.toLong()) + tapCelebrateCount

    LaunchedEffect(stage.number, reduceMotion) {
        SteppyFeedback.playStageUnlock(context)
        if (!reduceMotion) {
            entranceScale.snapTo(0.86f)
            entranceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    Dialog(
        onDismissRequest = onContinue,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            EvolutionSceneBackdrop(stageNumber = stage.number, modifier = Modifier.fillMaxSize())
            CelebrationConfetti(
                visible = true,
                kind = CelebrationKind.EVOLUTION_MILESTONE,
                modifier = Modifier.fillMaxSize()
            )
            CelebrationParticleBurst(
                triggerKey = burstTriggerKey,
                kind = CelebrationKind.EVOLUTION_MILESTONE,
                originBiasY = 0.39f,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(28.dp)
                    .graphicsLayer {
                        scaleX = entranceScale.value
                        scaleY = entranceScale.value
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                StatusPill(label = s.unlockBanner, accentColor = SteppyColors.Gold)
                Spacer(Modifier.height(16.dp))
                CapybaraCompanion(
                    pose = CapyPose.FLEX,
                    contentDescription = stage.title(lang),
                    size = 250.dp,
                    scaleMultiplier = stage.scale,
                    isWalkingOrRunning = true,
                    mood = MoodState.GOAL_REACHED,
                    personality = state.profile.personality,
                    accessoryKey = state.equippedAccessoryKey,
                    evolutionPulseKey = burstTriggerKey,
                    celebrationKind = CelebrationKind.EVOLUTION_MILESTONE,
                    onTap = { tapCelebrateCount++ }
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = CopyDeck.format(
                        s.unlockTitle,
                        mapOf("name" to state.profile.petName, "stage" to stage.title(lang))
                    ),
                    style = MaterialTheme.typography.headlineMedium,
                    color = SteppyColors.Ink,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = s.unlockSubtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = SteppyColors.Muted,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(32.dp))
                PillButton(
                    text = s.shareBtn,
                    onClick = onShare,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp),
                    testTag = "stage_unlock_share_button"
                )
                Spacer(Modifier.height(12.dp))
                SecondaryPillButton(
                    text = s.continueBtn,
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp),
                    testTag = "stage_unlock_continue_button"
                )
            }
        }
    }
}

@Composable
fun SimpleInfoDialog(
    title: String,
    body: String,
    dismissLabel: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SteppyColors.CardWhite,
        titleContentColor = SteppyColors.Ink,
        textContentColor = SteppyColors.Muted,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Text(
                body,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissLabel, color = SteppyColors.Ink, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
fun NotificationPromptDialog(
    state: MainUiState,
    onResult: (accepted: Boolean) -> Unit
) {
    val lang = state.profile.language
    val s = CopyDeck.strings(lang)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onResult(granted)
    }

    AlertDialog(
        onDismissRequest = { onResult(false) },
        containerColor = SteppyColors.CardWhite,
        icon = {
            Icon(
                imageVector = Icons.Outlined.NotificationsActive,
                contentDescription = null,
                tint = SteppyColors.Green
            )
        },
        title = {
            Text(s.notifPromptTitle, style = MaterialTheme.typography.titleLarge, color = SteppyColors.Ink)
        },
        text = {
            Text(
                CopyDeck.format(s.notifPromptBody, mapOf("name" to state.profile.petName)),
                style = MaterialTheme.typography.bodyMedium,
                color = SteppyColors.Muted
            )
        },
        confirmButton = {
            TextButton(onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    onResult(true)
                }
            }) {
                Text(s.notifAllowBtn, color = SteppyColors.Green, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = { onResult(false) }) {
                Text(s.skipBtn, color = SteppyColors.Muted)
            }
        }
    )
}
