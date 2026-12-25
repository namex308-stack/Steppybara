package com.example.core

enum class AppLanguage(val code: String) {
    EN("en"),
    AR("ar");

    val isRtl: Boolean get() = this == AR

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code?.lowercase()?.startsWith("ar") == true) AR else EN
    }
}

enum class WalkTime(val key: String, val defaultHour: Int, val defaultMinute: Int) {
    MORNING("morning", 8, 30),
    AFTERNOON("afternoon", 14, 0),
    EVENING("evening", 18, 30),
    ANY("any", 12, 0);

    companion object {
        fun fromKey(key: String?): WalkTime =
            entries.firstOrNull { it.key == key } ?: ANY
    }
}

enum class CheerTone(val key: String) {
    GENTLE("gentle"),
    PLAYFUL("playful"),
    ENERGETIC("energetic"),
    QUIET("quiet");

    companion object {
        fun fromKey(key: String?): CheerTone =
            entries.firstOrNull { it.key == key } ?: GENTLE
    }
}

enum class WalkMotive(val key: String) {
    HEALTH("health"),
    MIND("mind"),
    HABIT("habit"),
    FUN("fun");

    companion object {
        fun fromKey(key: String?): WalkMotive =
            entries.firstOrNull { it.key == key } ?: HEALTH
    }
}

enum class Personality(val key: String) {
    CALM("calm"),
    PLAYFUL("playful"),
    BRAVE("brave"),
    SLEEPY("sleepy");

    companion object {
        fun fromKey(key: String?): Personality =
            entries.firstOrNull { it.key == key } ?: CALM
    }
}

enum class CapyPose {
    IDLE_STAND,
    IDLE_BIG,
    WALK,
    RUN_A,
    RUN_B,
    FLEX,
    SLEEP_A,
    SLEEP_B,
    SHY,
    ORANGE,
    CHILL_SIDE,
    LYING_LEAF,
    PORTRAIT
}

enum class MoodState {
    WELCOME,
    ZERO_STEPS,
    ACTIVE_RUN,
    WALKING,
    HALF_GOAL,
    GOAL_REACHED,
    RETURNING,
    NIGHT_REST
}

enum class MotionActivityState {
    STILL,
    WALKING,
    RUNNING
}

data class StageDef(
    val number: Int,
    val minSteps: Long,
    val scale: Float,
    val titleEn: String,
    val titleAr: String
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.AR) titleAr else titleEn
}

data class StageProgress(
    val currentStage: StageDef,
    val nextStage: StageDef?,
    val progressFraction: Float,
    val remainingSteps: Long
)

data class AchievementDef(
    val key: String,
    val titleEn: String,
    val titleAr: String,
    val hintEn: String,
    val hintAr: String,
    val pose: CapyPose
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.AR) titleAr else titleEn
    fun hint(lang: AppLanguage): String = if (lang == AppLanguage.AR) hintAr else hintEn
}

data class DailyStepsEntry(
    val dateKey: String,
    val steps: Int,
    val goal: Int
)

data class ProfileData(
    val petName: String = "Mochi",
    val goal: Int = 6000,
    val personality: Personality = Personality.CALM,
    val walkTime: WalkTime = WalkTime.MORNING,
    val tone: CheerTone = CheerTone.GENTLE,
    val motive: WalkMotive = WalkMotive.HEALTH,
    val language: AppLanguage = AppLanguage.EN,
    val onboardingDone: Boolean = false,
    val createdAt: String = ""
)

data class NotificationPrefs(
    val enabled: Boolean = true,
    val hour: Int = 8,
    val minute: Int = 30
)
