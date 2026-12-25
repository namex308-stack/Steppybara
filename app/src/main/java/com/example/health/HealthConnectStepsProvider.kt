package com.example.health

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.example.core.StepEngine
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period
import java.time.ZoneId
import java.time.temporal.ChronoUnit

class HealthConnectStepsProvider(private val context: Context) : StepsProvider {

    private val readStepsPermission = HealthPermission.getReadPermission(StepsRecord::class)

    override fun getSdkStatus(): HealthSdkStatus {
        return when (HealthConnectClient.getSdkStatus(context, PROVIDER_PACKAGE)) {
            HealthConnectClient.SDK_AVAILABLE -> HealthSdkStatus.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthSdkStatus.UPDATE_REQUIRED
            else -> HealthSdkStatus.UNAVAILABLE
        }
    }

    override fun requiredPermissions(): Set<String> = setOf(readStepsPermission)

    private fun clientOrNull(): HealthConnectClient? =
        if (getSdkStatus() == HealthSdkStatus.AVAILABLE) {
            runCatching { HealthConnectClient.getOrCreate(context) }.getOrNull()
        } else null

    override suspend fun hasReadPermission(): Boolean {
        val client = clientOrNull() ?: return false
        return runCatching {
            val granted = client.permissionController.getGrantedPermissions()
            readStepsPermission in granted
        }.getOrDefault(false)
    }

    override suspend fun readTodaySteps(): Int {
        val client = clientOrNull() ?: return 0
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val start = StepEngine.startOfLocalDay(today, zone)
        val end = Instant.now().let { if (it.isAfter(start)) it else start.plusSeconds(1) }
        return runCatching {
            val response = client.aggregate(
                AggregateRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(start, end)
                )
            )
            (response[StepsRecord.COUNT_TOTAL] ?: 0L).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
        }.getOrDefault(0)
    }

    override suspend fun readLast5MinutesSteps(): Int {
        val client = clientOrNull() ?: return 0
        val now = Instant.now()
        val start = now.minus(5, ChronoUnit.MINUTES)
        return runCatching {
            val response = client.aggregate(
                AggregateRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(start, now)
                )
            )
            (response[StepsRecord.COUNT_TOTAL] ?: 0L).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
        }.getOrDefault(0)
    }

    override suspend fun readLastDaysSteps(days: Int): Map<String, Int> {
        val client = clientOrNull() ?: return emptyMap()
        val safeDays = days.coerceIn(1, 30)
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val startDate = today.minusDays((safeDays - 1).toLong())
        val startLocalDateTime = startDate.atStartOfDay()
        val endLocalDateTime = LocalDateTime.now(zone).let {
            if (it.isAfter(startLocalDateTime)) it else startLocalDateTime.plusMinutes(1)
        }
        return runCatching {
            val grouped = client.aggregateGroupByPeriod(
                AggregateGroupByPeriodRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(startLocalDateTime, endLocalDateTime),
                    timeRangeSlicer = Period.ofDays(1)
                )
            )
            val result = mutableMapOf<String, Int>()
            for (bucket in grouped) {
                val dateKey = StepEngine.toLocalDateKey(bucket.startTime.toLocalDate())
                val steps = (bucket.result[StepsRecord.COUNT_TOTAL] ?: 0L)
                    .coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
                val existing = result[dateKey] ?: 0
                result[dateKey] = StepEngine.mergeDailySteps(existing, steps)
            }
            // Ensure today is also queried with exact Instant range for latest precision
            result[StepEngine.toLocalDateKey(today)] =
                StepEngine.mergeDailySteps(result[StepEngine.toLocalDateKey(today)] ?: 0, readTodaySteps())
            result
        }.getOrDefault(emptyMap())
    }

    companion object {
        const val PROVIDER_PACKAGE = "com.google.android.apps.healthdata"

        fun openPlayStoreForHealthConnect(context: Context) {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = "market://details?id=$PROVIDER_PACKAGE".toUri()
                setPackage("com.android.vending")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val fallback = Intent(Intent.ACTION_VIEW).apply {
                data = "https://play.google.com/store/apps/details?id=$PROVIDER_PACKAGE".toUri()
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
                .onFailure { runCatching { context.startActivity(fallback) } }
        }

        fun openHealthConnectSettings(context: Context) {
            val intent = Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
                .onFailure { openPlayStoreForHealthConnect(context) }
        }
    }
}
