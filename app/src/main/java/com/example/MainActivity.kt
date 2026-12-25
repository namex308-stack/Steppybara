package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.content.CopyDeck
import com.example.data.SteppyDatabase
import com.example.data.SteppyRepository
import com.example.health.HealthConnectStepsProvider
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.EvolutionScreen
import com.example.ui.screens.JourneyScreen
import com.example.ui.screens.NotificationPromptDialog
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShareCardModal
import com.example.ui.screens.SimpleInfoDialog
import com.example.ui.screens.StageUnlockOverlay
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.SteppyColors
import com.example.ui.theme.SteppybaraTheme
import com.example.viewmodel.MainTab
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = SteppyDatabase.getInstance(applicationContext)
        val repository = SteppyRepository(db.steppyDao())
        val stepsProvider = HealthConnectStepsProvider(applicationContext)

        setContent {
            val viewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(
                    appContext = applicationContext,
                    repository = repository,
                    stepsProvider = stepsProvider
                )
            )
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            // Refresh Health Connect steps and foreground motion tracking cleanly across lifecycle transitions
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> {
                            viewModel.refreshHealthStatusAndSteps(importHistory = false)
                            viewModel.startMotionTracking()
                        }
                        Lifecycle.Event.ON_PAUSE -> viewModel.stopMotionTracking()
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    viewModel.stopMotionTracking()
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            val activeLang = if (!state.profile.onboardingDone || state.showQuizRerun) {
                state.draftProfile.language
            } else {
                state.profile.language
            }

            SteppybaraTheme(language = activeLang) {
                if (!state.isReady) {
                    SplashView()
                } else if (!state.profile.onboardingDone || state.showQuizRerun) {
                    OnboardingScreen(
                        state = state,
                        requiredPermissions = viewModel.requiredHealthPermissions(),
                        onSelectLanguage = viewModel::setOnboardingLanguage,
                        onNext = viewModel::nextOnboardingStep,
                        onBack = viewModel::previousOnboardingStep,
                        onSetGoal = viewModel::setDraftGoal,
                        onSetWalkTime = viewModel::setDraftWalkTime,
                        onSetTone = viewModel::setDraftTone,
                        onSetMotive = viewModel::setDraftMotive,
                        onSetPersonality = viewModel::setDraftPersonality,
                        onNameChange = viewModel::updateNameInput,
                        onShuffleNames = viewModel::shuffleNameSuggestions,
                        onConfirmName = viewModel::confirmDraftNameAndProceed,
                        onStartImport = viewModel::runOnboarding30DayImport,
                        onFinish = viewModel::completeOnboarding,
                        onCancelRerun = viewModel::cancelQuizRerun
                    )
                } else if (state.showSettings) {
                    SettingsScreen(
                        state = state,
                        onBack = viewModel::closeSettings,
                        onChangeLanguage = viewModel::changeLanguage,
                        onChangeGoal = viewModel::changeGoal,
                        onChangePetName = viewModel::changePetName,
                        onChangeTone = viewModel::changeTone,
                        onChangeNotifPrefs = viewModel::changeNotificationPrefs,
                        onChangeSoundEnabled = viewModel::setSoundEnabled,
                        onChangeHapticsEnabled = viewModel::setHapticsEnabled,
                        onTogglePreviewMode = viewModel::togglePreviewMode,
                        onSetPreviewPreset = viewModel::setPreviewActivityPreset,
                        onSetPreviewStage = viewModel::setPreviewStage,
                        onRerunQuiz = viewModel::rerunOnboardingQuiz,
                        onOpenPrivacy = viewModel::openPrivacyModal,
                        onOpenAbout = viewModel::openAboutModal
                    )
                } else {
                    MainTabShell(
                        state = state,
                        requiredPermissions = viewModel.requiredHealthPermissions(),
                        onSelectTab = viewModel::selectTab,
                        onRefresh = { viewModel.refreshHealthStatusAndSteps(importHistory = false) },
                        onTapCompanion = viewModel::cycleSpeechLine,
                        onOpenSettings = viewModel::openSettings,
                        onOpenShare = viewModel::openShareCard,
                        onSelectAccessory = viewModel::selectAccessory,
                        onExitPreview = { viewModel.togglePreviewMode(false) },
                        onDismissMilestone = viewModel::dismissMilestoneEvent
                    )
                }

                // Modals & Overlays
                val s = CopyDeck.strings(activeLang)
                state.stageUnlockModal?.let { stage ->
                    StageUnlockOverlay(
                        state = state,
                        stage = stage,
                        onContinue = { viewModel.dismissStageUnlock(openShare = false) },
                        onShare = { viewModel.dismissStageUnlock(openShare = true) }
                    )
                }

                state.shareModal?.let { payload ->
                    ShareCardModal(
                        state = state,
                        payload = payload,
                        onDismiss = viewModel::closeShareCard
                    )
                }

                if (state.showPrivacyModal) {
                    SimpleInfoDialog(
                        title = s.privacyRationaleTitle,
                        body = s.privacyRationaleBody,
                        dismissLabel = s.closeBtn,
                        onDismiss = viewModel::closePrivacyModal
                    )
                }

                if (state.showAboutModal) {
                    SimpleInfoDialog(
                        title = s.disclaimerTitle,
                        body = s.disclaimerBody,
                        dismissLabel = s.closeBtn,
                        onDismiss = viewModel::closeAboutModal
                    )
                }

                if (state.showNotifPrompt) {
                    NotificationPromptDialog(
                        state = state,
                        onResult = viewModel::dismissNotifPrompt
                    )
                }
            }
        }
    }
}

