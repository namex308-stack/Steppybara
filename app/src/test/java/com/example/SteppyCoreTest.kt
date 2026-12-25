package com.example

import com.example.core.Accessories
import com.example.core.Achievements
import com.example.core.AppLanguage
import com.example.core.CapyPose
import com.example.core.CheerTone
import com.example.core.DailyStepsEntry
import com.example.core.MotionActivityState
import com.example.core.NameValidator
import com.example.core.Personality
import com.example.core.PoseResolver
import com.example.core.ProfileData
import com.example.core.Stages
import com.example.core.StepEngine
import com.example.feedback.SynthEngine
import com.example.health.MotionCadenceAnalyzer
import com.example.notifications.ReminderScheduler
import com.example.viewmodel.MainUiState
import com.example.viewmodel.MilestoneEventType
import com.example.viewmodel.PreviewConfig
import com.example.viewmodel.milestoneTypeForSteps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId

class SteppyCoreTest {

    @Test
    fun monotonicMergeNeverDecreasesOrGoesNegative() {
        assertEquals(5000, StepEngine.mergeDailySteps(5000, 3200))
        assertEquals(6400, StepEngine.mergeDailySteps(5000, 6400))
        assertEquals(0, StepEngine.mergeDailySteps(-100, -5))
        assertEquals(120, StepEngine.mergeDailySteps(0, 120))
    }

    @Test
    fun dstTransitionsPreserveLocalDayBoundaries() {
        val zone = ZoneId.of("America/New_York")
        // Spring forward (23-hour day)
        val springDay = LocalDate.of(2026, 3, 8)
        val springHours = Duration.between(
            StepEngine.startOfLocalDay(springDay, zone),
            StepEngine.endOfLocalDay(springDay, zone)
        ).toHours()
        assertEquals(23L, springHours)

        // Fall back (25-hour day)
        val fallDay = LocalDate.of(2026, 11, 1)
        val fallHours = Duration.between(
            StepEngine.startOfLocalDay(fallDay, zone),
            StepEngine.endOfLocalDay(fallDay, zone)
        ).toHours()
        assertEquals(25L, fallHours)
    }

    @Test
    fun emptyDataReturnsZeroLifetimeAndStageOne() {
        assertEquals(0L, StepEngine.computeLifetime(emptyList()))
        assertEquals(0, StepEngine.countGoalDays(emptyList()))
        assertEquals(0, StepEngine.bestDaySteps(emptyList()))
        val progress = Stages.progressToNextStage(0L)
        assertEquals(1, progress.currentStage.number)
        assertEquals(2, progress.nextStage?.number)
        assertEquals(25_000L, progress.remainingSteps)
        assertEquals(0f, progress.progressFraction, 0.0001f)
    }

    @Test
    fun stageThresholdsMatchSpecBoundaries() {
        assertEquals(1, Stages.computeStage(0L).number)
        assertEquals(1, Stages.computeStage(24_999L).number)
        assertEquals(2, Stages.computeStage(25_000L).number)
        assertEquals(3, Stages.computeStage(100_000L).number)
        assertEquals(4, Stages.computeStage(250_000L).number)
        assertEquals(5, Stages.computeStage(500_000L).number)
        assertEquals(6, Stages.computeStage(1_000_000L).number)
        assertEquals(7, Stages.computeStage(2_000_000L).number)
        assertEquals(8, Stages.computeStage(5_000_000L).number)

        val maxProgress = Stages.progressToNextStage(6_000_000L)
        assertEquals(8, maxProgress.currentStage.number)
        assertNull(maxProgress.nextStage)
        assertEquals(1f, maxProgress.progressFraction, 0.0001f)
        assertEquals(0L, maxProgress.remainingSteps)
    }

