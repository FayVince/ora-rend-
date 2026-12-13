package com.fayvince.orarend.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fayvince.orarend.model.Lesson
import com.fayvince.orarend.model.Schedule
import com.fayvince.orarend.model.TimeSlot
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

data class ScheduleState(
    val currentTime: LocalTime = LocalTime.now(),
    val currentDay: DayOfWeek = LocalDate.now().dayOfWeek,
    val currentLesson: Lesson? = null,
    val currentPeriod: TimeSlot? = null,
    val nextLesson: Lesson? = null,
    val nextPeriod: TimeSlot? = null,
    val remainingSeconds: Long = 0,
    val isBreak: Boolean = false,
    val isBeforeSchool: Boolean = false,
    val isFreePeriod: Boolean = false,
    val isWeekend: Boolean = false,
    val isSchoolDay: Boolean = true
)

class ScheduleViewModel : ViewModel() {
    private val _state = MutableStateFlow(ScheduleState())
    val state: StateFlow<ScheduleState> = _state.asStateFlow()
    
    // Cache last day to avoid unnecessary updates
    private var lastDay: DayOfWeek? = null
    
    init {
        startTimeUpdate()
    }
    
    private fun startTimeUpdate() {
        viewModelScope.launch {
            while (true) {
                updateState()
                delay(1000) // Update every second
            }
        }
    }
    
    private fun updateState() {
        val now = LocalTime.now()
        val today = LocalDate.now().dayOfWeek
        
        // Check if weekend - cache this check since it only changes daily
        val isWeekend = today == DayOfWeek.SATURDAY || today == DayOfWeek.SUNDAY
        
        if (isWeekend) {
            if (lastDay != today) {
                _state.value = ScheduleState(
                    currentTime = now,
                    currentDay = today,
                    isWeekend = true,
                    isSchoolDay = false
                )
                lastDay = today
            } else {
                _state.value = _state.value.copy(currentTime = now)
            }
            return
        }
        
        val isBeforeSchool = Schedule.isBeforeSchool(now)
        val currentPeriod = Schedule.getCurrentPeriod(now)
        val isBreak = Schedule.isBreakTime(now)
        val isAfterSchool = Schedule.isAfterSchool(now)
        
        val currentLesson = if (currentPeriod != null) {
            Schedule.getLessonForDayAndPeriod(today, currentPeriod.periodNumber)
        } else null
        
        val nextLesson = Schedule.getNextLessonForDay(today, now)
        val nextPeriod = nextLesson?.let { Schedule.getTimeSlotForPeriod(it.periodNumber) }
        
        val isFreePeriod = currentPeriod != null && currentLesson == null && nextLesson != null
        
        val remainingSeconds = when {
            currentLesson != null && currentPeriod != null -> {
                currentPeriod.getRemainingSeconds(now)
            }
            isBeforeSchool && nextPeriod != null -> {
                nextPeriod.getSecondsUntilStart(now)
            }
            isBreak && nextPeriod != null -> {
                nextPeriod.getSecondsUntilStart(now)
            }
            isFreePeriod && nextPeriod != null -> {
                nextPeriod.getSecondsUntilStart(now)
            }
            else -> 0L
        }
        
        val isSchoolDay = !isAfterSchool && (currentLesson != null || nextLesson != null)
        
        _state.value = ScheduleState(
            currentTime = now,
            currentDay = today,
            currentLesson = currentLesson,
            currentPeriod = currentPeriod,
            nextLesson = nextLesson,
            nextPeriod = nextPeriod,
            remainingSeconds = remainingSeconds,
            isBreak = isBreak,
            isBeforeSchool = isBeforeSchool,
            isFreePeriod = isFreePeriod,
            isWeekend = false,
            isSchoolDay = isSchoolDay
        )
        
        lastDay = today
    }
    
    fun formatRemainingTime(seconds: Long): String = formatRemainingTimeStatic(seconds)

    companion object {
        fun formatRemainingTimeStatic(seconds: Long): String {
            val minutes = seconds / 60
            val secs = seconds % 60
            return String.format(Locale.getDefault(), "%02d:%02d", minutes, secs)
        }
    }
}
