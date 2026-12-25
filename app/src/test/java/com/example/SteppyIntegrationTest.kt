package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.content.CopyDeck
import com.example.core.Accessories
import com.example.core.AppLanguage
import com.example.core.CapyPose
import com.example.core.CheerTone
import com.example.core.DailyStepsEntry
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import com.example.core.MoodState
import com.example.core.MotionActivityState
import com.example.core.Personality
import com.example.core.ProfileData
import com.example.core.Stages
import com.example.core.StepEngine
import com.example.data.SteppyDatabase
import com.example.data.SteppyRepository
import com.example.health.HealthSdkStatus
import com.example.share.ShareCardRenderer
import com.example.ui.components.CapyDrawableMapper
import com.example.ui.components.StepStreakChartCard
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.EvolutionScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StageUnlockOverlay
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.SteppybaraTheme
import androidx.work.Configuration as WorkConfiguration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.health.StepsProvider
import com.example.notifications.ReminderScheduler
import com.example.viewmodel.MainUiState
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.MilestoneEventType
import com.example.viewmodel.MilestoneFeedbackEvent
import com.example.viewmodel.OnboardingStep
import java.time.LocalDate
import java.util.Locale
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import android.os.Looper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SteppyIntegrationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var db: SteppyDatabase? = null

    @After
    fun tearDown() {
        db?.close()
    }

    @Test
    fun appNameAndAllDrawablesAreValid() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("STEPPYBARA", context.getString(R.string.app_name))
        CapyPose.entries.forEach { pose ->
            val resId = CapyDrawableMapper.drawableFor(pose)
            val drawable = context.getDrawable(resId)
            assertNotNull("Missing drawable for $pose", drawable)
        }
        assertNotNull(context.getDrawable(R.drawable.ic_notification_paw))
        assertNotNull(context.getDrawable(R.drawable.img_welcome_hero_1797952352947))
    }

    @Test
    fun copyDeckContainsNoHardcodedMochiInTemplates() {
        for (lang in AppLanguage.entries) {
            for (mood in MoodState.entries) {
                for (tone in CheerTone.entries) {
                    for (variant in 0..4) {
                        val line = CopyDeck.speechLine(lang, mood, tone, "Biscuit", variant)
                        assertTrue("Expected non-blank line for $lang/$mood/$tone", line.isNotBlank())
                        assertTrue(
                            "Found leaked hardcoded pet name in: $line",
                            !line.contains("Mochi", ignoreCase = true) && !line.contains("موتشي")
                        )
                    }
                }
            }
        }
    }

    @Test
    fun roomRepositoryEnforcesMonotonicMergeAndIsProStub() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, SteppyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        db = database
        val repo = SteppyRepository(database.steppyDao())

        repo.ensureDefaults(AppLanguage.EN)
        assertEquals("false", database.steppyDao().getSetting(SteppyRepository.KEY_IS_PRO))

        val today = StepEngine.todayKey()
        val first = repo.mergeDailyStepMap(mapOf(today to 4500), currentGoal = 6000)
        assertEquals(4500, first)

        // Incoming lower count MUST NOT decrease persisted steps
        val afterLower = repo.mergeDailyStepMap(mapOf(today to 2100), currentGoal = 6000)
        assertEquals(4500, afterLower)

        // Higher incoming count updates cleanly
        val afterHigher = repo.mergeDailyStepMap(mapOf(today to 6200), currentGoal = 6000)
        assertEquals(6200, afterHigher)

        val unlocked = repo.syncAchievements(onboardingDone = true)
        assertTrue("named_pet" in unlocked)
        assertTrue("first_1k" in unlocked)
        assertTrue("first_goal" in unlocked)
    }

    @Test
    fun shareCardRendersEnglishAndArabicBitmaps() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val enBitmap = ShareCardRenderer.renderBitmap(
            context = context,
            language = AppLanguage.EN,
            petName = "Biscuit",
            steps = 8420,
            stageTitle = "Little Pebble",
            headline = "Biscuit and I did 8,420 steps today.",
            tagline = "Walk together. Grow together.",
            pose = CapyPose.FLEX
        )
        assertEquals(ShareCardRenderer.CARD_WIDTH, enBitmap.width)
        assertEquals(ShareCardRenderer.CARD_HEIGHT, enBitmap.height)
        enBitmap.recycle()

        val arBitmap = ShareCardRenderer.renderBitmap(
            context = context,
            language = AppLanguage.AR,
            petName = "بسكوت",
            steps = 10000,
            stageTitle = "حصاة صغيرة",
            headline = "أنا وبسكوت مشينا 10,000 خطوة اليوم.",
            tagline = "امشِ معاً. وانموا معاً.",
            pose = CapyPose.PORTRAIT
        )
        assertEquals(ShareCardRenderer.CARD_WIDTH, arBitmap.width)
        assertEquals(ShareCardRenderer.CARD_HEIGHT, arBitmap.height)
        arBitmap.recycle()
    }

    @Test
    fun todayScreenRendersGoalStateAndNavigatesToEvolution() {
        var openedEvolution = false
        var openedSettings = false
        val state = MainUiState(
            isReady = true,
            profile = ProfileData(petName = "Biscuit", goal = 6000, language = AppLanguage.EN, onboardingDone = true),
            todaySteps = 6500,
            lifetimeSteps = 26_000L,
            sdkStatus = HealthSdkStatus.UNAVAILABLE
        )

        composeRule.setContent {
            SteppybaraTheme(language = AppLanguage.EN) {
                TodayScreen(
                    state = state,
                    requiredPermissions = emptySet(),
                    onRefresh = {},
                    onTapCompanion = {},
                    onOpenSettings = { openedSettings = true },
                    onOpenEvolution = { openedEvolution = true },
                    onOpenShare = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_steps_number").assertIsDisplayed()
        composeRule.onNodeWithTag("today_language_toggle").assertDoesNotExist()
        composeRule.onNodeWithText("6,500").assertIsDisplayed()
        composeRule.onNodeWithText("100%").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.onNodeWithTag("today_evolution_card").performScrollTo().performClick()
        assertTrue("Expected settings callback", openedSettings)
        assertTrue("Expected evolution callback", openedEvolution)
    }

    @Test
    fun equippedAccessoryPersistsInRoomSettings() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, SteppyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        db = database
        val repo = SteppyRepository(database.steppyDao())

        repo.ensureDefaults(AppLanguage.EN)
        assertEquals(Accessories.KEY_NONE, repo.equippedAccessoryFlow.first())

        repo.setEquippedAccessory(Accessories.KEY_CROWN)
        assertEquals(Accessories.KEY_CROWN, repo.equippedAccessoryFlow.first())

        repo.setEquippedAccessory(Accessories.KEY_YUZU)
        assertEquals(Accessories.KEY_YUZU, repo.equippedAccessoryFlow.first())
    }

    @Test
    fun welcomeHeroHidesLanguageToggleAndShowsWelcomeMessage() {
        var continued = false
        val state = MainUiState(
            isReady = true,
            onboardingStep = OnboardingStep.LANGUAGE,
            draftProfile = ProfileData(language = AppLanguage.EN)
        )

        composeRule.setContent {
            SteppybaraTheme(language = AppLanguage.EN) {
                OnboardingScreen(
                    state = state,
                    requiredPermissions = emptySet(),
                    onSelectLanguage = {},
                    onNext = { continued = true },
                    onBack = {},
                    onSetGoal = {},
                    onSetWalkTime = {},
                    onSetTone = {},
                    onSetMotive = {},
                    onSetPersonality = {},
                    onNameChange = {},
                    onShuffleNames = {},
                    onConfirmName = {},
                    onStartImport = {},
                    onFinish = {},
                    onCancelRerun = {}
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(400)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("welcome_hero_surface").assertIsDisplayed()
        composeRule.onNodeWithTag("language_toggle_button").assertDoesNotExist()
        composeRule.onNodeWithTag("welcome_headline").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_continue_button").assertIsDisplayed().performClick()
        assertTrue("Expected welcome continue callback", continued)
    }

    @Test
    fun feedbackPrefsPersistAndDefaultToEnabled() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, SteppyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        db = database
        val repo = SteppyRepository(database.steppyDao())

        repo.ensureDefaults(AppLanguage.EN)
        assertEquals(true to true, repo.feedbackPrefsFlow.first())

        repo.setSoundEnabled(false)
        assertEquals(false to true, repo.feedbackPrefsFlow.first())

        repo.setHapticsEnabled(false)
        assertEquals(false to false, repo.feedbackPrefsFlow.first())
    }

    @Test
    fun quizGoalPageDisplaysProgressRecommendedAndStickyContinue() {
        var selectedGoal = 6000
        var advanced = false
        val state = MainUiState(
            isReady = true,
            onboardingStep = OnboardingStep.QUIZ_1_GOAL,
            draftProfile = ProfileData(language = AppLanguage.EN, goal = 6000)
        )

        composeRule.setContent {
            SteppybaraTheme(language = AppLanguage.EN) {
                OnboardingScreen(
                    state = state,
                    requiredPermissions = emptySet(),
                    onSelectLanguage = {},
                    onNext = { advanced = true },
                    onBack = {},
                    onSetGoal = { selectedGoal = it },
                    onSetWalkTime = {},
                    onSetTone = {},
                    onSetMotive = {},
                    onSetPersonality = {},
                    onNameChange = {},
                    onShuffleNames = {},
                    onConfirmName = {},
                    onStartImport = {},
                    onFinish = {},
                    onCancelRerun = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("1 of 5").assertIsDisplayed()
        composeRule.onNodeWithTag("quiz_goal_6000").performScrollTo()
        composeRule.onNodeWithText("Recommended", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("quiz_goal_8000").performScrollTo().performClick()
        assertEquals(8000, selectedGoal)
        composeRule.onNodeWithTag("quiz_next_button").assertIsDisplayed().performClick()
        assertTrue("Expected quiz next callback", advanced)
    }

    @Test
    fun quizPersonalityPageRendersGridAndSelectsCompanionVibe() {
        var selectedPersonality = Personality.CALM
        val state = MainUiState(
            isReady = true,
            onboardingStep = OnboardingStep.QUIZ_5_PERSONALITY,
            draftProfile = ProfileData(language = AppLanguage.EN, personality = Personality.CALM)
        )

        composeRule.setContent {
            SteppybaraTheme(language = AppLanguage.EN) {
                OnboardingScreen(
                    state = state,
                    requiredPermissions = emptySet(),
                    onSelectLanguage = {},
                    onNext = {},
                    onBack = {},
                    onSetGoal = {},
                    onSetWalkTime = {},
                    onSetTone = {},
                    onSetMotive = {},
                    onSetPersonality = { selectedPersonality = it },
                    onNameChange = {},
                    onShuffleNames = {},
                    onConfirmName = {},
                    onStartImport = {},
                    onFinish = {},
                    onCancelRerun = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("5 of 5").assertIsDisplayed()
        composeRule.onNodeWithTag("quiz_personality_brave").performScrollTo().performClick()
        assertEquals(Personality.BRAVE, selectedPersonality)
    }

    @Test
    fun stepEngineComputesLongestAndGentleCurrentGoalRuns() {
        val today = LocalDate.of(2026, 12, 22)
        val entries = listOf(
            DailyStepsEntry(StepEngine.toLocalDateKey(today.minusDays(8)), 7000, 6000),
            DailyStepsEntry(StepEngine.toLocalDateKey(today.minusDays(7)), 6500, 6000),
            DailyStepsEntry(StepEngine.toLocalDateKey(today.minusDays(6)), 8000, 6000),
            DailyStepsEntry(StepEngine.toLocalDateKey(today.minusDays(5)), 7200, 6000),
            DailyStepsEntry(StepEngine.toLocalDateKey(today.minusDays(4)), 2000, 6000),
            DailyStepsEntry(StepEngine.toLocalDateKey(today.minusDays(2)), 6200, 6000),
            DailyStepsEntry(StepEngine.toLocalDateKey(today.minusDays(1)), 6800, 6000),
            // Today still in progress (< goal) — gentle run preserves yesterday's active streak!
            DailyStepsEntry(StepEngine.toLocalDateKey(today), 1500, 6000)
        )
        assertEquals(4, StepEngine.longestGoalRun(entries))
        assertEquals(2, StepEngine.currentGoalRun(entries, today))
    }

    @Test
    fun stepStreakChartTogglesWeeklyAndMonthlyAndShowsCanvas() {
        val today = LocalDate.of(2026, 12, 22)
        val entries = (0..12).map { offset ->
            DailyStepsEntry(
                dateKey = StepEngine.toLocalDateKey(today.minusDays(offset.toLong())),
                steps = if (offset % 2 == 0) 7500 else 3200,
                goal = 6000
            )
        }

        composeRule.setContent {
            SteppybaraTheme(language = AppLanguage.EN) {
                StepStreakChartCard(
                    allEntries = entries,
                    defaultGoal = 6000,
                    today = today,
                    lang = AppLanguage.EN,
                    locale = Locale.US
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("step_streak_chart_card").assertIsDisplayed()
        composeRule.onNodeWithTag("step_streak_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("chart_selection_tooltip").assertIsDisplayed()
        composeRule.onNodeWithTag("chart_toggle_monthly").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("step_streak_canvas").assertIsDisplayed()
    }

    @Test
    fun shareCardRendersWithAllEquippedAccessories() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        Accessories.ALL.forEach { acc ->
            val bitmap = ShareCardRenderer.renderBitmap(
                context = context,
                language = AppLanguage.EN,
                petName = "Biscuit",
                steps = 9100,
                stageTitle = "River Walker",
                headline = "Biscuit and I did 9,100 steps today.",
                tagline = "Walk together. Grow together.",
                pose = CapyPose.FLEX,
                accessoryKey = acc.key
            )
            assertEquals(ShareCardRenderer.CARD_WIDTH, bitmap.width)
            assertEquals(ShareCardRenderer.CARD_HEIGHT, bitmap.height)
            bitmap.recycle()
        }
    }

    @Test
    fun evolutionScreenAllowsInspectingAnyStageSpotlight() {
        val state = MainUiState(
            isReady = true,
            profile = ProfileData(petName = "Biscuit", goal = 6000, language = AppLanguage.EN, onboardingDone = true),
            lifetimeSteps = 12_000L
        )

        composeRule.setContent {
            SteppybaraTheme(language = AppLanguage.EN) {
                EvolutionScreen(
                    state = state,
                    onTapCompanion = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("evolution_stages_row").performScrollTo()
        composeRule.onNodeWithTag("evolution_stages_row").performScrollToNode(hasTestTag("stage_card_8"))
        composeRule.onNodeWithTag("stage_card_8").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("evolution_stage_spotlight").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Keepsake: Crown", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun achievementsScreenShowsProgressAndLockedBadgeHint() {
        val state = MainUiState(
            isReady = true,
            profile = ProfileData(petName = "Biscuit", goal = 6000, language = AppLanguage.EN, onboardingDone = true),
            unlockedAchievements = mapOf("named_pet" to "2026-12-22")
        )

        composeRule.setContent {
            SteppybaraTheme(language = AppLanguage.EN) {
                AchievementsScreen(
                    state = state,
                    onShareAchievement = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("achievements_progress_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("achievements_grid").performScrollToNode(hasTestTag("achievement_card_seven_goal_days"))
        composeRule.onNodeWithTag("achievement_card_seven_goal_days").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("7 Happy Days — Reach your goal on 7 days total").assertIsDisplayed()
    }

    @Test
    fun stepStreakChartArabicUsesLocalizedDayUnits() {
        val today = LocalDate.of(2026, 12, 22)
        val entries = listOf(
            DailyStepsEntry(StepEngine.toLocalDateKey(today.minusDays(1)), 7000, 6000),
            DailyStepsEntry(StepEngine.toLocalDateKey(today), 6500, 6000)
        )

        composeRule.setContent {
            SteppybaraTheme(language = AppLanguage.AR) {
                StepStreakChartCard(
                    allEntries = entries,
                    defaultGoal = 6000,
                    today = today,
                    lang = AppLanguage.AR,
                    locale = Locale.forLanguageTag("ar-EG-u-nu-latn")
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("2 أيام").assertIsDisplayed()
        composeRule.onNodeWithText("2d").assertDoesNotExist()
    }

    @Test
    fun todayScreenRefreshButtonTriggersSyncCallback() {
        var refreshed = false
        val state = MainUiState(
            isReady = true,
            profile = ProfileData(petName = "Biscuit", goal = 6000, language = AppLanguage.EN, onboardingDone = true),
            todaySteps = 3200,
            lifetimeSteps = 12_000L,
            sdkStatus = HealthSdkStatus.UNAVAILABLE
        )

        composeRule.setContent {
            SteppybaraTheme(language = AppLanguage.EN) {
                TodayScreen(
                    state = state,
                    requiredPermissions = emptySet(),
                    onRefresh = { refreshed = true },
                    onTapCompanion = {},
                    onOpenSettings = {},
                    onOpenEvolution = {},
                    onOpenShare = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_refresh_button").assertIsDisplayed().performClick()
        assertTrue("Expected Today refresh button to invoke onRefresh", refreshed)
    }

    @Test
    fun todayScreenDisplaysReactiveMilestoneBannerAndDismissesOnTap() {
        var dismissed = false
        var tappedCompanion = false
        val state = MainUiState(
            isReady = true,
            profile = ProfileData(
                petName = "Biscuit",
                goal = 6000,
                personality = Personality.PLAYFUL,
                language = AppLanguage.EN,
                onboardingDone = true
            ),
            todaySteps = 3200,
            lifetimeSteps = 15_000L,
            currentPose = CapyPose.WALK,
            currentMood = MoodState.HALF_GOAL,
            sdkStatus = HealthSdkStatus.UNAVAILABLE,
            milestoneEvent = MilestoneFeedbackEvent(id = 1L, type = MilestoneEventType.HALF_GOAL)
        )

        composeRule.setContent {
            SteppybaraTheme(language = AppLanguage.EN) {
                TodayScreen(
                    state = state,
                    requiredPermissions = emptySet(),
                    onRefresh = {},
                    onTapCompanion = { tappedCompanion = true },
                    onOpenSettings = {},
                    onOpenEvolution = {},
                    onOpenShare = {},
                    onDismissMilestone = { dismissed = true }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("milestone_reaction_banner").assertIsDisplayed()
        composeRule.onNodeWithText("50% · Halfway there!", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Biscuit is cheering with you", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("capybara_companion").performClick()
        assertTrue("Expected companion tap callback", tappedCompanion)
        composeRule.onNodeWithTag("milestone_reaction_banner").performClick()
        assertTrue("Expected milestone banner dismiss callback", dismissed)
    }

    @Test
    fun settingsScreenShowsLanguageSwitcherChips() {
        var selectedLang = AppLanguage.EN
        val state = MainUiState(
            isReady = true,
            profile = ProfileData(
                petName = "Biscuit",
                goal = 6000,
                language = AppLanguage.EN,
                onboardingDone = true
            ),
            sdkStatus = HealthSdkStatus.UNAVAILABLE
        )

        composeRule.setContent {
            SteppybaraTheme(language = AppLanguage.EN) {
                SettingsScreen(
                    state = state,
                    onBack = {},
                    onChangeLanguage = { selectedLang = it },
                    onChangeGoal = {},
                    onChangePetName = { com.example.core.NameValidator.validate(it) },
                    onChangeTone = {},
                    onChangeNotifPrefs = {},
                    onRerunQuiz = {},
                    onOpenPrivacy = {},
                    onOpenAbout = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_lang_en").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_lang_ar").assertIsDisplayed().performClick()
        assertEquals(AppLanguage.AR, selectedLang)
    }

    @Test
    fun todayScreenShowsFullScreenCompanionAboveStepCounterAndSyncsMotionStates() {
        var motion by mutableStateOf(MotionActivityState.STILL)
        val baseState = MainUiState(
            isReady = true,
            profile = ProfileData(petName = "Biscuit", goal = 6000, language = AppLanguage.EN, onboardingDone = true),
            todaySteps = 2400,
            lifetimeSteps = 12_000L,
            sdkStatus = HealthSdkStatus.UNAVAILABLE
        )

        composeRule.setContent {
            SteppybaraTheme(language = AppLanguage.EN) {
                TodayScreen(
                    state = baseState.copy(motionActivity = motion),
                    requiredPermissions = emptySet(),
                    onRefresh = {},
                    onTapCompanion = {},
                    onOpenSettings = {},
                    onOpenEvolution = {},
                    onOpenShare = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("capybara_companion").assertIsDisplayed()
        composeRule.onNodeWithTag("today_step_counter_deck").assertIsDisplayed()
        composeRule.onNodeWithTag("today_steps_number").assertIsDisplayed()
        composeRule.onNodeWithText("Standing still", useUnmergedTree = true).assertIsDisplayed()

        val companionBounds = composeRule.onNodeWithTag("capybara_companion").getUnclippedBoundsInRoot()
        val counterBounds = composeRule.onNodeWithTag("today_step_counter_deck").getUnclippedBoundsInRoot()
        assertTrue(
            "Expected companion (${companionBounds.bottom}) to appear above step counter (${counterBounds.top})",
            companionBounds.bottom <= counterBounds.top
        )

        motion = MotionActivityState.WALKING
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Walking", useUnmergedTree = true).assertIsDisplayed()

        motion = MotionActivityState.RUNNING
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Running", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun dismissNotifPromptFalseDisablesPrefsAndCancelsWorkManagerAndMotionNeverAddsSteps() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        if (!WorkManager.isInitialized()) {
            WorkManager.initialize(context, WorkConfiguration.Builder().build())
        }
        val database = Room.inMemoryDatabaseBuilder(context, SteppyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        db = database
        val repo = SteppyRepository(database.steppyDao())
        val fakeProvider = object : StepsProvider {
            override fun getSdkStatus() = HealthSdkStatus.AVAILABLE
            override fun requiredPermissions() = setOf("android.permission.health.READ_STEPS")
            override suspend fun hasReadPermission() = true
            override suspend fun readTodaySteps() = 1234
            override suspend fun readLast5MinutesSteps() = 0
            override suspend fun readLastDaysSteps(days: Int) = mapOf(StepEngine.todayKey() to 1234)
        }

        val store = ViewModelStore()
        try {
            val vm = ViewModelProvider(
                store,
                MainViewModel.Factory(context, repo, fakeProvider)
            )[MainViewModel::class.java]

            val mainLooper = shadowOf(Looper.getMainLooper())
            fun waitUntil(condition: suspend () -> Boolean) {
                var attempts = 0
                while (attempts < 100) {
                    mainLooper.idleFor(50, java.util.concurrent.TimeUnit.MILLISECONDS)
                    if (runBlocking { condition() }) return
                    Thread.sleep(10)
                    attempts++
                }
            }

            waitUntil { vm.uiState.value.isReady }
            assertTrue(vm.uiState.value.isReady)

            // Run onboarding import -> eagerly schedules WorkManager + enabled=true
            vm.runOnboarding30DayImport()
            waitUntil { !vm.uiState.value.isImporting30Days }
            assertTrue(!vm.uiState.value.isImporting30Days)
            assertTrue(repo.getNotificationPrefs().enabled)
            val scheduled = WorkManager.getInstance(context)
                .getWorkInfosForUniqueWork("steppybara_daily_reminder")
                .get()
            assertTrue(
                "Expected WorkManager daily reminder to be enqueued after onboarding import",
                scheduled.any { it.state == WorkInfo.State.ENQUEUED }
            )

            // Declining notification prompt must persist enabled=false and cancel WorkManager job
            vm.dismissNotifPrompt(accepted = false)
            waitUntil {
                !repo.getNotificationPrefs().enabled &&
                    repo.wasNotifPrompted() &&
                    WorkManager.getInstance(context)
                        .getWorkInfosForUniqueWork("steppybara_daily_reminder")
                        .get()
                        .none { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING }
            }
            assertEquals(false, repo.getNotificationPrefs().enabled)
            assertTrue(repo.wasNotifPrompted())
            val workInfos = WorkManager.getInstance(context)
                .getWorkInfosForUniqueWork("steppybara_daily_reminder")
                .get()
            assertTrue(
                "Expected WorkManager daily reminder to be cancelled or absent when declined",
                workInfos.none { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING }
            )

            // Accelerometer motion transitions must NEVER modify Health Connect step counts
            val stepsBefore = vm.uiState.value.todaySteps
            val lifetimeBefore = vm.uiState.value.lifetimeSteps
            vm.updateMotionActivity(MotionActivityState.WALKING)
            vm.updateMotionActivity(MotionActivityState.RUNNING)
            vm.updateMotionActivity(MotionActivityState.STILL)
            assertEquals(stepsBefore, vm.uiState.value.todaySteps)
            assertEquals(lifetimeBefore, vm.uiState.value.lifetimeSteps)

            // Preview goal and stage triggers increment celebratory sequences without mutating real data
            val goalSeqBefore = vm.uiState.value.goalCelebrationSeq
            val evoSeqBefore = vm.uiState.value.evolutionCelebrationSeq
            vm.setPreviewActivityPreset(steps = vm.uiState.value.profile.goal, delta5Min = 0)
            vm.setPreviewStage(stageNumber = 3)
            assertTrue(vm.uiState.value.goalCelebrationSeq > goalSeqBefore)
            assertTrue(vm.uiState.value.evolutionCelebrationSeq > evoSeqBefore)
        } finally {
            store.clear()
        }
    }

    @Test
    fun goalCompletionOnTodayScreenSpawnsCelebrationParticleBurst() {
        var todaySteps by mutableStateOf(2_000)
        val baseState = MainUiState(
            isReady = true,
            profile = ProfileData(petName = "Biscuit", goal = 6_000, language = AppLanguage.EN, onboardingDone = true),
            lifetimeSteps = 10_000L,
            sdkStatus = HealthSdkStatus.UNAVAILABLE
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SteppybaraTheme(language = AppLanguage.EN) {
                TodayScreen(
                    state = baseState.copy(todaySteps = todaySteps),
                    requiredPermissions = emptySet(),
                    onRefresh = {},
                    onTapCompanion = {},
                    onOpenSettings = {},
                    onOpenEvolution = {},
                    onOpenShare = {}
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithTag("celebration_particle_burst").assertDoesNotExist()

        // Crossing daily step goal spawns celebratory particles
        todaySteps = 6_200
        composeRule.mainClock.advanceTimeBy(120)
        composeRule.onNodeWithTag("celebration_particle_burst").assertExists()
    }

    @Test
    fun stageUnlockOverlaySpawnsCelebrationParticleBurst() {
        val baseState = MainUiState(
            isReady = true,
            profile = ProfileData(petName = "Biscuit", goal = 6_000, language = AppLanguage.EN, onboardingDone = true),
            lifetimeSteps = 26_000L,
            sdkStatus = HealthSdkStatus.UNAVAILABLE,
            evolutionCelebrationSeq = 1L
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SteppybaraTheme(language = AppLanguage.EN) {
                StageUnlockOverlay(
                    state = baseState,
                    stage = Stages.ALL[1],
                    onContinue = {},
                    onShare = {}
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(50)
        composeRule.mainClock.advanceTimeBy(120)
        composeRule.onNodeWithTag("celebration_particle_burst").assertExists()
        composeRule.onNodeWithTag("stage_unlock_continue_button").assertExists()
    }

    @Test
    fun evolutionScreenStageUpgradeSpawnsCelebrationParticleBurst() {
        var lifetimeSteps by mutableStateOf(24_900L)
        val baseState = MainUiState(
            isReady = true,
            profile = ProfileData(petName = "Biscuit", goal = 6_000, language = AppLanguage.EN, onboardingDone = true),
            sdkStatus = HealthSdkStatus.UNAVAILABLE
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SteppybaraTheme(language = AppLanguage.EN) {
                EvolutionScreen(
                    state = baseState.copy(
                        lifetimeSteps = lifetimeSteps,
                        stageProgress = Stages.progressToNextStage(lifetimeSteps)
                    ),
                    onTapCompanion = {}
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(100)
        composeRule.onNodeWithTag("celebration_particle_burst").assertDoesNotExist()

        // Crossing 25,000 lifetime steps advances from Stage 1 to Stage 2 and spawns particles
        lifetimeSteps = 25_100L
        composeRule.mainClock.advanceTimeBy(120)
        composeRule.onNodeWithTag("celebration_particle_burst").assertExists()
    }
}
