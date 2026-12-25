package com.example.health

enum class HealthSdkStatus {
    AVAILABLE,
    UPDATE_REQUIRED,
    UNAVAILABLE
}

data class HealthSnapshot(
    val sdkStatus: HealthSdkStatus,
    val hasPermission: Boolean,
    val todaySteps: Int,
    val last5MinDelta: Int,
    val dailyStepsMap: Map<String, Int>
)

interface StepsProvider {
    fun getSdkStatus(): HealthSdkStatus
    fun requiredPermissions(): Set<String>
    suspend fun hasReadPermission(): Boolean
    suspend fun readTodaySteps(): Int
    suspend fun readLast5MinutesSteps(): Int
    suspend fun readLastDaysSteps(days: Int): Map<String, Int>
}
