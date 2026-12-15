package com.fayvince.orarend.presentation.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyListScope
import androidx.wear.compose.material.Card
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.fayvince.orarend.core.model.Lesson
import com.fayvince.orarend.core.model.TimeSlot
import com.fayvince.orarend.domain.model.ScheduleState
import com.fayvince.orarend.presentation.ScheduleViewModel
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.compose.layout.ScalingLazyColumn
import com.google.android.horologist.compose.layout.ScalingLazyColumnState
import com.google.android.horologist.compose.layout.ScreenScaffold
import com.google.android.horologist.compose.layout.rememberColumnState
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalHorologistApi::class)
@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val columnState = rememberColumnState()

    // Horologist's ScreenScaffold automatically handles TimeText and position indicators.
    ScreenScaffold(scrollState = columnState) {
        ScheduleContent(
            state = state,
            remainingTimeFlow = viewModel.remainingSeconds,
            formatRemainingTime = viewModel::formatRemainingTime,
            columnState = columnState
        )
    }
}

@OptIn(ExperimentalHorologistApi::class)
@Composable
fun ScheduleContent(
    state: ScheduleState,
    remainingTimeFlow: StateFlow<Long>,
    formatRemainingTime: (Long) -> String,
    columnState: ScalingLazyColumnState
) {
    // Horologist's ScalingLazyColumn automatically wires rotary scrolling and focus requesters
    // under the hood. No manual modifiers needed. This guarantees native 60fps performance.
    ScalingLazyColumn(
        columnState = columnState
    ) {
        when (state) {
            is ScheduleState.Loading -> {
                item { CircularProgressIndicator() }
            }
            is ScheduleState.Weekend -> {
                stateHeader("Hétvége", "🎉")
            }
            is ScheduleState.AfterSchool -> {
                stateHeader("Nincs több óra", "🏠")
            }
            is ScheduleState.BeforeSchool -> {
                stateHeader("Tanítás előtt", "🌅", "Első óra")
                item(key = "before_school_card") {
                    LessonCard(lesson = state.nextLesson, period = state.nextPeriod)
                }
                remainingTimeSection(remainingTimeFlow, formatRemainingTime)
            }
            is ScheduleState.InLesson -> {
                stateHeader("Jelenlegi óra", "📚", null)

                item(key = "current_lesson_title") {
                    Text(
                        text = state.currentLesson.subject,
                        style = MaterialTheme.typography.title1,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                item(key = "current_lesson_card") {
                    LessonRoomCard(room = state.currentLesson.room)
                }

                remainingTimeSection(remainingTimeFlow, formatRemainingTime, label = "Hátra")

                if (state.nextLesson != null) {
                    item(key = "current_lesson_next_label") {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Következő",
                            style = MaterialTheme.typography.caption1,
                            color = Color.Gray
                        )
                    }
                    item(key = "current_lesson_next_card") {
                        NextLessonCard(lesson = state.nextLesson)
                    }
                }
            }
            is ScheduleState.FreePeriod -> {
                stateHeader("Lyukas óra", "☕", "Következő óra")
                item(key = "free_period_card") {
                    LessonCard(lesson = state.nextLesson, period = state.nextPeriod)
                }
                remainingTimeSection(remainingTimeFlow, formatRemainingTime)
            }
            is ScheduleState.Break -> {
                stateHeader("Szünet", "☕", "Következő óra")
                item(key = "break_card") {
                    LessonCard(lesson = state.nextLesson, period = state.nextPeriod)
                }
                remainingTimeSection(remainingTimeFlow, formatRemainingTime)
            }
        }
    }
}

private fun ScalingLazyListScope.stateHeader(title: String, emoji: String, subtitle: String? = null) {
    item(key = "${title}_header") {
        Text(
            text = title,
            style = MaterialTheme.typography.title2,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colors.primary
        )
    }
    if (emoji != "📚") {
        item(key = "${title}_emoji") {
            Text(
                text = emoji,
                style = MaterialTheme.typography.display1,
                textAlign = TextAlign.Center
            )
        }
    }
    if (subtitle != null) {
        item(key = "${title}_subtitle") {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.caption1,
                color = Color.Gray
            )
        }
    }
}

private fun ScalingLazyListScope.remainingTimeSection(
    remainingTimeFlow: StateFlow<Long>,
    formatRemainingTime: (Long) -> String,
    label: String = "Kezdésig"
) {
    item(key = "${label}_remaining_label") {
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.caption1,
            color = Color.Gray
        )
    }
    item(key = "${label}_remaining_time") {
        // Isolated recomposition: Only this Text updates every second.
        val remainingSeconds by remainingTimeFlow.collectAsStateWithLifecycle()
        if (remainingSeconds > 0) {
            Text(
                text = formatRemainingTime(remainingSeconds),
                style = MaterialTheme.typography.display1,
                color = MaterialTheme.colors.primary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LessonRoomCard(room: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        onClick = {}
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Terem: $room",
                style = MaterialTheme.typography.body2,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NextLessonCard(lesson: Lesson) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        onClick = {}
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = lesson.subject,
                style = MaterialTheme.typography.body1,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = lesson.room,
                style = MaterialTheme.typography.caption2,
                textAlign = TextAlign.Center,
                color = Color.Gray
            )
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
