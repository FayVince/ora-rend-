package com.fayvince.orarend.core.model

import java.time.DayOfWeek

data class Lesson(
    val subject: String,
    val room: String,
    val dayOfWeek: DayOfWeek,
    val periodNumber: Int
)
