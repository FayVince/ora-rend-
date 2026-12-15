package com.fayvince.orarend.core.model

import java.time.LocalTime

data class TimeSlot(
    val periodNumber: Int,
    val startTime: LocalTime,
    val endTime: LocalTime
) {
    // Pure logic: no recomposition leaks
    private val startSeconds = startTime.toSecondOfDay()
    private val endSeconds = endTime.toSecondOfDay()

    fun isInPeriod(time: LocalTime): Boolean = !time.isBefore(startTime) && time.isBefore(endTime)

    fun getRemainingSeconds(currentTime: LocalTime): Long {
        if (currentTime.isBefore(startTime)) return 0L
        return maxOf(0, endSeconds - currentTime.toSecondOfDay()).toLong()
    }

    fun getSecondsUntilStart(currentTime: LocalTime): Long {
        if (!currentTime.isBefore(startTime)) return 0L
        return maxOf(0, startSeconds - currentTime.toSecondOfDay()).toLong()
    }
}
