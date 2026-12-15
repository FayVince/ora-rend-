package com.fayvince.orarend

import com.fayvince.orarend.domain.GetScheduleStateUseCase
import com.fayvince.orarend.domain.model.ScheduleState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class ScheduleTest {

    private val useCase = GetScheduleStateUseCase()

    @Test
    fun testBeforeSchool() {
        val monday = LocalDate.of(2023, 10, 23) // Monday
        val time = LocalTime.of(7, 15) // Before 7:45

        val state = useCase(time, monday)
        assertTrue(state is ScheduleState.BeforeSchool)
        val beforeSchoolState = state as ScheduleState.BeforeSchool
        assertEquals("Fizika", beforeSchoolState.nextLesson.subject)
    }

    @Test
    fun testInLesson() {
        val monday = LocalDate.of(2023, 10, 23) // Monday
        val time = LocalTime.of(8, 0) // During Period 1

        val state = useCase(time, monday)
        assertTrue(state is ScheduleState.InLesson)
        val inLessonState = state as ScheduleState.InLesson
        assertEquals("Fizika", inLessonState.currentLesson.subject)
        assertEquals(1, inLessonState.currentPeriod.periodNumber)
        assertEquals("Fizika", inLessonState.nextLesson?.subject)
    }

    @Test
    fun testBreakTime() {
        val monday = LocalDate.of(2023, 10, 23) // Monday
        val time = LocalTime.of(8, 35) // Between Period 1 and Period 2

        val state = useCase(time, monday)
        assertTrue(state is ScheduleState.Break)
        val breakState = state as ScheduleState.Break
        assertEquals("Fizika", breakState.nextLesson.subject)
        assertEquals(2, breakState.nextPeriod.periodNumber)
    }

    @Test
    fun testFreePeriod() {
        val tuesday = LocalDate.of(2023, 10, 24) // Tuesday
        val time = LocalTime.of(8, 0) // During Period 1, which is free on Tuesday

        val state = useCase(time, tuesday)
        assertTrue(state is ScheduleState.FreePeriod)
        val freePeriodState = state as ScheduleState.FreePeriod
        assertEquals("Osztályfőnöki", freePeriodState.nextLesson.subject)
        assertEquals(3, freePeriodState.nextPeriod.periodNumber)
    }

    @Test
    fun testAfterSchool() {
        val monday = LocalDate.of(2023, 10, 23) // Monday
        val time = LocalTime.of(16, 0) // After Period 8

        val state = useCase(time, monday)
        assertTrue(state is ScheduleState.AfterSchool)
    }

    @Test
    fun testWeekend() {
        val saturday = LocalDate.of(2023, 10, 28) // Saturday
        val time = LocalTime.of(10, 0)

        val state = useCase(time, saturday)
        assertTrue(state is ScheduleState.Weekend)
    }
}
