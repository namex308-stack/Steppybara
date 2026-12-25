package com.example.core

object PoseResolver {
    /**
     * Exact pose priority order:
     * 1. stepsToday >= goal -> FLEX
     * 2. stepsDeltaLast5Min > 40 -> RUN_A / RUN_B (alternating frame)
     * 3. stepsToday >= goal * 0.4 -> WALK
     * 4. stepsToday == 0 -> SLEEP_A
     * 5. hourOfDay >= 22 || hourOfDay < 6 -> LYING_LEAF
     * 6. personality idle: calm->IDLE_STAND, playful->SHY, brave->IDLE_BIG, sleepy->SLEEP_B
     */
    fun resolvePose(
        stepsToday: Int,
        goal: Int,
        stepsDeltaLast5Min: Int,
        hourOfDay: Int,
        personality: Personality,
        runFrameA: Boolean = true
    ): CapyPose {
        val safeGoal = goal.coerceAtLeast(1)
        return when {
            stepsToday >= safeGoal -> CapyPose.FLEX
            stepsDeltaLast5Min > 40 -> if (runFrameA) CapyPose.RUN_A else CapyPose.RUN_B
            stepsToday >= (safeGoal * 0.4).toInt() -> CapyPose.WALK
            stepsToday <= 0 -> CapyPose.SLEEP_A
            hourOfDay >= 22 || hourOfDay < 6 -> CapyPose.LYING_LEAF
            else -> when (personality) {
                Personality.CALM -> CapyPose.IDLE_STAND
                Personality.PLAYFUL -> CapyPose.SHY
                Personality.BRAVE -> CapyPose.IDLE_BIG
                Personality.SLEEPY -> CapyPose.SLEEP_B
            }
        }
    }

    fun resolveSynchronizedPose(
        motionActivity: MotionActivityState,
        runFrameA: Boolean = true
    ): CapyPose = when (motionActivity) {
        MotionActivityState.RUNNING -> if (runFrameA) CapyPose.RUN_A else CapyPose.RUN_B
        MotionActivityState.WALKING -> CapyPose.WALK
        MotionActivityState.STILL -> CapyPose.IDLE_STAND
    }

    fun resolveMood(
        stepsToday: Int,
        goal: Int,
        stepsDeltaLast5Min: Int,
        hourOfDay: Int,
        isReturning: Boolean
    ): MoodState {
        val safeGoal = goal.coerceAtLeast(1)
        return when {
            stepsToday >= safeGoal -> MoodState.GOAL_REACHED
            stepsDeltaLast5Min > 40 -> MoodState.ACTIVE_RUN
            stepsToday >= safeGoal / 2 -> MoodState.HALF_GOAL
            stepsToday > 0 && (hourOfDay >= 22 || hourOfDay < 6) -> MoodState.NIGHT_REST
            stepsToday > 0 -> MoodState.WALKING
            isReturning -> MoodState.RETURNING
            else -> MoodState.ZERO_STEPS
        }
    }

    fun isActivelyZooming(stepsToday: Int, goal: Int, stepsDeltaLast5Min: Int): Boolean =
        stepsToday < goal.coerceAtLeast(1) && stepsDeltaLast5Min > 40
}
