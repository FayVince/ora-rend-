package com.fayvince.orarend.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fayvince.orarend.domain.GetScheduleStateUseCase
import com.fayvince.orarend.domain.model.ScheduleState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

class ScheduleViewModel(
    private val getScheduleStateUseCase: GetScheduleStateUseCase = GetScheduleStateUseCase()
) : ViewModel() {

    private val _uiState = MutableStateFlow<ScheduleState>(ScheduleState.Loading)
    val uiState: StateFlow<ScheduleState> = _uiState.asStateFlow()

    private val _remainingSeconds = MutableStateFlow(0L)
    val remainingSeconds: StateFlow<Long> = _remainingSeconds.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.Default) {
            while (true) {
                val now = LocalTime.now()
                val date = LocalDate.now()

                // 1. Calculate new structural state
                val newState = getScheduleStateUseCase(now, date)

                // 2. Only emit if the structural state genuinely changes (e.g., InLesson -> Break)
                if (_uiState.value != newState) {
                    _uiState.value = newState
                }

                // 3. Manually calculate the isolated countdown timer seconds
                val newSeconds = when (val s = newState) {
                    is ScheduleState.BeforeSchool -> s.nextPeriod.getSecondsUntilStart(now)
                    is ScheduleState.InLesson -> s.currentPeriod.getRemainingSeconds(now)
                    is ScheduleState.FreePeriod -> s.nextPeriod.getSecondsUntilStart(now)
                    is ScheduleState.Break -> s.nextPeriod.getSecondsUntilStart(now)
                    else -> 0L
                }

                if (_remainingSeconds.value != newSeconds) {
                    _remainingSeconds.value = newSeconds
                }

                delay(1000)
            }
        }
    }

    fun formatRemainingTime(seconds: Long): String {
        val minutes = seconds / 60
        val secs = seconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, secs)
    }
}