    @Test
    fun posePriorityOrderMatchesSpec() {
        // 1. Goal reached -> FLEX
        assertEquals(CapyPose.FLEX, PoseResolver.resolvePose(8000, 6000, 100, 23, Personality.SLEEPY))
        // 2. Actively walking (>40 in 5m) -> RUN_A / RUN_B
        assertEquals(CapyPose.RUN_A, PoseResolver.resolvePose(1000, 6000, 45, 14, Personality.CALM, runFrameA = true))
        assertEquals(CapyPose.RUN_B, PoseResolver.resolvePose(1000, 6000, 45, 14, Personality.CALM, runFrameA = false))
        // 3. >= 40% goal -> WALK
        assertEquals(CapyPose.WALK, PoseResolver.resolvePose(2400, 6000, 0, 23, Personality.SLEEPY))
        // 4. 0 steps -> SLEEP_A
        assertEquals(CapyPose.SLEEP_A, PoseResolver.resolvePose(0, 6000, 0, 12, Personality.BRAVE))
        // 5. Night hours (22..5) -> LYING_LEAF
        assertEquals(CapyPose.LYING_LEAF, PoseResolver.resolvePose(500, 6000, 0, 23, Personality.BRAVE))
        assertEquals(CapyPose.LYING_LEAF, PoseResolver.resolvePose(500, 6000, 0, 4, Personality.PLAYFUL))
        // 6. Personality idles
        assertEquals(CapyPose.IDLE_STAND, PoseResolver.resolvePose(500, 6000, 0, 12, Personality.CALM))
        assertEquals(CapyPose.SHY, PoseResolver.resolvePose(500, 6000, 0, 12, Personality.PLAYFUL))
        assertEquals(CapyPose.IDLE_BIG, PoseResolver.resolvePose(500, 6000, 0, 12, Personality.BRAVE))
        assertEquals(CapyPose.SLEEP_B, PoseResolver.resolvePose(500, 6000, 0, 12, Personality.SLEEPY))
    }

    @Test
    fun nameValidationSupportsEnglishAndArabicAndRejectsEmojis() {
        val validEn = NameValidator.validate("  Mochi   Jr 2 ")
        assertTrue(validEn is NameValidator.ValidationResult.Valid)
        assertEquals("Mochi Jr 2", (validEn as NameValidator.ValidationResult.Valid).cleaned)

        val validAr = NameValidator.validate("  موتشي  ")
        assertTrue(validAr is NameValidator.ValidationResult.Valid)
        assertEquals("موتشي", (validAr as NameValidator.ValidationResult.Valid).cleaned)

        assertEquals(NameValidator.ValidationResult.Empty, NameValidator.validate("   "))
        assertEquals(NameValidator.ValidationResult.TooLong, NameValidator.validate("ABCDEFGHIJKLMNOPQ"))
        assertEquals(NameValidator.ValidationResult.InvalidCharacters, NameValidator.validate("Mochi 🐹"))
    }

    @Test
    fun achievementsEvaluateNonConsecutiveGoalDaysAndStages() {
        val entries = listOf(
            DailyStepsEntry("2026-12-01", 6500, 6000),
            DailyStepsEntry("2026-12-02", 0, 6000),
            DailyStepsEntry("2026-12-03", 10_200, 6000),
            DailyStepsEntry("2026-12-05", 6000, 6000),
            DailyStepsEntry("2026-12-07", 6100, 6000),
            DailyStepsEntry("2026-12-09", 6200, 6000),
            DailyStepsEntry("2026-12-11", 6300, 6000),
            DailyStepsEntry("2026-12-13", 6400, 6000)
        )
        val lifetime = StepEngine.computeLifetime(entries)
        val earned = Achievements.evaluateEarnedKeys(entries, lifetime, onboardingDone = true)
        assertTrue("named_pet" in earned)
        assertTrue("first_1k" in earned)
        assertTrue("first_goal" in earned)
        assertTrue("ten_k_day" in earned)
        assertTrue("seven_goal_days" in earned)
        assertTrue("stage_2" in earned)
        assertFalse("stage_3" in earned)
    }

    @Test
    fun formatsNumbersWithWesternDigitsAndGrouping() {
        assertEquals("10,000", StepEngine.formatNumber(10_000))
        assertEquals("5,000,000", StepEngine.formatNumber(5_000_000L))
        assertEquals(6, NameValidator.suggestions(AppLanguage.AR, Personality.CALM, 0).size)
    }

    @Test
    fun accessoriesUnlockProgressivelyAcrossStages1To8() {
        assertEquals(8, Accessories.ALL.size)
        assertTrue(Accessories.isUnlocked(Accessories.KEY_NONE, 1))
        assertFalse(Accessories.isUnlocked(Accessories.KEY_SPROUT, 1))
        assertTrue(Accessories.isUnlocked(Accessories.KEY_SPROUT, 2))
        assertFalse(Accessories.isUnlocked(Accessories.KEY_CROWN, 7))
        assertTrue(Accessories.isUnlocked(Accessories.KEY_CROWN, 8))
        assertEquals(Accessories.KEY_NONE, Accessories.byKey("unknown_key").key)
        assertEquals(Accessories.KEY_YUZU, Accessories.byKey(Accessories.KEY_YUZU).key)
    }

