package com.example.core

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max

object StepEngine {
    private val DAY_KEY_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US)

    /** Always compute day keys from local calendar fields (never UTC slice). */
    fun toLocalDateKey(date: LocalDate): String = date.format(DAY_KEY_FORMATTER)

    fun todayKey(zoneId: ZoneId = ZoneId.systemDefault(), now: Instant = Instant.now()): String {
        val localDate = now.atZone(zoneId).toLocalDate()
        return toLocalDateKey(localDate)
    }

    fun parseLocalDateKey(key: String): LocalDate = LocalDate.parse(key, DAY_KEY_FORMATTER)

    /** Start of local day -> instant, safe across DST spring-forward / fall-back transitions. */
    fun startOfLocalDay(date: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Instant =
        date.atStartOfDay(zoneId).toInstant()

    /** Start of next local day -> instant, safe across 23-hour and 25-hour DST days. */
    fun endOfLocalDay(date: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Instant =
        date.plusDays(1).atStartOfDay(zoneId).toInstant()

    /** Monotonic rule: a day's recorded steps never decrease. */
    fun mergeDailySteps(existing: Int, incoming: Int): Int =
        max(0, max(existing, incoming))

    /** Lifetime total strictly sums non-negative daily entries. */
    fun computeLifetime(entries: List<DailyStepsEntry>): Long =
        entries.fold(0L) { acc, entry -> acc + max(0, entry.steps).toLong() }

    /** Count distinct days where steps met or exceeded that day's goal (non-consecutive). */
    fun countGoalDays(entries: List<DailyStepsEntry>): Int =
        entries.count { it.goal > 0 && it.steps >= it.goal }

    /** Best single day step count. */
    fun bestDaySteps(entries: List<DailyStepsEntry>): Int =
        entries.maxOfOrNull { max(0, it.steps) } ?: 0

    /** Total for the last 7 local days ending on [today]. */
    fun weekTotal(entries: List<DailyStepsEntry>, today: LocalDate = LocalDate.now()): Long {
        val byKey = entries.associateBy { it.dateKey }
        var sum = 0L
        for (i in 0 until 7) {
            val key = toLocalDateKey(today.minusDays(i.toLong()))
            sum += max(0, byKey[key]?.steps ?: 0).toLong()
        }
        return sum
    }

    /** Returns last 7 days ordered oldest -> newest, filling quiet empty days with 0. */
    fun lastNDays(
        entries: List<DailyStepsEntry>,
        days: Int,
        fallbackGoal: Int,
        today: LocalDate = LocalDate.now()
    ): List<DailyStepsEntry> {
        val byKey = entries.associateBy { it.dateKey }
        return (days - 1 downTo 0).map { offset ->
            val key = toLocalDateKey(today.minusDays(offset.toLong()))
            byKey[key] ?: DailyStepsEntry(dateKey = key, steps = 0, goal = fallbackGoal)
        }
    }

    /** Detects whether user is returning after at least 3 days of 0 steps before today. */
    fun isReturningAfterPause(entries: List<DailyStepsEntry>, today: LocalDate = LocalDate.now()): Boolean {
        val byKey = entries.associateBy { it.dateKey }
        val hasOlderSteps = entries.any {
            val date = runCatching { parseLocalDateKey(it.dateKey) }.getOrNull() ?: return@any false
            date.isBefore(today.minusDays(3)) && it.steps > 0
        }
        if (!hasOlderSteps) return false
        return (1L..3L).all { offset ->
            val key = toLocalDateKey(today.minusDays(offset))
            (byKey[key]?.steps ?: 0) == 0
        }
    }

    /** Longest consecutive run of days meeting or exceeding that day's goal. */
    fun longestGoalRun(entries: List<DailyStepsEntry>): Int {
        val goalDates = entries
            .filter { it.goal > 0 && it.steps >= it.goal }
            .mapNotNull { runCatching { parseLocalDateKey(it.dateKey) }.getOrNull() }
            .distinct()
            .sorted()
        if (goalDates.isEmpty()) return 0
        var best = 1
        var current = 1
        for (i in 1 until goalDates.size) {
            if (goalDates[i] == goalDates[i - 1].plusDays(1)) {
                current += 1
                if (current > best) best = current
            } else {
                current = 1
            }
        }
        return best
    }

    /**
     * Gentle active goal run ending today — or ending yesterday if today is still in progress
     * so users never feel penalized mid-day.
     */
    fun currentGoalRun(entries: List<DailyStepsEntry>, today: LocalDate = LocalDate.now()): Int {
        val goalKeys = entries
            .filter { it.goal > 0 && it.steps >= it.goal }
            .map { it.dateKey }
            .toSet()
        var cursor = if (toLocalDateKey(today) in goalKeys) {
            today
        } else {
            today.minusDays(1)
        }
        var run = 0
        while (toLocalDateKey(cursor) in goalKeys) {
            run += 1
            cursor = cursor.minusDays(1)
        }
        return run
    }

    /** Always formats with Western digits (0-9) in both English and Arabic. */
    fun formatNumber(value: Long): String {
        val formatter = NumberFormat.getIntegerInstance(Locale.US)
        formatter.isGroupingUsed = true
        return formatter.format(value)
    }

    fun formatNumber(value: Int): String = formatNumber(value.toLong())
}
