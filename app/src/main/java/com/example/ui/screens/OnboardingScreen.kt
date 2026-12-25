package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import com.example.content.CopyDeck
import com.example.core.AppLanguage
import com.example.core.CapyPose
import com.example.core.NameValidator
import com.example.core.StepEngine
import com.example.core.WalkTime
import com.example.core.CheerTone
import com.example.core.Personality
import com.example.core.WalkMotive
import com.example.feedback.SteppyFeedback
import com.example.health.HealthConnectStepsProvider
import com.example.health.HealthSdkStatus
import com.example.ui.components.AmbientMagicParticles
import com.example.ui.components.CapybaraCompanion
import com.example.ui.components.FullScreenCapyHero
import com.example.ui.components.PillButton
import com.example.ui.components.SecondaryPillButton
import com.example.ui.components.SpeechBubble
import com.example.ui.theme.SteppyColors
import com.example.viewmodel.MainUiState
import com.example.viewmodel.OnboardingStep
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    state: MainUiState,
    requiredPermissions: Set<String>,
    onSelectLanguage: (AppLanguage) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSetGoal: (Int) -> Unit,
    onSetWalkTime: (WalkTime) -> Unit,
    onSetTone: (CheerTone) -> Unit,
    onSetMotive: (WalkMotive) -> Unit,
    onSetPersonality: (Personality) -> Unit,
    onNameChange: (String) -> Unit,
    onShuffleNames: () -> Unit,
    onConfirmName: () -> Unit,
    onStartImport: () -> Unit,
    onFinish: () -> Unit,
    onCancelRerun: () -> Unit
) {
    val context = LocalContext.current
    val lang = state.draftProfile.language
    val s = CopyDeck.strings(lang)

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) {
        onStartImport()
    }

    val isQuizStep = state.onboardingStep in listOf(
        OnboardingStep.QUIZ_1_GOAL,
        OnboardingStep.QUIZ_2_WALK_TIME,
        OnboardingStep.QUIZ_3_TONE,
        OnboardingStep.QUIZ_4_MOTIVE,
        OnboardingStep.QUIZ_5_PERSONALITY
    )

    BackHandler(enabled = state.onboardingStep != OnboardingStep.LANGUAGE || state.showQuizRerun) {
        if (state.showQuizRerun && state.onboardingStep == OnboardingStep.QUIZ_1_GOAL) {
            onCancelRerun()
        } else {
            onBack()
        }
    }

    // Dedicated full-bleed animated welcome hero for the initial landing screen
    if (state.onboardingStep == OnboardingStep.LANGUAGE && !state.showQuizRerun) {
        FullScreenWelcomeHero(
            lang = lang,
            onContinue = onNext
        )
        return
    }

    val layoutDirection = LocalLayoutDirection.current
    val rtlSign = if (layoutDirection == LayoutDirection.Rtl) -1 else 1

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFCF6),
                        SteppyColors.Cream,
                        Color(0xFFF3ECDD)
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        AmbientMagicParticles(
            accentColor = SteppyColors.Gold,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .widthIn(max = 560.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with circular bordered back button & animated capsule progress track
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val showBack = state.onboardingStep != OnboardingStep.LANGUAGE &&
                    state.onboardingStep != OnboardingStep.IMPORT_REVEAL
                if (showBack) {
                    Surface(
                        shape = CircleShape,
                        color = SteppyColors.CardWhite,
                        border = BorderStroke(1.dp, SteppyColors.CreamDeep),
                        shadowElevation = 1.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (state.showQuizRerun && state.onboardingStep == OnboardingStep.QUIZ_1_GOAL) {
                                    onCancelRerun()
                                } else {
                                    onBack()
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("onboarding_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = s.backBtn,
                                tint = SteppyColors.Ink,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.size(48.dp))
                }

                if (isQuizStep) {
                    val activeIndex = when (state.onboardingStep) {
                        OnboardingStep.QUIZ_1_GOAL -> 0
                        OnboardingStep.QUIZ_2_WALK_TIME -> 1
                        OnboardingStep.QUIZ_3_TONE -> 2
                        OnboardingStep.QUIZ_4_MOTIVE -> 3
                        else -> 4
                    }
                    QuizProgressBar(
                        stepNumber = activeIndex + 1,
                        totalSteps = 5,
                        lang = lang,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    )
                } else {
                    Text(
                        text = s.brand,
                        style = MaterialTheme.typography.labelMedium,
                        color = SteppyColors.Gold,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.size(48.dp))
                }
            }

            AnimatedContent(
                targetState = state.onboardingStep,
                transitionSpec = {
                    val goingForward = targetState.ordinal >= initialState.ordinal
                    val enterSign = (if (goingForward) 1 else -1) * rtlSign
                    val exitSign = (if (goingForward) -1 else 1) * rtlSign
                    (slideInHorizontally(animationSpec = tween(280)) { (it * 0.22f * enterSign).toInt() } +
                        fadeIn(animationSpec = tween(240))) togetherWith
                        (slideOutHorizontally(animationSpec = tween(220)) { (it * 0.16f * exitSign).toInt() } +
                            fadeOut(animationSpec = tween(180)))
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "onboarding_step"
            ) { step ->
                val isStepQuiz = step in listOf(
                    OnboardingStep.QUIZ_1_GOAL,
                    OnboardingStep.QUIZ_2_WALK_TIME,
                    OnboardingStep.QUIZ_3_TONE,
                    OnboardingStep.QUIZ_4_MOTIVE,
                    OnboardingStep.QUIZ_5_PERSONALITY
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = if (isStepQuiz) Arrangement.Top else Arrangement.Center
                ) {
                    if (isStepQuiz) {
                        Spacer(Modifier.height(10.dp))
                    }
                    when (step) {
                        OnboardingStep.LANGUAGE -> {
                            CapybaraCompanion(
                                pose = CapyPose.SHY,
                                contentDescription = s.brand,
                                size = 200.dp
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = s.langTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = SteppyColors.Ink,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = s.langSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SteppyColors.Muted,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(24.dp))
                            ChoiceCard(
                                label = "English",
                                selected = lang == AppLanguage.EN,
                                onClick = { onSelectLanguage(AppLanguage.EN) },
                                testTag = "lang_en_card"
                            )
                            Spacer(Modifier.height(12.dp))
                            ChoiceCard(
                                label = "العربية",
                                selected = lang == AppLanguage.AR,
                                onClick = { onSelectLanguage(AppLanguage.AR) },
                                testTag = "lang_ar_card"
                            )
                            Spacer(Modifier.height(28.dp))
                            PillButton(
                                text = s.continueBtn,
                                onClick = onNext,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "onboarding_continue_button"
                            )
                        }

                        OnboardingStep.MEET -> {
                            CapybaraCompanion(
                                pose = CapyPose.IDLE_BIG,
                                contentDescription = s.meetTitle,
                                size = 260.dp
                            )
                            Spacer(Modifier.height(20.dp))
                            Text(
                                text = s.meetTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = SteppyColors.Ink,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = s.meetSubtitle,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SteppyColors.Muted,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = s.tagline,
                                style = MaterialTheme.typography.labelLarge,
                                color = SteppyColors.Gold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(32.dp))
                            PillButton(
                                text = s.continueBtn,
                                onClick = onNext,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "meet_continue_button"
                            )
                        }

                        OnboardingStep.QUIZ_1_GOAL -> {
                            QuizGoalPage(
                                selectedGoal = state.draftProfile.goal,
                                lang = lang,
                                onSelectGoal = onSetGoal
                            )
                            Spacer(Modifier.height(20.dp))
                        }

                        OnboardingStep.QUIZ_2_WALK_TIME -> {
                            QuizWalkTimePage(
                                selectedWalkTime = state.draftProfile.walkTime,
                                lang = lang,
                                onSelectWalkTime = onSetWalkTime
                            )
                            Spacer(Modifier.height(20.dp))
                        }

                        OnboardingStep.QUIZ_3_TONE -> {
                            QuizTonePage(
                                selectedTone = state.draftProfile.tone,
                                lang = lang,
                                onSelectTone = onSetTone
                            )
                            Spacer(Modifier.height(20.dp))
                        }

                        OnboardingStep.QUIZ_4_MOTIVE -> {
                            QuizMotivePage(
                                selectedMotive = state.draftProfile.motive,
                                lang = lang,
                                onSelectMotive = onSetMotive
                            )
                            Spacer(Modifier.height(20.dp))
                        }

                        OnboardingStep.QUIZ_5_PERSONALITY -> {
                            QuizPersonalityPage(
                                selectedPersonality = state.draftProfile.personality,
                                lang = lang,
                                onSelectPersonality = onSetPersonality
                            )
                            Spacer(Modifier.height(20.dp))
                        }

                        OnboardingStep.NAME -> {
                            val validation = NameValidator.validate(state.nameInput)
                            val previewName = when (validation) {
                                is NameValidator.ValidationResult.Valid -> validation.cleaned
                                else -> NameValidator.defaultName(lang)
                            }
                            val suggestions = NameValidator.suggestions(
                                language = lang,
                                personality = state.draftProfile.personality,
                                pageIndex = state.nameSuggestionPage
                            )

                            SpeechBubble(
                                text = CopyDeck.format(
                                    s.namePreviewGreeting,
                                    mapOf("name" to previewName)
                                ),
                                pointUp = false
                            )
                            Spacer(Modifier.height(6.dp))
                            CapybaraCompanion(
                                pose = CapyPose.SHY,
                                contentDescription = previewName,
                                size = 165.dp
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = s.nameTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = SteppyColors.Ink,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(14.dp))
                            val focusManager = LocalFocusManager.current
                            OutlinedTextField(
                                value = state.nameInput,
                                onValueChange = onNameChange,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        if (validation is NameValidator.ValidationResult.Valid) {
                                            onConfirmName()
                                        }
                                    }
                                ),
                                placeholder = { Text(s.namePlaceholder) },
                                isError = validation !is NameValidator.ValidationResult.Valid,
                                supportingText = {
                                    val err = when (validation) {
                                        NameValidator.ValidationResult.Empty -> s.nameErrEmpty
                                        NameValidator.ValidationResult.TooLong -> s.nameErrTooLong
                                        NameValidator.ValidationResult.InvalidCharacters -> s.nameErrChars
                                        is NameValidator.ValidationResult.Valid -> null
                                    }
                                    if (err != null) Text(err)
                                },
                                shape = RoundedCornerShape(18.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SteppyColors.CardWhite,
                                    unfocusedContainerColor = SteppyColors.CardWhite,
                                    focusedBorderColor = SteppyColors.Pill,
                                    unfocusedBorderColor = SteppyColors.CreamDeep
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pet_name_input")
                            )
                            Spacer(Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                suggestions.forEach { suggestion ->
                                    FilterChip(
                                        selected = NameValidator.normalize(state.nameInput) == suggestion,
                                        onClick = { onNameChange(suggestion) },
                                        label = { Text(suggestion) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = SteppyColors.CardWhite,
                                            selectedContainerColor = SteppyColors.Pill,
                                            selectedLabelColor = SteppyColors.PillContent
                                        )
                                    )
                                }
                            }
                            TextButton(
                                onClick = onShuffleNames,
                                modifier = Modifier.testTag("more_names_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = s.moreNamesBtn,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.size(6.dp))
                                Text(s.moreNamesBtn, color = SteppyColors.Ink)
                            }
                            Spacer(Modifier.height(12.dp))
                            PillButton(
                                text = s.continueBtn,
                                onClick = onConfirmName,
                                enabled = validation is NameValidator.ValidationResult.Valid,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "name_continue_button"
                            )
                        }

                        OnboardingStep.PERMISSION -> {
                            CapybaraCompanion(
                                pose = CapyPose.ORANGE,
                                contentDescription = s.permTitle,
                                size = 190.dp
                            )
                            Spacer(Modifier.height(16.dp))
                            Icon(
                                imageVector = Icons.Outlined.VerifiedUser,
                                contentDescription = null,
                                tint = SteppyColors.Green,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = s.permTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = SteppyColors.Ink,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = s.permBody,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SteppyColors.Muted,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = s.permNote,
                                style = MaterialTheme.typography.labelMedium,
                                color = SteppyColors.Green,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(28.dp))
                            when (state.sdkStatus) {
                                HealthSdkStatus.AVAILABLE -> {
                                    PillButton(
                                        text = s.allowAccessBtn,
                                        onClick = {
                                            runCatching { permissionLauncher.launch(requiredPermissions) }
                                                .onFailure { onStartImport() }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "allow_health_connect_button"
                                    )
                                }
                                HealthSdkStatus.UPDATE_REQUIRED -> {
                                    PillButton(
                                        text = s.installHealthConnectBtn,
                                        onClick = {
                                            HealthConnectStepsProvider.openPlayStoreForHealthConnect(context)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "install_hc_button"
                                    )
                                }
                                HealthSdkStatus.UNAVAILABLE -> {
                                    Text(
                                        text = s.hcUnavailableNote,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SteppyColors.Muted,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    PillButton(
                                        text = s.continueBtn,
                                        onClick = onStartImport,
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "continue_no_hc_button"
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            SecondaryPillButton(
                                text = s.skipBtn,
                                onClick = onStartImport,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "skip_permission_button"
                            )
                        }

                        OnboardingStep.IMPORT_REVEAL -> {
                            CapybaraCompanion(
                                pose = if (state.isImporting30Days) CapyPose.WALK else CapyPose.FLEX,
                                contentDescription = s.importTitle,
                                size = 220.dp,
                                isWalkingOrRunning = state.isImporting30Days
                            )
                            Spacer(Modifier.height(20.dp))
                            if (state.isImporting30Days) {
                                CircularProgressIndicator(
                                    color = SteppyColors.Green,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    text = s.importTitle,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = SteppyColors.Ink,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                Text(
                                    text = StepEngine.formatNumber(state.imported30DayTotal),
                                    style = MaterialTheme.typography.displayLarge,
                                    color = SteppyColors.Ink,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = CopyDeck.format(
                                        s.importSubtitle,
                                        mapOf("count" to StepEngine.formatNumber(state.imported30DayTotal))
                                    ),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = SteppyColors.Muted,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(28.dp))
                                PillButton(
                                    text = s.importBtn,
                                    onClick = onFinish,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "finish_onboarding_button"
                                )
                            }
                        }
                    }
                }
            }

            if (isQuizStep) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HorizontalDivider(
                        color = SteppyColors.CreamDeep.copy(alpha = 0.75f),
                        thickness = 1.dp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    PillButton(
                        text = s.continueBtn,
                        onClick = {
                            SteppyFeedback.playSoftPop(context)
                            onNext()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "quiz_next_button",
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = s.quizFooterHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = SteppyColors.Muted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun FullScreenWelcomeHero(
    lang: AppLanguage,
    onContinue: () -> Unit
) {
    val s = CopyDeck.strings(lang)
    var hasTapped by remember { mutableStateOf(false) }
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(120)
        showContent = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed joyful 9:16 capybara artwork & dynamic visual effects behind everything
        FullScreenCapyHero(
            contentDescription = s.welcomeHeadline,
            onTapAt = { hasTapped = true },
            modifier = Modifier.fillMaxSize()
        )

        // Overlay interactive UI safely inside system bars
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Brand pill header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SteppyColors.CardWhite.copy(alpha = 0.80f),
                    border = BorderStroke(1.dp, SteppyColors.CreamDeep.copy(alpha = 0.9f)),
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = s.brand,
                        style = MaterialTheme.typography.labelLarge,
                        color = SteppyColors.Gold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            // Bottom welcoming message + subtle tap hint + CTA over soft cream-gold vignette
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(
                    visible = showContent && !hasTapped,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = SteppyColors.CardWhite.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, SteppyColors.CreamDeep.copy(alpha = 0.9f)),
                        modifier = Modifier.padding(bottom = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.TouchApp,
                                contentDescription = null,
                                tint = SteppyColors.Gold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = s.tapToPetHint,
                                style = MaterialTheme.typography.labelMedium,
                                color = SteppyColors.Ink
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = showContent,
                    enter = fadeIn() + slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        initialOffsetY = { it / 2 }
                    )
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SteppyColors.GoldLight.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, SteppyColors.Gold.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = SteppyColors.Gold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = s.welcomeGreetingBadge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SteppyColors.Ink,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = s.welcomeHeadline,
                            style = MaterialTheme.typography.headlineLarge,
                            color = SteppyColors.Ink,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("welcome_headline")
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = s.welcomeSubtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = SteppyColors.Muted,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(22.dp))

                        PillButton(
                            text = s.welcomeCta,
                            onClick = onContinue,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "onboarding_continue_button",
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChoiceCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) SteppyColors.Pill else SteppyColors.CardWhite,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) SteppyColors.Pill else SteppyColors.CreamDeep
        )
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) SteppyColors.PillContent else SteppyColors.Ink,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    }
}
