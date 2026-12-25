package com.example.data

import com.example.core.Achievements
import com.example.core.AppLanguage
import com.example.core.CheerTone
import com.example.core.DailyStepsEntry
import com.example.core.NotificationPrefs
import com.example.core.Personality
import com.example.core.ProfileData
import com.example.core.StepEngine
import com.example.core.WalkMotive
import com.example.core.WalkTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant

class SteppyRepository(private val dao: SteppyDao) {

    companion object {
        const val KEY_IS_PRO = "isPro"
        const val KEY_NOTIF_ENABLED = "notif_enabled"
        const val KEY_NOTIF_HOUR = "notif_hour"
        const val KEY_NOTIF_MINUTE = "notif_minute"
        const val KEY_LAST_SEEN_STAGE = "last_seen_stage"
        const val KEY_NOTIF_PROMPTED = "notif_prompted"
        const val KEY_EQUIPPED_ACCESSORY = "equipped_accessory"
        const val KEY_SOUND_ENABLED = "sound_enabled"
        const val KEY_HAPTICS_ENABLED = "haptics_enabled"
    }

    val profileFlow: Flow<ProfileData?> = dao.observeProfile().map { it?.toDomain() }

    val dailyStepsFlow: Flow<List<DailyStepsEntry>> = dao.observeAllDailySteps().map { list ->
        list.map { DailyStepsEntry(it.date, it.steps, it.goal) }
    }

    val unlockedAchievementsFlow: Flow<Map<String, String>> = dao.observeAchievements().map { list ->
        list.associate { it.key to it.unlockedAt }
    }

    val notificationPrefsFlow: Flow<NotificationPrefs> = dao.observeSettings().map { list ->
        val map = list.associate { it.key to it.value }
        NotificationPrefs(
            enabled = (map[KEY_NOTIF_ENABLED] ?: "true") == "true",
            hour = map[KEY_NOTIF_HOUR]?.toIntOrNull() ?: 8,
            minute = map[KEY_NOTIF_MINUTE]?.toIntOrNull() ?: 30
        )
    }

    val equippedAccessoryFlow: Flow<String> = dao.observeSettings().map { list ->
        list.firstOrNull { it.key == KEY_EQUIPPED_ACCESSORY }?.value ?: "none"
    }

    /** Returns Pair(soundEnabled, hapticsEnabled), both defaulting to true. */
    val feedbackPrefsFlow: Flow<Pair<Boolean, Boolean>> = dao.observeSettings().map { list ->
        val map = list.associate { it.key to it.value }
        val sound = (map[KEY_SOUND_ENABLED] ?: "true") == "true"
        val haptics = (map[KEY_HAPTICS_ENABLED] ?: "true") == "true"
        sound to haptics
    }

    suspend fun ensureDefaults(deviceLanguage: AppLanguage) {
        if (dao.getProfile() == null) {
            val defaultName = if (deviceLanguage == AppLanguage.AR) "موتشي" else "Mochi"
            dao.upsertProfile(
                ProfileEntity(
                    id = 1,
                    petName = defaultName,
                    goal = 6000,
                    personality = Personality.CALM.key,
                    walkTime = WalkTime.MORNING.key,
                    tone = CheerTone.GENTLE.key,
                    motive = WalkMotive.HEALTH.key,
                    language = deviceLanguage.code,
                    onboardingDone = 0,
                    createdAt = Instant.now().toString()
                )
            )
        }
        if (dao.getSetting(KEY_IS_PRO) == null) {
            dao.upsertSetting(SettingEntity(KEY_IS_PRO, "false"))
        }
        if (dao.getSetting(KEY_LAST_SEEN_STAGE) == null) {
            dao.upsertSetting(SettingEntity(KEY_LAST_SEEN_STAGE, "1"))
        }
    }

    suspend fun saveProfile(profile: ProfileData) {
        dao.upsertProfile(profile.toEntity())
    }

    suspend fun getProfile(): ProfileData? = dao.getProfile()?.toDomain()

    suspend fun updateLanguage(language: AppLanguage) {
        val current = dao.getProfile()?.toDomain() ?: ProfileData(language = language)
        dao.upsertProfile(current.copy(language = language).toEntity())
    }

    suspend fun updateGoal(newGoal: Int) {
        val clamped = newGoal.coerceIn(1_000, 30_000)
        val current = dao.getProfile()?.toDomain() ?: return
        dao.upsertProfile(current.copy(goal = clamped).toEntity())
        val today = StepEngine.todayKey()
        val existing = dao.getDailyStepsForDate(today)
        if (existing != null) {
            dao.upsertDailySteps(existing.copy(goal = clamped))
        }
    }

    suspend fun updatePetName(newName: String) {
        val current = dao.getProfile()?.toDomain() ?: return
        dao.upsertProfile(current.copy(petName = newName).toEntity())
    }

