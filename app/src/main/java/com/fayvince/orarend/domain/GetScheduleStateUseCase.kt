package com.fayvince.orarend.domain

import com.fayvince.orarend.core.data.TimetableRepository
import com.fayvince.orarend.core.model.Lesson
import com.fayvince.orarend.core.model.TimeSlot
import com.fayvince.orarend.domain.model.ScheduleState
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

class GetScheduleStateUseCase(
    private val repository: TimetableRepository = TimetableRepository()
) {
    private val timeSlots = repository.timeSlots
    private val firstTimeSlot = timeSlots.first()
    private val lastTimeSlot = timeSlots.last()

    operator fun invoke(time: LocalTime, date: LocalDate): ScheduleState {
        val dayOfWeek = date.dayOfWeek

        // 1. Weekend check
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            return ScheduleState.Weekend
        }

        // 2. After School check
        if (!time.isBefore(lastTimeSlot.endTime)) {
            return ScheduleState.AfterSchool
        }

        val currentPeriod = timeSlots.find { it.isInPeriod(time) }
        val nextLesson = getNextLesson(dayOfWeek, time)
        val nextPeriod = nextLesson?.let { getPeriod(it.periodNumber) }

        // 3. Before School check
        if (time.isBefore(firstTimeSlot.startTime)) {
            return if (nextLesson != null && nextPeriod != null) {
                ScheduleState.BeforeSchool(nextLesson, nextPeriod)
            } else {
                ScheduleState.AfterSchool
            }
        }

        // 4. In Lesson or Free Period check
        if (currentPeriod != null) {
            val currentLesson = repository.getLessonForDayAndPeriod(dayOfWeek, currentPeriod.periodNumber)

            return if (currentLesson != null) {
                ScheduleState.InLesson(currentLesson, currentPeriod, nextLesson)
            } else {
                if (nextLesson != null && nextPeriod != null) {
                    ScheduleState.FreePeriod(nextLesson, nextPeriod)
                } else {
                    ScheduleState.AfterSchool
                }
            }
        }

        // 5. Break time check
        val isBreakTime = !time.isBefore(firstTimeSlot.startTime) && time.isBefore(lastTimeSlot.endTime)

        if (isBreakTime) {
            return if (nextLesson != null && nextPeriod != null) {
                ScheduleState.Break(nextLesson, nextPeriod)
            } else {
                ScheduleState.AfterSchool
            }
        }

        return ScheduleState.AfterSchool
    }

    private fun getNextLesson(dayOfWeek: DayOfWeek, currentTime: LocalTime): Lesson? {
        val dayLessons = repository.getLessonsForDay(dayOfWeek)
        return dayLessons.firstOrNull { lesson ->
            val slot = getPeriod(lesson.periodNumber)
            slot != null && slot.startTime.isAfter(currentTime)
        }
    }

    private fun getPeriod(periodNumber: Int): TimeSlot? {
        return timeSlots.find { it.periodNumber == periodNumber }
    }
}
