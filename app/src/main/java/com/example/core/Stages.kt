package com.example.core

object Stages {
    val ALL: List<StageDef> = listOf(
        StageDef(1, 0L, 0.85f, "Little Pebble", "حصاة صغيرة"),
        StageDef(2, 25_000L, 0.90f, "Curious Walker", "ماشٍ فضولي"),
        StageDef(3, 100_000L, 0.95f, "Park Stroller", "متنزّه"),
        StageDef(4, 250_000L, 1.00f, "Happy Trotter", "خطّاء مرِح"),
        StageDef(5, 500_000L, 1.04f, "Trail Hiker", "متجوّل الدروب"),
        StageDef(6, 1_000_000L, 1.08f, "Strong Strider", "ماشٍ قوي"),
        StageDef(7, 2_000_000L, 1.12f, "Trailblazer", "رائد الدروب"),
        StageDef(8, 5_000_000L, 1.15f, "Legend of the Path", "أسطورة الدروب")
    )

    fun computeStage(lifetimeSteps: Long): StageDef {
        val safe = lifetimeSteps.coerceAtLeast(0L)
        return ALL.lastOrNull { safe >= it.minSteps } ?: ALL.first()
    }

    fun progressToNextStage(lifetimeSteps: Long): StageProgress {
        val safe = lifetimeSteps.coerceAtLeast(0L)
        val current = computeStage(safe)
        val currentIdx = ALL.indexOfFirst { it.number == current.number }.coerceAtLeast(0)
        val next = ALL.getOrNull(currentIdx + 1)
        if (next == null) {
            return StageProgress(
                currentStage = current,
                nextStage = null,
                progressFraction = 1f,
                remainingSteps = 0L
            )
        }
        val span = (next.minSteps - current.minSteps).coerceAtLeast(1L)
        val gained = (safe - current.minSteps).coerceIn(0L, span)
        return StageProgress(
            currentStage = current,
            nextStage = next,
            progressFraction = gained.toFloat() / span.toFloat(),
            remainingSteps = (next.minSteps - safe).coerceAtLeast(0L)
        )
    }
}