    suspend fun updateTone(tone: CheerTone) {
        val current = dao.getProfile()?.toDomain() ?: return
        dao.upsertProfile(current.copy(tone = tone).toEntity())
        if (tone == CheerTone.QUIET) {
            dao.upsertSetting(SettingEntity(KEY_NOTIF_ENABLED, "false"))
        }
    }

    suspend fun updateNotificationPrefs(prefs: NotificationPrefs) {
        dao.upsertSetting(SettingEntity(KEY_NOTIF_ENABLED, prefs.enabled.toString()))
        dao.upsertSetting(SettingEntity(KEY_NOTIF_HOUR, prefs.hour.toString()))
        dao.upsertSetting(SettingEntity(KEY_NOTIF_MINUTE, prefs.minute.toString()))
    }

    suspend fun getLastSeenStage(): Int =
        dao.getSetting(KEY_LAST_SEEN_STAGE)?.toIntOrNull() ?: 1

    suspend fun setLastSeenStage(stageNumber: Int) {
        dao.upsertSetting(SettingEntity(KEY_LAST_SEEN_STAGE, stageNumber.toString()))
    }

    suspend fun wasNotifPrompted(): Boolean =
        dao.getSetting(KEY_NOTIF_PROMPTED) == "true"

    suspend fun markNotifPrompted() {
        dao.upsertSetting(SettingEntity(KEY_NOTIF_PROMPTED, "true"))
    }

    suspend fun setEquippedAccessory(key: String) {
        dao.upsertSetting(SettingEntity(KEY_EQUIPPED_ACCESSORY, key))
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dao.upsertSetting(SettingEntity(KEY_SOUND_ENABLED, enabled.toString()))
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dao.upsertSetting(SettingEntity(KEY_HAPTICS_ENABLED, enabled.toString()))
    }

    /** Strictly monotonic merge per local date key; returns newly recorded steps for today. */
    suspend fun mergeDailyStepMap(incomingByDate: Map<String, Int>, currentGoal: Int): Int {
        val updates = mutableListOf<DailyStepsEntity>()
        for ((dateKey, incoming) in incomingByDate) {
            val existing = dao.getDailyStepsForDate(dateKey)
            val merged = StepEngine.mergeDailySteps(existing?.steps ?: 0, incoming)
            val goal = existing?.goal?.takeIf { it > 0 } ?: currentGoal
            updates.add(DailyStepsEntity(date = dateKey, steps = merged, goal = goal))
        }
        if (updates.isNotEmpty()) {
            dao.upsertAllDailySteps(updates)
        }
        val today = StepEngine.todayKey()
        return dao.getDailyStepsForDate(today)?.steps ?: 0
    }

    suspend fun syncAchievements(onboardingDone: Boolean): List<String> {
        val entries = dao.getAllDailySteps().map { DailyStepsEntry(it.date, it.steps, it.goal) }
        val lifetime = StepEngine.computeLifetime(entries)
        val earned = Achievements.evaluateEarnedKeys(entries, lifetime, onboardingDone)
        val existingKeys = dao.getAchievements().map { it.key }.toSet()
        val now = Instant.now().toString()
        val newlyUnlocked = mutableListOf<String>()
        for (key in earned) {
            if (key !in existingKeys) {
                dao.insertAchievementIgnore(AchievementEntity(key, now))
                newlyUnlocked.add(key)
            }
        }
        return newlyUnlocked
    }

    suspend fun getAllDailySteps(): List<DailyStepsEntry> =
        dao.getAllDailySteps().map { DailyStepsEntry(it.date, it.steps, it.goal) }

    suspend fun getNotificationPrefs(): NotificationPrefs = NotificationPrefs(
        enabled = (dao.getSetting(KEY_NOTIF_ENABLED) ?: "true") == "true",
        hour = dao.getSetting(KEY_NOTIF_HOUR)?.toIntOrNull() ?: 8,
        minute = dao.getSetting(KEY_NOTIF_MINUTE)?.toIntOrNull() ?: 30
    )

    private fun ProfileEntity.toDomain(): ProfileData = ProfileData(
        petName = petName,
        goal = goal,
        personality = Personality.fromKey(personality),
        walkTime = WalkTime.fromKey(walkTime),
        tone = CheerTone.fromKey(tone),
        motive = WalkMotive.fromKey(motive),
        language = AppLanguage.fromCode(language),
        onboardingDone = onboardingDone == 1,
        createdAt = createdAt
    )

    private fun ProfileData.toEntity(): ProfileEntity = ProfileEntity(
        id = 1,
        petName = petName,
        goal = goal,
        personality = personality.key,
        walkTime = walkTime.key,
        tone = tone.key,
        motive = motive.key,
        language = language.code,
        onboardingDone = if (onboardingDone) 1 else 0,
        createdAt = createdAt.ifEmpty { Instant.now().toString() }
    )
}
