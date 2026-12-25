package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.Accessories
import com.example.core.AppLanguage
import com.example.core.CapyPose
import com.example.core.CheerTone
import com.example.core.DailyStepsEntry
import com.example.core.MoodState
import com.example.core.MotionActivityState
import com.example.core.NameValidator
import com.example.core.NotificationPrefs
import com.example.core.Personality
import com.example.core.PoseResolver
import com.example.core.ProfileData
import com.example.core.StageDef
import com.example.core.StageProgress
import com.example.core.Stages
import com.example.core.StepEngine
import com.example.core.WalkMotive
import com.example.core.WalkTime
import com.example.data.SteppyRepository
import com.example.feedback.SteppyFeedback
import com.example.health.HealthSdkStatus
import com.example.health.LiveMotionTracker
import com.example.health.StepsProvider
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

enum class MainTab {
    TODAY,
    EVOLUTION,
    JOURNEY,
    ACHIEVEMENTS
}

enum class OnboardingStep {
    LANGUAGE,
    MEET,
    QUIZ_1_GOAL,
    QUIZ_2_WALK_TIME,
    QUIZ_3_TONE,
    QUIZ_4_MOTIVE,
    QUIZ_5_PERSONALITY,
    NAME,
    PERMISSION,
    IMPORT_REVEAL
}

data class SharePayload(
    val steps: Int,
    val headlineOverride: String? = null,
    val pose: CapyPose = CapyPose.FLEX
)

data class PreviewConfig(
    val enabled: Boolean = false,
    val todaySteps: Int = 6500,
    val delta5Min: Int = 0,
    val stageNumber: Int = 4
)

enum class MilestoneEventType(val rank: Int) {
    QUARTER_GOAL(1),
    HALF_GOAL(2),
    THREE_QUARTER_GOAL(3),
    GOAL_REACHED(4),
    ACHIEVEMENT_UNLOCKED(5)
}

data class MilestoneFeedbackEvent(
    val id: Long,
    val type: MilestoneEventType,
    val badgeTitle: String? = null
)

fun milestoneTypeForSteps(steps: Int, goal: Int): MilestoneEventType? {
    val safeGoal = goal.coerceAtLeast(1)
    return when {
        steps >= safeGoal -> MilestoneEventType.GOAL_REACHED
        steps >= (safeGoal * 3) / 4 -> MilestoneEventType.THREE_QUARTER_GOAL
        steps >= safeGoal / 2 -> MilestoneEventType.HALF_GOAL
        steps >= safeGoal / 4 -> MilestoneEventType.QUARTER_GOAL
        else -> null
    }
}