    @Test
    fun previewModeOverridesDisplayValuesWithoutMutatingRealData() {
        val state = MainUiState(
            profile = ProfileData(goal = 6000, personality = Personality.CALM),
            todaySteps = 0,
            lifetimeSteps = 0L,
            last5MinDelta = 0,
            currentPose = CapyPose.SLEEP_A,
            preview = PreviewConfig(
                enabled = true,
                todaySteps = 4500,
                delta5Min = 60,
                stageNumber = 6
            )
        )
        // Real fields stay untouched
        assertEquals(0, state.todaySteps)
        assertEquals(0L, state.lifetimeSteps)
        assertEquals(1, state.stageProgress.currentStage.number)
        // Display fields reflect preview override
        assertEquals(4500, state.displayTodaySteps)
        assertEquals(60, state.displayLast5MinDelta)
        assertEquals(6, state.displayStageProgress.currentStage.number)
        assertEquals(CapyPose.RUN_A, state.displayPose)

        val disabled = state.copy(preview = state.preview.copy(enabled = false))
        assertEquals(0, disabled.displayTodaySteps)
        assertEquals(1, disabled.displayStageProgress.currentStage.number)
        assertEquals(CapyPose.SLEEP_A, disabled.displayPose)
    }

    @Test
    fun synthEngineProducesBoundedNonEmptyWaveforms() {
        val cues = listOf(
            SynthEngine.petNotes(1.0),
            SynthEngine.softPopNotes(),
            SynthEngine.milestoneChimeNotes(),
            SynthEngine.goalReachedNotes(),
            SynthEngine.stageUnlockNotes()
        )
        cues.forEach { notes ->
            val pcm = SynthEngine.renderNotesToPcm(notes)
            assertTrue("Expected non-empty PCM buffer", pcm.size > 500)
            // Soft limiter keeps peaks comfortably below Short.MAX_VALUE
            assertTrue("Expected soft-limited peaks", pcm.all { it > -31_000 && it < 31_000 })
            // Soft attack/tail fade ensures zero-click start and finish
            assertEquals(0.toShort(), pcm.first())
            assertTrue(kotlin.math.abs(pcm.last().toInt()) < 10)
        }
    }

    @Test
    fun reminderBodyRespectsCheerToneAndLanguageWithoutMochi() {
        for (lang in AppLanguage.entries) {
            val nonQuietBodies = listOf(CheerTone.GENTLE, CheerTone.PLAYFUL, CheerTone.ENERGETIC).map { tone ->
                val body = ReminderScheduler.reminderBody("Biscuit", tone, lang, isTest = false)
                assertTrue(body.contains("Biscuit"))
                assertFalse(body.contains("Mochi", ignoreCase = true) || body.contains("موتشي"))
                body
            }
            assertEquals(3, nonQuietBodies.toSet().size)
        }
        val enTest = ReminderScheduler.reminderBody("Biscuit", CheerTone.PLAYFUL, AppLanguage.EN, isTest = true)
        assertTrue(enTest.endsWith("(Test reminder)"))
        val arTest = ReminderScheduler.reminderBody("بسكوت", CheerTone.ENERGETIC, AppLanguage.AR, isTest = true)
        assertTrue(arTest.endsWith("(تذكير تجريبي)"))
    }

    @Test
    fun milestoneTypeForStepsMapsQuarterHalfThreeQuarterAndGoal() {
        assertNull(milestoneTypeForSteps(0, 6000))
        assertNull(milestoneTypeForSteps(1499, 6000))
        assertEquals(MilestoneEventType.QUARTER_GOAL, milestoneTypeForSteps(1500, 6000))
        assertEquals(MilestoneEventType.HALF_GOAL, milestoneTypeForSteps(3000, 6000))
        assertEquals(MilestoneEventType.THREE_QUARTER_GOAL, milestoneTypeForSteps(4500, 6000))
        assertEquals(MilestoneEventType.GOAL_REACHED, milestoneTypeForSteps(6000, 6000))
        assertEquals(MilestoneEventType.GOAL_REACHED, milestoneTypeForSteps(9200, 6000))
    }

    @Test
    fun synchronizedPoseMatchesRunningWalkingAndStandingStill() {
        assertEquals(CapyPose.IDLE_STAND, PoseResolver.resolveSynchronizedPose(MotionActivityState.STILL, runFrameA = true))
        assertEquals(CapyPose.WALK, PoseResolver.resolveSynchronizedPose(MotionActivityState.WALKING, runFrameA = true))
        assertEquals(CapyPose.WALK, PoseResolver.resolveSynchronizedPose(MotionActivityState.WALKING, runFrameA = false))
        assertEquals(CapyPose.RUN_A, PoseResolver.resolveSynchronizedPose(MotionActivityState.RUNNING, runFrameA = true))
        assertEquals(CapyPose.RUN_B, PoseResolver.resolveSynchronizedPose(MotionActivityState.RUNNING, runFrameA = false))
    }