@Composable
private fun SplashView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SteppyColors.Cream)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = SteppyColors.GoldLight,
            modifier = Modifier.size(84.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "STEPPYBARA",
                    tint = SteppyColors.Gold,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "STEPPYBARA",
            style = MaterialTheme.typography.headlineSmall,
            color = SteppyColors.Gold,
            fontWeight = FontWeight.Bold
        )
    }
}

private data class TabItem(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
private fun MainTabShell(
    state: com.example.viewmodel.MainUiState,
    requiredPermissions: Set<String>,
    onSelectTab: (MainTab) -> Unit,
    onRefresh: () -> Unit,
    onTapCompanion: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenShare: (com.example.viewmodel.SharePayload) -> Unit,
    onSelectAccessory: (String) -> Unit,
    onExitPreview: () -> Unit,
    onDismissMilestone: () -> Unit
) {
    val s = CopyDeck.strings(state.profile.language)
    val tabs = listOf(
        TabItem(MainTab.TODAY, s.navToday, Icons.AutoMirrored.Filled.DirectionsWalk, Icons.AutoMirrored.Outlined.DirectionsWalk, "tab_today"),
        TabItem(MainTab.EVOLUTION, s.navEvolution, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "tab_evolution"),
        TabItem(MainTab.JOURNEY, s.navJourney, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "tab_journey"),
        TabItem(MainTab.ACHIEVEMENTS, s.navAchievements, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "tab_achievements")
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SteppyColors.Cream)
                    .safeDrawingPadding()
            ) {
                NavigationRail(
                    containerColor = SteppyColors.CardWhite,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(Modifier.height(16.dp))
                    tabs.forEach { item ->
                        val selected = state.activeTab == item.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { onSelectTab(item.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = SteppyColors.Pill,
                                selectedTextColor = SteppyColors.Pill,
                                indicatorColor = SteppyColors.GreenLight,
                                unselectedIconColor = SteppyColors.Muted,
                                unselectedTextColor = SteppyColors.Muted
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    TabContent(
                        state,
                        requiredPermissions,
                        onRefresh,
                        onTapCompanion,
                        onOpenSettings,
                        onSelectTab,
                        onOpenShare,
                        onSelectAccessory,
                        onExitPreview,
                        onDismissMilestone
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = SteppyColors.Cream,
                bottomBar = {
                    NavigationBar(
                        containerColor = SteppyColors.CardWhite,
                        tonalElevation = 0.dp
                    ) {
                        tabs.forEach { item ->
                            val selected = state.activeTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSelectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SteppyColors.Pill,
                                    selectedTextColor = SteppyColors.Pill,
                                    indicatorColor = SteppyColors.GreenLight,
                                    unselectedIconColor = SteppyColors.Muted,
                                    unselectedTextColor = SteppyColors.Muted
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    TabContent(
                        state,
                        requiredPermissions,
                        onRefresh,
                        onTapCompanion,
                        onOpenSettings,
                        onSelectTab,
                        onOpenShare,
                        onSelectAccessory,
                        onExitPreview,
                        onDismissMilestone
                    )
                }
            }
        }
    }
}

@Composable
private fun TabContent(
    state: com.example.viewmodel.MainUiState,
    requiredPermissions: Set<String>,
    onRefresh: () -> Unit,
    onTapCompanion: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectTab: (MainTab) -> Unit,
    onOpenShare: (com.example.viewmodel.SharePayload) -> Unit,
    onSelectAccessory: (String) -> Unit,
    onExitPreview: () -> Unit,
    onDismissMilestone: () -> Unit
) {
    AnimatedContent(
        targetState = state.activeTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "tab_switch"
    ) { tab ->
        when (tab) {
            MainTab.TODAY -> TodayScreen(
                state = state,
                requiredPermissions = requiredPermissions,
                onRefresh = onRefresh,
                onTapCompanion = onTapCompanion,
                onOpenSettings = onOpenSettings,
                onOpenEvolution = { onSelectTab(MainTab.EVOLUTION) },
                onOpenShare = onOpenShare,
                onExitPreview = onExitPreview,
                onDismissMilestone = onDismissMilestone
            )
            MainTab.EVOLUTION -> EvolutionScreen(
                state = state,
                onTapCompanion = onTapCompanion,
                onSelectAccessory = onSelectAccessory,
                onExitPreview = onExitPreview
            )
            MainTab.JOURNEY -> JourneyScreen(
                state = state,
                onOpenShare = onOpenShare,
                onExitPreview = onExitPreview
            )
            MainTab.ACHIEVEMENTS -> AchievementsScreen(
                state = state,
                onShareAchievement = onOpenShare
            )
        }
    }
}
