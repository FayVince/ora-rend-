package com.fayvince.orarend.domain.model

import com.fayvince.orarend.core.model.Lesson
import com.fayvince.orarend.core.model.TimeSlot

/**
 * Pure structural state of the application.
 * Time counters (seconds) are intentionally excluded so that
 * the structural UI does not recompose every single second.
 */
sealed interface ScheduleState {
    data object Loading : ScheduleState
    data object Weekend : ScheduleState
    data object AfterSchool : ScheduleState

    data class BeforeSchool(
        val nextLesson: Lesson,
        val nextPeriod: TimeSlot
    ) : ScheduleState

    data class InLesson(
        val currentLesson: Lesson,
        val currentPeriod: TimeSlot,
        val nextLesson: Lesson?
    ) : ScheduleState

    data class FreePeriod(
        val nextLesson: Lesson,
        val nextPeriod: TimeSlot
    ) : ScheduleState

    data class Break(
        val nextLesson: Lesson,
        val nextPeriod: TimeSlot
    ) : ScheduleState
}