    @Test
    fun motionCadenceAnalyzerClassifiesStillWalkingRunningAndTimeout() {
        val analyzer = MotionCadenceAnalyzer()
        // Baseline gravity calibration at rest
        var t = 1_000L
        assertEquals(MotionActivityState.STILL, analyzer.onAccelerometerSample(0f, 9.81f, 0f, t))
        t += 200L
        assertEquals(MotionActivityState.STILL, analyzer.onAccelerometerSample(0.05f, 9.82f, 0.02f, t))

        // Walking cadence (~1.5 steps/sec -> every 660ms with gentle impulse)
        var state = MotionActivityState.STILL
        repeat(3) { step ->
            t += 660L
            state = analyzer.onAccelerometerSample(0f, 13.8f, 0f, t)
            // Return to gravity between steps
            analyzer.onAccelerometerSample(0f, 9.81f, 0f, t + 120L)
        }
        assertEquals(MotionActivityState.WALKING, state)

        // Running cadence (~2.9 steps/sec -> every 340ms with stronger stride impulse)
        repeat(4) {
            t += 340L
            state = analyzer.onAccelerometerSample(0f, 17.5f, 0f, t)
            analyzer.onAccelerometerSample(0f, 9.81f, 0f, t + 100L)
        }
        assertEquals(MotionActivityState.RUNNING, state)

        // Person stands still -> returns cleanly to STILL after timeout
        assertEquals(MotionActivityState.STILL, analyzer.currentState(t + 2_100L))
    }

    @Test
    fun motionCadenceAnalyzerRejectsTwoBumpFalsePositivesAndClockRewinds() {
        val analyzer = MotionCadenceAnalyzer()
        var t = 1_000L
        assertEquals(MotionActivityState.STILL, analyzer.onAccelerometerSample(0f, 9.81f, 0f, t))

        // 1) Casual pickup + set-down (2 bumps 600ms apart) must NOT trigger WALKING
        t += 600L
        assertEquals(MotionActivityState.STILL, analyzer.onAccelerometerSample(0f, 13.5f, 0f, t))
        analyzer.onAccelerometerSample(0f, 9.81f, 0f, t + 100L)
        t += 600L
        assertEquals(MotionActivityState.STILL, analyzer.onAccelerometerSample(0f, 13.5f, 0f, t))

        // 2) Two sharp jolts 250ms apart must NOT trigger RUNNING
        analyzer.reset()
        t = 1_000L
        analyzer.onAccelerometerSample(0f, 9.81f, 0f, t)
        t += 250L
        assertEquals(MotionActivityState.STILL, analyzer.onAccelerometerSample(0f, 18.0f, 0f, t))
        analyzer.onAccelerometerSample(0f, 9.81f, 0f, t + 80L)
        t += 250L
        assertEquals(MotionActivityState.STILL, analyzer.onAccelerometerSample(0f, 18.0f, 0f, t))

        // 3) Sparse taps (< 0.95 steps/sec) must stay STILL
        analyzer.reset()
        t = 1_000L
        analyzer.onAccelerometerSample(0f, 9.81f, 0f, t)
        repeat(3) {
            t += 1_200L
            val s = analyzer.onAccelerometerSample(0f, 13.5f, 0f, t)
            assertEquals(MotionActivityState.STILL, s)
            analyzer.onAccelerometerSample(0f, 9.81f, 0f, t + 100L)
        }

        // 4) Gentle walk (~1.25 steps/sec, 3 peaks 800ms apart) classifies as WALKING (no false negative)
        analyzer.reset()
        t = 1_000L
        analyzer.onAccelerometerSample(0f, 9.81f, 0f, t)
        var gentleState = MotionActivityState.STILL
        repeat(3) {
            t += 800L
            gentleState = analyzer.onAccelerometerSample(0f, 13.0f, 0f, t)
            analyzer.onAccelerometerSample(0f, 9.81f, 0f, t + 120L)
        }
        assertEquals(MotionActivityState.WALKING, gentleState)

        // 5) Clock rewind does not deadlock subsequent walking classification
        t = 500L
        assertEquals(MotionActivityState.STILL, analyzer.onAccelerometerSample(0f, 9.81f, 0f, t))
        repeat(3) {
            t += 650L
            gentleState = analyzer.onAccelerometerSample(0f, 13.6f, 0f, t)
            analyzer.onAccelerometerSample(0f, 9.81f, 0f, t + 100L)
        }
        assertEquals(MotionActivityState.WALKING, gentleState)
    }
}
