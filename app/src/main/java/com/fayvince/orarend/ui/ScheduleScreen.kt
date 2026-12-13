package com.fayvince.orarend.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Card
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import com.fayvince.orarend.model.Lesson
import com.fayvince.orarend.model.TimeSlot
import com.fayvince.orarend.viewmodel.ScheduleState
import com.fayvince.orarend.viewmodel.ScheduleViewModel
import java.time.DayOfWeek
import java.time.LocalTime
import java.util.Locale

@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    ScheduleContent(
        state = state,
        formatRemainingTime = viewModel::formatRemainingTime
    )
}

@Composable
fun ScheduleContent(
    state: ScheduleState,
    formatRemainingTime: (Long) -> String
) {
    val listState = rememberScalingLazyListState()

    Scaffold(
        timeText = {
            TimeText()
        }
    ) {
        ScalingLazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
            state = listState,
            contentPadding = PaddingValues(
                top = 32.dp,
                start = 10.dp,
                end = 10.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when {
                state.isWeekend -> {
                    item {
                        Text(
                            text = "Hétvége",
                            style = MaterialTheme.typography.title2,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colors.primary
                        )
                    }
                    item {
                        Text(
                            text = "🎉",
                            style = MaterialTheme.typography.display1,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                state.isBeforeSchool && state.nextLesson != null -> {
                    item {
                        Text(
                            text = "Tanítás előtt",
                            style = MaterialTheme.typography.title2,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colors.primary
                        )
                    }

                    item {
                        Text(
                            text = "🌅",
                            style = MaterialTheme.typography.display1,
                            textAlign = TextAlign.Center
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Első óra",
                            style = MaterialTheme.typography.caption1,
                            color = Color.Gray
                        )
                    }

                    item {
                        LessonCard(
                            lesson = state.nextLesson,
                            period = state.nextPeriod
                        )
                    }

                    if (state.remainingSeconds > 0) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Kezdésig",
                                style = MaterialTheme.typography.caption1,
                                color = Color.Gray
                            )
                        }

                        item {
                            Text(
                                text = formatRemainingTime(state.remainingSeconds),
                                style = MaterialTheme.typography.display1,
                                color = MaterialTheme.colors.primary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                
                state.currentLesson != null && state.currentPeriod != null -> {
                    // Current lesson is in progress
                    item {
                        Text(
                            text = "Jelenlegi óra",
                            style = MaterialTheme.typography.caption1,
                            color = Color.Gray
                        )
                    }
                    
                    item {
                        Text(
                            text = state.currentLesson.subject,
                            style = MaterialTheme.typography.title1,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            onClick = {}
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Terem: ${state.currentLesson.room}",
                                    style = MaterialTheme.typography.body2,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Hátra",
                            style = MaterialTheme.typography.caption1,
                            color = Color.Gray
                        )
                    }
                    
                    item {
                        Text(
                            text = formatRemainingTime(state.remainingSeconds),
                            style = MaterialTheme.typography.display1,
                            color = MaterialTheme.colors.primary,
                            textAlign = TextAlign.Center
                        )
                    }
                    
                    // Show next lesson if available
                    if (state.nextLesson != null) {
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Következő",
                                style = MaterialTheme.typography.caption1,
                                color = Color.Gray
                            )
                        }
                        
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp),
                                onClick = {}
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = state.nextLesson.subject,
                                        style = MaterialTheme.typography.body1,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = state.nextLesson.room,
                                        style = MaterialTheme.typography.caption2,
                                        textAlign = TextAlign.Center,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }

                state.isFreePeriod && state.nextLesson != null -> {
                    item {
                        Text(
                            text = "Lyukas óra",
                            style = MaterialTheme.typography.title2,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colors.primary
                        )
                    }

                    item {
                        Text(
                            text = "☕",
                            style = MaterialTheme.typography.display1,
                            textAlign = TextAlign.Center
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Következő óra",
                            style = MaterialTheme.typography.caption1,
                            color = Color.Gray
                        )
                    }

                    item {
                        LessonCard(
                            lesson = state.nextLesson,
                            period = state.nextPeriod
                        )
                    }

                    if (state.remainingSeconds > 0) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Kezdésig",
                                style = MaterialTheme.typography.caption1,
                                color = Color.Gray
                            )
                        }

                        item {
                            Text(
                                text = formatRemainingTime(state.remainingSeconds),
                                style = MaterialTheme.typography.display1,
                                color = MaterialTheme.colors.primary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                
                state.isBreak && state.nextLesson != null -> {
                    // Break time
                    item {
                        Text(
                            text = "Szünet",
                            style = MaterialTheme.typography.title2,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colors.primary
                        )
                    }
                    
                    item {
                        Text(
                            text = "☕",
                            style = MaterialTheme.typography.display1,
                            textAlign = TextAlign.Center
                        )
                    }
                    
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Következő óra",
                            style = MaterialTheme.typography.caption1,
                            color = Color.Gray
                        )
                    }
                    
                    item {
                        LessonCard(
                            lesson = state.nextLesson,
                            period = state.nextPeriod
                        )
                    }

                    if (state.remainingSeconds > 0) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Kezdésig",
                                style = MaterialTheme.typography.caption1,
                                color = Color.Gray
                            )
                        }

                        item {
                            Text(
                                text = formatRemainingTime(state.remainingSeconds),
                                style = MaterialTheme.typography.display1,
                                color = MaterialTheme.colors.primary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                
                else -> {
                    // No more lessons today or weekend
                    item {
                        Text(
                            text = "Nincs több óra",
                            style = MaterialTheme.typography.title2,
                            textAlign = TextAlign.Center
                        )
                    }
                    
                    item {
                        Text(
                            text = "🏠",
                            style = MaterialTheme.typography.display1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonCard(
    lesson: Lesson,
    period: TimeSlot?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        onClick = {}
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = lesson.subject,
                style = MaterialTheme.typography.title3,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Terem: ${lesson.room}",
                style = MaterialTheme.typography.body2,
                textAlign = TextAlign.Center
            )
            if (period != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${period.periodNumber}. óra (${period.startTime} - ${period.endTime})",
                    style = MaterialTheme.typography.caption2,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun dummyFormatTime(seconds: Long): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, secs)
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true, name = "Current Lesson")
@Composable
fun ScheduleContentPreview_CurrentLesson() {
    MaterialTheme {
        ScheduleContent(
            state = ScheduleState(
                currentLesson = Lesson("Fizika", "Jedlik", DayOfWeek.MONDAY, 1),
                currentPeriod = TimeSlot(1, LocalTime.of(7, 45), LocalTime.of(8, 30)),
                nextLesson = Lesson("Fizika", "Jedlik", DayOfWeek.MONDAY, 2),
                nextPeriod = TimeSlot(2, LocalTime.of(8, 45), LocalTime.of(9, 30)),
                remainingSeconds = 1250,
                isSchoolDay = true
            ),
            formatRemainingTime = ::dummyFormatTime
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true, name = "Break Time")
@Composable
fun ScheduleContentPreview_Break() {
    MaterialTheme {
        ScheduleContent(
            state = ScheduleState(
                isBreak = true,
                nextLesson = Lesson("Német", "11.A", DayOfWeek.MONDAY, 3),
                nextPeriod = TimeSlot(3, LocalTime.of(9, 45), LocalTime.of(10, 30)),
                remainingSeconds = 450,
                isSchoolDay = true
            ),
            formatRemainingTime = ::dummyFormatTime
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true, name = "Before School")
@Composable
fun ScheduleContentPreview_BeforeSchool() {
    MaterialTheme {
        ScheduleContent(
            state = ScheduleState(
                isBeforeSchool = true,
                nextLesson = Lesson("Fizika", "Jedlik", DayOfWeek.MONDAY, 1),
                nextPeriod = TimeSlot(1, LocalTime.of(7, 45), LocalTime.of(8, 30)),
                remainingSeconds = 1800,
                isSchoolDay = true
            ),
            formatRemainingTime = ::dummyFormatTime
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true, name = "Free Period")
@Composable
fun ScheduleContentPreview_FreePeriod() {
    MaterialTheme {
        ScheduleContent(
            state = ScheduleState(
                isFreePeriod = true,
                currentPeriod = TimeSlot(1, LocalTime.of(7, 45), LocalTime.of(8, 30)),
                nextLesson = Lesson("Osztályfőnöki", "11.A", DayOfWeek.TUESDAY, 3),
                nextPeriod = TimeSlot(3, LocalTime.of(9, 45), LocalTime.of(10, 30)),
                remainingSeconds = 3600,
                isSchoolDay = true
            ),
            formatRemainingTime = ::dummyFormatTime
        )
    }
}
