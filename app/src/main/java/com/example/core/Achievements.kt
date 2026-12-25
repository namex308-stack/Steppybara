package com.example.core

object Achievements {
    val ALL: List<AchievementDef> = listOf(
        AchievementDef(
            key = "named_pet",
            titleEn = "Best Friends",
            titleAr = "أصدقاء للأبد",
            hintEn = "Give your capybara a name",
            hintAr = "اختر اسماً لصديقك الكابيبارا",
            pose = CapyPose.SHY
        ),
        AchievementDef(
            key = "first_1k",
            titleEn = "First 1,000 Steps",
            titleAr = "أول 1,000 خطوة",
            hintEn = "Walk 1,000 total steps",
            hintAr = "امشِ 1,000 خطوة إجمالاً",
            pose = CapyPose.WALK
        ),
        AchievementDef(
            key = "first_goal",
            titleEn = "Goal Reached",
            titleAr = "تحقيق أول هدف",
            hintEn = "Finish your daily goal once",
            hintAr = "أكمل هدفك اليومي مرة واحدة",
            pose = CapyPose.FLEX
        ),
        AchievementDef(
            key = "ten_k_day",
            titleEn = "Big Day Out",
            titleAr = "يوم نشيط كبير",
            hintEn = "Reach 10,000 steps in a day",
            hintAr = "احصل على 10,000 خطوة في يوم",
            pose = CapyPose.RUN_A
        ),
        AchievementDef(
            key = "seven_goal_days",
            titleEn = "7 Happy Days",
            titleAr = "7 أيام سعيدة",
            hintEn = "Reach your goal on 7 days total",
            hintAr = "أكمل هدفك في 7 أيام إجمالاً",
            pose = CapyPose.ORANGE
        ),
        AchievementDef(
            key = "lifetime_100k",
            titleEn = "100K Club",
            titleAr = "نادي 100 ألف",
            hintEn = "Walk 100,000 lifetime steps",
            hintAr = "اجمع 100,000 خطوة إجمالاً",
            pose = CapyPose.IDLE_BIG
        ),
        AchievementDef(
            key = "stage_2",
            titleEn = "Curious Walker",
            titleAr = "ماشٍ فضولي",
            hintEn = "Reach Stage 2 (25,000 steps)",
            hintAr = "وصل للمرحلة 2 (25,000 خطوة)",
            pose = CapyPose.WALK
        ),
        AchievementDef(
            key = "stage_3",
            titleEn = "Park Stroller",
            titleAr = "متنزّه",
            hintEn = "Reach Stage 3 (100,000 steps)",
            hintAr = "وصل للمرحلة 3 (100,000 خطوة)",
            pose = CapyPose.CHILL_SIDE
        ),
        AchievementDef(
            key = "stage_4",
            titleEn = "Happy Trotter",
            titleAr = "خطّاء مرِح",
            hintEn = "Reach Stage 4 (250,000 steps)",
            hintAr = "وصل للمرحلة 4 (250,000 خطوة)",
            pose = CapyPose.RUN_B
        ),
        AchievementDef(
            key = "stage_5",
            titleEn = "Trail Hiker",
            titleAr = "متجوّل الدروب",
            hintEn = "Reach Stage 5 (500,000 steps)",
            hintAr = "وصل للمرحلة 5 (500,000 خطوة)",
            pose = CapyPose.IDLE_BIG
        ),
        AchievementDef(
            key = "stage_6",
            titleEn = "Strong Strider",
            titleAr = "ماشٍ قوي",
            hintEn = "Reach Stage 6 (1,000,000 steps)",
            hintAr = "وصل للمرحلة 6 (1,000,000 خطوة)",
            pose = CapyPose.FLEX
        ),
        AchievementDef(
            key = "stage_7",
            titleEn = "Trailblazer",
            titleAr = "رائد الدروب",
            hintEn = "Reach Stage 7 (2,000,000 steps)",
            hintAr = "وصل للمرحلة 7 (2,000,000 خطوة)",
            pose = CapyPose.PORTRAIT
        ),
        AchievementDef(
            key = "stage_8",
            titleEn = "Legend of the Path",
            titleAr = "أسطورة الدروب",
            hintEn = "Reach Stage 8 (5,000,000 steps)",
            hintAr = "وصل للمرحلة 8 (5,000,000 خطوة)",
            pose = CapyPose.PORTRAIT
        )
    )

    fun evaluateEarnedKeys(
        entries: List<DailyStepsEntry>,
        lifetimeSteps: Long,
        onboardingDone: Boolean
    ): Set<String> {
        val earned = mutableSetOf<String>()
        if (onboardingDone) earned.add("named_pet")
        if (lifetimeSteps >= 1_000L) earned.add("first_1k")
        val goalDays = StepEngine.countGoalDays(entries)
        if (goalDays >= 1) earned.add("first_goal")
        if (goalDays >= 7) earned.add("seven_goal_days")
        if (StepEngine.bestDaySteps(entries) >= 10_000) earned.add("ten_k_day")
        if (lifetimeSteps >= 100_000L) earned.add("lifetime_100k")
        val stage = Stages.computeStage(lifetimeSteps).number
        for (s in 2..8) {
            if (stage >= s) earned.add("stage_$s")
        }
        return earned
    }
}