data class MainUiState(
    val isReady: Boolean = false,
    val profile: ProfileData = ProfileData(),
    val dailyEntries: List<DailyStepsEntry> = emptyList(),
    val unlockedAchievements: Map<String, String> = emptyMap(),
    val notificationPrefs: NotificationPrefs = NotificationPrefs(),
    val equippedAccessoryKey: String = Accessories.KEY_NONE,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val preview: PreviewConfig = PreviewConfig(),
    val todaySteps: Int = 0,
    val lifetimeSteps: Long = 0L,
    val stageProgress: StageProgress = Stages.progressToNextStage(0L),
    val last5MinDelta: Int = 0,
    val runFrameA: Boolean = true,
    val motionActivity: MotionActivityState = MotionActivityState.STILL,
    val currentPose: CapyPose = CapyPose.IDLE_STAND,
    val currentMood: MoodState = MoodState.ZERO_STEPS,
    val speechVariant: Int = 0,
    val sdkStatus: HealthSdkStatus = HealthSdkStatus.UNAVAILABLE,
    val hasHealthPermission: Boolean = false,
    val isRefreshing: Boolean = false,
    val activeTab: MainTab = MainTab.TODAY,
    val onboardingStep: OnboardingStep = OnboardingStep.LANGUAGE,
    val draftProfile: ProfileData = ProfileData(),
    val nameInput: String = "Mochi",
    val nameSuggestionPage: Int = 0,
    val isImporting30Days: Boolean = false,
    val imported30DayTotal: Long = 0L,
    val stageUnlockModal: StageDef? = null,
    val shareModal: SharePayload? = null,
    val showSettings: Boolean = false,
    val showPrivacyModal: Boolean = false,
    val showAboutModal: Boolean = false,
    val showNotifPrompt: Boolean = false,
    val showQuizRerun: Boolean = false,
    val milestoneEvent: MilestoneFeedbackEvent? = null,
    val goalCelebrationSeq: Long = 0L,
    val evolutionCelebrationSeq: Long = 0L
) {
    val displayTodaySteps: Int
        get() = if (preview.enabled) preview.todaySteps else todaySteps

    val displayLast5MinDelta: Int
        get() = if (preview.enabled) preview.delta5Min else last5MinDelta

    val displayLifetimeSteps: Long
        get() = if (preview.enabled) {
            val stageDef = Stages.ALL.firstOrNull { it.number == preview.stageNumber } ?: Stages.ALL.first()
            stageDef.minSteps + preview.todaySteps.toLong()
        } else lifetimeSteps

    val displayStageProgress: StageProgress
        get() = if (preview.enabled) Stages.progressToNextStage(displayLifetimeSteps) else stageProgress

    val displayMotionActivity: MotionActivityState
        get() = if (preview.enabled) {
            when {
                preview.delta5Min > 40 -> MotionActivityState.RUNNING
                preview.todaySteps in 1 until profile.goal.coerceAtLeast(1) -> MotionActivityState.WALKING
                else -> MotionActivityState.STILL
            }
        } else motionActivity

    val displayPose: CapyPose
        get() = if (preview.enabled) {
            PoseResolver.resolveSynchronizedPose(
                motionActivity = displayMotionActivity,
                runFrameA = runFrameA
            )
        } else currentPose

    val displayMood: MoodState
        get() {
            val resolved = if (preview.enabled) {
                PoseResolver.resolveMood(
                    stepsToday = displayTodaySteps,
                    goal = profile.goal,
                    stepsDeltaLast5Min = displayLast5MinDelta,
                    hourOfDay = LocalTime.now().hour,
                    isReturning = false
                )
            } else currentMood
            return when (displayMotionActivity) {
                MotionActivityState.RUNNING -> MoodState.ACTIVE_RUN
                MotionActivityState.WALKING -> if (resolved == MoodState.GOAL_REACHED) MoodState.GOAL_REACHED else MoodState.WALKING
                MotionActivityState.STILL -> resolved
            }
        }
}

class MainViewModel(
    private val appContext: Context,
    private val repository: SteppyRepository,
    private val stepsProvider: StepsProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var didCheckNotifPromptThisSession = false
    private var lastObservedTodaySteps: Int? = null
    private var lastObservedTierRank: Int = 0
    private var lastObservedStageNumber: Int? = null
    private var milestoneSeq: Long = 0L

    private val motionTracker = LiveMotionTracker(
        context = appContext,
        scope = viewModelScope,
        onMotionChanged = ::updateMotionActivity
    )

    init {
        viewModelScope.launch {
            val deviceLang = AppLanguage.fromCode(Locale.getDefault().language)
            withContext(Dispatchers.IO) {
                repository.ensureDefaults(deviceLang)
            }
            observeDatabase()
            refreshHealthStatusAndSteps(importHistory = false)
            startRunFrameLoop()
        }
    }

    fun startMotionTracking() {
        motionTracker.start()
    }

    fun stopMotionTracking() {
        motionTracker.stop()
    }

    fun updateMotionActivity(activity: MotionActivityState) {
        _uiState.update { state ->
            val syncedPose = PoseResolver.resolveSynchronizedPose(
                motionActivity = activity,
                runFrameA = state.runFrameA
            )
            state.copy(
                motionActivity = activity,
                currentPose = syncedPose
            )
        }
    }

    override fun onCleared() {
        motionTracker.stop()
        super.onCleared()
    }

    private fun observeDatabase() {
        viewModelScope.launch {
            repository.feedbackPrefsFlow.collect { (sound, haptics) ->
                SteppyFeedback.configure(sound, haptics)
                _uiState.update { it.copy(soundEnabled = sound, hapticsEnabled = haptics) }
            }
        }
        viewModelScope.launch {
            combine(
                repository.profileFlow,
                repository.dailyStepsFlow,
                repository.unlockedAchievementsFlow,
                repository.notificationPrefsFlow,
                repository.equippedAccessoryFlow
            ) { profile, entries, achievements, notifPrefs, accessoryKey ->
                Quint(profile, entries, achievements, notifPrefs, accessoryKey)
            }.collect { (profileOpt, entries, achievements, notifPrefs, accessoryKey) ->
                val profile = profileOpt ?: ProfileData()
                val todayKey = StepEngine.todayKey()
                val todaySteps = entries.firstOrNull { it.dateKey == todayKey }?.steps ?: 0
                val lifetime = StepEngine.computeLifetime(entries)
                val stageProgress = Stages.progressToNextStage(lifetime)
                val isReturning = StepEngine.isReturningAfterPause(entries, LocalDate.now())
                val hour = LocalTime.now().hour

                // Celebrate live forward crossings of 25%, 50%, 75%, or 100% daily goal (never on initial DB load)
                val crossedType = milestoneTypeForSteps(todaySteps, profile.goal)
                val currentTierRank = crossedType?.rank ?: 0
                var emittedMilestone: MilestoneFeedbackEvent? = null
                var triggerGoalCelebration = false
                if (lastObservedTodaySteps != null && profile.onboardingDone && currentTierRank > lastObservedTierRank && crossedType != null) {
                    when (crossedType) {
                        MilestoneEventType.GOAL_REACHED -> {
                            SteppyFeedback.playGoalReached(appContext)
                            triggerGoalCelebration = true
                        }
                        MilestoneEventType.THREE_QUARTER_GOAL,
                        MilestoneEventType.HALF_GOAL -> SteppyFeedback.playMilestoneChime(appContext)
                        MilestoneEventType.QUARTER_GOAL,
                        MilestoneEventType.ACHIEVEMENT_UNLOCKED -> SteppyFeedback.playSoftPop(appContext)
                    }
                    emittedMilestone = MilestoneFeedbackEvent(id = ++milestoneSeq, type = crossedType)
                }
                lastObservedTodaySteps = todaySteps
                lastObservedTierRank = currentTierRank

                val currentStageNumber = stageProgress.currentStage.number
                val triggerEvolutionCelebration = lastObservedStageNumber != null &&
                    profile.onboardingDone &&
                    currentStageNumber > (lastObservedStageNumber ?: currentStageNumber)
                lastObservedStageNumber = currentStageNumber

                _uiState.update { state ->
                    val pose = PoseResolver.resolveSynchronizedPose(
                        motionActivity = state.motionActivity,
                        runFrameA = state.runFrameA
                    )
                    val mood = PoseResolver.resolveMood(
                        stepsToday = todaySteps,
                        goal = profile.goal,
                        stepsDeltaLast5Min = state.last5MinDelta,
                        hourOfDay = hour,
                        isReturning = isReturning
                    )
                    val initialDraft = if (!state.isReady) profile else state.draftProfile
                    val initialName = if (!state.isReady) profile.petName else state.nameInput
                    state.copy(
                        isReady = true,
                        profile = profile,
                        dailyEntries = entries,
                        unlockedAchievements = achievements,
                        notificationPrefs = notifPrefs,
                        equippedAccessoryKey = accessoryKey,
                        todaySteps = todaySteps,
                        lifetimeSteps = lifetime,
                        stageProgress = stageProgress,
                        currentPose = pose,
                        currentMood = mood,
                        draftProfile = initialDraft,
                        nameInput = initialName,
                        milestoneEvent = emittedMilestone ?: state.milestoneEvent,
                        goalCelebrationSeq = if (triggerGoalCelebration) state.goalCelebrationSeq + 1L else state.goalCelebrationSeq,
                        evolutionCelebrationSeq = if (triggerEvolutionCelebration) state.evolutionCelebrationSeq + 1L else state.evolutionCelebrationSeq
                    )
                }

                // Check calm post-onboarding notification prompt once
                if (profile.onboardingDone && !didCheckNotifPromptThisSession && profile.tone != CheerTone.QUIET) {
                    didCheckNotifPromptThisSession = true
                    val alreadyPrompted = repository.wasNotifPrompted()
                    if (!alreadyPrompted) {
                        _uiState.update { it.copy(showNotifPrompt = true) }
                    }
                }
            }
        }
    }

    private fun startRunFrameLoop() {
        viewModelScope.launch {
            while (true) {
                delay(220)
                val st = _uiState.value
                if (st.displayMotionActivity == MotionActivityState.RUNNING) {
                    val nextFrame = !st.runFrameA
                    val newPose = PoseResolver.resolveSynchronizedPose(
                        motionActivity = st.motionActivity,
                        runFrameA = nextFrame
                    )
                    _uiState.update { it.copy(runFrameA = nextFrame, currentPose = newPose) }
                }
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun cycleSpeechLine() {
        _uiState.update { it.copy(speechVariant = it.speechVariant + 1) }
    }

    fun refreshHealthStatusAndSteps(importHistory: Boolean = false) {
        if (_uiState.value.isRefreshing && !importHistory) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            val goal = _uiState.value.profile.goal
            val onboardingDone = _uiState.value.profile.onboardingDone

            val (sdkStatus, hasPerm, delta, newlyUnlocked, allEntries, lastSeen) = withContext(Dispatchers.IO) {
                val status = stepsProvider.getSdkStatus()
                val perm = if (status == HealthSdkStatus.AVAILABLE) {
                    stepsProvider.hasReadPermission()
                } else false

                var recentDelta = 0
                if (status == HealthSdkStatus.AVAILABLE && perm) {
                    val map = if (importHistory) {
                        stepsProvider.readLastDaysSteps(30)
                    } else {
                        mapOf(StepEngine.todayKey() to stepsProvider.readTodaySteps())
                    }
                    recentDelta = stepsProvider.readLast5MinutesSteps()
                    if (map.isNotEmpty()) {
                        repository.mergeDailyStepMap(map, goal)
                    }
                }

                val unlocked = repository.syncAchievements(onboardingDone)
                val entries = repository.getAllDailySteps()
                val seen = repository.getLastSeenStage()
                RefreshResult(status, perm, recentDelta, unlocked, entries, seen)
            }

            val lifetime = StepEngine.computeLifetime(allEntries)
            val currentStage = Stages.computeStage(lifetime)
            val stageToCelebrate = if (onboardingDone && currentStage.number > lastSeen) {
                currentStage
            } else null

            var badgeMilestone: MilestoneFeedbackEvent? = null
            if (onboardingDone && newlyUnlocked.isNotEmpty() && stageToCelebrate == null) {
                SteppyFeedback.playMilestoneChime(appContext)
                val lang = _uiState.value.profile.language
                val badgeTitle = com.example.core.Achievements.ALL
                    .firstOrNull { it.key == newlyUnlocked.first() }
                    ?.title(lang)
                badgeMilestone = MilestoneFeedbackEvent(
                    id = ++milestoneSeq,
                    type = MilestoneEventType.ACHIEVEMENT_UNLOCKED,
                    badgeTitle = badgeTitle
                )
            }

            _uiState.update { state ->
                val pose = PoseResolver.resolveSynchronizedPose(
                    motionActivity = state.motionActivity,
                    runFrameA = state.runFrameA
                )
                state.copy(
                    sdkStatus = sdkStatus,
                    hasHealthPermission = hasPerm,
                    last5MinDelta = delta,
                    currentPose = pose,
                    isRefreshing = false,
                    stageUnlockModal = stageToCelebrate ?: state.stageUnlockModal,
                    milestoneEvent = state.milestoneEvent ?: badgeMilestone
                )
            }
        }
    }

    fun requiredHealthPermissions(): Set<String> = stepsProvider.requiredPermissions()

    // --- Onboarding ---

    fun setOnboardingLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            repository.updateLanguage(lang)
            val defaultName = NameValidator.defaultName(lang)
            _uiState.update {
                it.copy(
                    draftProfile = it.draftProfile.copy(language = lang, petName = defaultName),
                    nameInput = defaultName,
                    nameSuggestionPage = 0
                )
            }
        }
    }

    fun nextOnboardingStep() {
        _uiState.update { state ->
            val next = when (state.onboardingStep) {
                OnboardingStep.LANGUAGE -> OnboardingStep.QUIZ_1_GOAL
                OnboardingStep.MEET -> OnboardingStep.QUIZ_1_GOAL
                OnboardingStep.QUIZ_1_GOAL -> OnboardingStep.QUIZ_2_WALK_TIME
                OnboardingStep.QUIZ_2_WALK_TIME -> OnboardingStep.QUIZ_3_TONE
                OnboardingStep.QUIZ_3_TONE -> OnboardingStep.QUIZ_4_MOTIVE
                OnboardingStep.QUIZ_4_MOTIVE -> OnboardingStep.QUIZ_5_PERSONALITY
                OnboardingStep.QUIZ_5_PERSONALITY -> OnboardingStep.NAME
                OnboardingStep.NAME -> OnboardingStep.PERMISSION
                OnboardingStep.PERMISSION -> OnboardingStep.IMPORT_REVEAL
                OnboardingStep.IMPORT_REVEAL -> OnboardingStep.IMPORT_REVEAL
            }
            state.copy(onboardingStep = next)
        }
    }

    fun previousOnboardingStep() {
        _uiState.update { state ->
            val prev = when (state.onboardingStep) {
                OnboardingStep.LANGUAGE -> OnboardingStep.LANGUAGE
                OnboardingStep.MEET -> OnboardingStep.LANGUAGE
                OnboardingStep.QUIZ_1_GOAL -> OnboardingStep.LANGUAGE
                OnboardingStep.QUIZ_2_WALK_TIME -> OnboardingStep.QUIZ_1_GOAL
                OnboardingStep.QUIZ_3_TONE -> OnboardingStep.QUIZ_2_WALK_TIME
                OnboardingStep.QUIZ_4_MOTIVE -> OnboardingStep.QUIZ_3_TONE
                OnboardingStep.QUIZ_5_PERSONALITY -> OnboardingStep.QUIZ_4_MOTIVE
                OnboardingStep.NAME -> OnboardingStep.QUIZ_5_PERSONALITY
                OnboardingStep.PERMISSION -> OnboardingStep.NAME
                OnboardingStep.IMPORT_REVEAL -> OnboardingStep.PERMISSION
            }
            state.copy(onboardingStep = prev)
        }
    }

    fun setDraftGoal(goal: Int) {
        _uiState.update { it.copy(draftProfile = it.draftProfile.copy(goal = goal)) }
    }

    fun setDraftWalkTime(walkTime: WalkTime) {
        _uiState.update { it.copy(draftProfile = it.draftProfile.copy(walkTime = walkTime)) }
    }

    fun setDraftTone(tone: CheerTone) {
        _uiState.update { it.copy(draftProfile = it.draftProfile.copy(tone = tone)) }
    }

    fun setDraftMotive(motive: WalkMotive) {
        _uiState.update { it.copy(draftProfile = it.draftProfile.copy(motive = motive)) }
    }

    fun setDraftPersonality(personality: Personality) {
        _uiState.update {
            it.copy(
                draftProfile = it.draftProfile.copy(personality = personality),
                nameSuggestionPage = 0
            )
        }
    }

    fun updateNameInput(value: String) {
        _uiState.update { it.copy(nameInput = value) }
    }

    fun shuffleNameSuggestions() {
        _uiState.update { it.copy(nameSuggestionPage = it.nameSuggestionPage + 1) }
    }

    fun confirmDraftNameAndProceed() {
        val result = NameValidator.validate(_uiState.value.nameInput)
        if (result is NameValidator.ValidationResult.Valid) {
            _uiState.update {
                it.copy(
                    nameInput = result.cleaned,
                    draftProfile = it.draftProfile.copy(petName = result.cleaned),
                    onboardingStep = OnboardingStep.PERMISSION
                )
            }
        }
    }

    fun runOnboarding30DayImport() {
        _uiState.update {
            it.copy(
                onboardingStep = OnboardingStep.IMPORT_REVEAL,
                isImporting30Days = true
            )
        }
        viewModelScope.launch {
            val draft = _uiState.value.draftProfile
            val cleanedName = (NameValidator.validate(_uiState.value.nameInput) as? NameValidator.ValidationResult.Valid)?.cleaned
                ?: NameValidator.defaultName(draft.language)

            val savedProfile = draft.copy(
                petName = cleanedName,
                onboardingDone = _uiState.value.profile.onboardingDone
            )
            repository.saveProfile(savedProfile)

            // Apply notification default from Q2 & Q3
            val notifPrefs = NotificationPrefs(
                enabled = savedProfile.tone != CheerTone.QUIET,
                hour = savedProfile.walkTime.defaultHour,
                minute = savedProfile.walkTime.defaultMinute
            )
            repository.updateNotificationPrefs(notifPrefs)
            ReminderScheduler.schedule(appContext, notifPrefs, savedProfile.tone, savedProfile.language)

            val status = stepsProvider.getSdkStatus()
            val hasPerm = status == HealthSdkStatus.AVAILABLE && stepsProvider.hasReadPermission()
            var total = 0L
            if (status == HealthSdkStatus.AVAILABLE && hasPerm) {
                val history = stepsProvider.readLastDaysSteps(30)
                if (history.isNotEmpty()) {
                    repository.mergeDailyStepMap(history, savedProfile.goal)
                }
                total = StepEngine.computeLifetime(repository.getAllDailySteps())
            } else {
                total = StepEngine.computeLifetime(repository.getAllDailySteps())
            }

            delay(900)
            _uiState.update {
                it.copy(
                    sdkStatus = status,
                    hasHealthPermission = hasPerm,
                    isImporting30Days = false,
                    imported30DayTotal = total
                )
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            val current = repository.getProfile() ?: _uiState.value.draftProfile
            val completed = current.copy(onboardingDone = true)
            repository.saveProfile(completed)
            repository.syncAchievements(onboardingDone = true)
            val lifetime = StepEngine.computeLifetime(repository.getAllDailySteps())
            repository.setLastSeenStage(Stages.computeStage(lifetime).number)
            _uiState.update { it.copy(showQuizRerun = false, activeTab = MainTab.TODAY) }
            refreshHealthStatusAndSteps(importHistory = false)
        }
    }

    // --- Settings & Modals ---

    fun openSettings() = _uiState.update { it.copy(showSettings = true) }
    fun closeSettings() = _uiState.update { it.copy(showSettings = false) }

    fun openPrivacyModal() = _uiState.update { it.copy(showPrivacyModal = true) }
    fun closePrivacyModal() = _uiState.update { it.copy(showPrivacyModal = false) }

    fun openAboutModal() = _uiState.update { it.copy(showAboutModal = true) }
    fun closeAboutModal() = _uiState.update { it.copy(showAboutModal = false) }

    fun openShareCard(payload: SharePayload) = _uiState.update { it.copy(shareModal = payload) }
    fun closeShareCard() = _uiState.update { it.copy(shareModal = null) }

    fun dismissStageUnlock(openShare: Boolean = false) {
        val stage = _uiState.value.stageUnlockModal ?: return
        viewModelScope.launch {
            repository.setLastSeenStage(stage.number)
            _uiState.update { state ->
                state.copy(
                    stageUnlockModal = null,
                    shareModal = if (openShare) {
                        SharePayload(
                            steps = state.lifetimeSteps.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
                            pose = CapyPose.FLEX
                        )
                    } else state.shareModal
                )
            }
        }
    }

    fun dismissNotifPrompt(accepted: Boolean) {
        viewModelScope.launch {
            repository.markNotifPrompted()
            val prefs = _uiState.value.notificationPrefs.copy(enabled = accepted)
            repository.updateNotificationPrefs(prefs)
            ReminderScheduler.schedule(
                appContext,
                prefs,
                _uiState.value.profile.tone,
                _uiState.value.profile.language
            )
            _uiState.update { it.copy(showNotifPrompt = false) }
        }
    }

    fun changeLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.updateLanguage(language)
            ReminderScheduler.ensureChannel(appContext, language)
        }
    }

    fun changeGoal(goal: Int) {
        viewModelScope.launch {
            repository.updateGoal(goal)
            repository.syncAchievements(_uiState.value.profile.onboardingDone)
        }
    }

    fun changePetName(name: String): NameValidator.ValidationResult {
        val result = NameValidator.validate(name)
        if (result is NameValidator.ValidationResult.Valid) {
            viewModelScope.launch { repository.updatePetName(result.cleaned) }
        }
        return result
    }

    fun changeTone(tone: CheerTone) {
        viewModelScope.launch {
            repository.updateTone(tone)
            val prefs = repository.getNotificationPrefs()
            ReminderScheduler.schedule(appContext, prefs, tone, _uiState.value.profile.language)
        }
    }

    fun changeNotificationPrefs(prefs: NotificationPrefs) {
        viewModelScope.launch {
            repository.updateNotificationPrefs(prefs)
            ReminderScheduler.schedule(
                appContext,
                prefs,
                _uiState.value.profile.tone,
                _uiState.value.profile.language
            )
        }
    }

    fun selectAccessory(key: String) {
        val state = _uiState.value
        val maxStage = state.displayStageProgress.currentStage.number
        if (Accessories.isUnlocked(key, maxStage) || state.preview.enabled) {
            SteppyFeedback.playSoftPop(appContext)
            viewModelScope.launch { repository.setEquippedAccessory(key) }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        SteppyFeedback.configure(enabled, _uiState.value.hapticsEnabled)
        if (enabled) SteppyFeedback.playSoftPop(appContext)
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        SteppyFeedback.configure(_uiState.value.soundEnabled, enabled)
        if (enabled) SteppyFeedback.playSoftPop(appContext)
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    fun dismissMilestoneEvent() {
        _uiState.update { it.copy(milestoneEvent = null) }
    }

    fun togglePreviewMode(enabled: Boolean) {
        SteppyFeedback.playSoftPop(appContext)
        _uiState.update { state ->
            val nextSteps = if (enabled && state.preview.todaySteps == 0) state.profile.goal else state.preview.todaySteps
            val milestoneType = if (enabled) milestoneTypeForSteps(nextSteps, state.profile.goal) else null
            val previewMilestone = milestoneType?.let {
                MilestoneFeedbackEvent(id = ++milestoneSeq, type = it)
            }
            val triggerGoal = enabled && milestoneType == MilestoneEventType.GOAL_REACHED
            state.copy(
                preview = state.preview.copy(
                    enabled = enabled,
                    todaySteps = nextSteps
                ),
                milestoneEvent = if (enabled) previewMilestone else null,
                goalCelebrationSeq = if (triggerGoal) state.goalCelebrationSeq + 1L else state.goalCelebrationSeq
            )
        }
    }

    fun setPreviewActivityPreset(steps: Int, delta5Min: Int) {
        val goal = _uiState.value.profile.goal
        val milestoneType = milestoneTypeForSteps(steps, goal)
        when (milestoneType) {
            MilestoneEventType.GOAL_REACHED -> SteppyFeedback.playGoalReached(appContext)
            MilestoneEventType.THREE_QUARTER_GOAL,
            MilestoneEventType.HALF_GOAL -> SteppyFeedback.playMilestoneChime(appContext)
            else -> SteppyFeedback.playSoftPop(appContext)
        }
        val previewMilestone = milestoneType?.let {
            MilestoneFeedbackEvent(id = ++milestoneSeq, type = it)
        }
        _uiState.update {
            it.copy(
                preview = it.preview.copy(enabled = true, todaySteps = steps, delta5Min = delta5Min),
                milestoneEvent = previewMilestone,
                goalCelebrationSeq = if (milestoneType == MilestoneEventType.GOAL_REACHED) {
                    it.goalCelebrationSeq + 1L
                } else it.goalCelebrationSeq
            )
        }
    }

    fun setPreviewStage(stageNumber: Int) {
        SteppyFeedback.playStageUnlock(appContext)
        _uiState.update {
            it.copy(
                preview = it.preview.copy(enabled = true, stageNumber = stageNumber.coerceIn(1, 8)),
                evolutionCelebrationSeq = it.evolutionCelebrationSeq + 1L
            )
        }
    }

    fun rerunOnboardingQuiz() {
        val current = _uiState.value.profile
        _uiState.update {
            it.copy(
                showSettings = false,
                showQuizRerun = true,
                onboardingStep = OnboardingStep.QUIZ_1_GOAL,
                draftProfile = current,
                nameInput = current.petName
            )
        }
    }

    fun cancelQuizRerun() {
        _uiState.update { it.copy(showQuizRerun = false) }
    }

    class Factory(
        private val appContext: Context,
        private val repository: SteppyRepository,
        private val stepsProvider: StepsProvider
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(appContext, repository, stepsProvider) as T
        }
    }
}

private data class Quint<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)

private data class RefreshResult(
    val sdkStatus: HealthSdkStatus,
    val hasPermission: Boolean,
    val delta: Int,
    val newlyUnlocked: List<String>,
    val allEntries: List<DailyStepsEntry>,
    val lastSeenStage: Int
)
