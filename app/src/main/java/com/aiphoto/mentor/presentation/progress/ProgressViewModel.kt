package com.aiphoto.mentor.presentation.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiphoto.mentor.domain.model.DailyStats
import com.aiphoto.mentor.domain.model.OverallStats
import com.aiphoto.mentor.domain.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProgressScreenState(
    val isLoading: Boolean = true,
    val scoreHistory: List<DailyStats> = emptyList(),
    val overallStats: OverallStats? = null,
    val selectedTimeRange: TimeRange = TimeRange.LAST_30_DAYS
)

enum class TimeRange {
    LAST_7_DAYS,
    LAST_30_DAYS,
    ALL_TIME
}

sealed class ProgressEvent {
    data class SelectTimeRange(val range: TimeRange) : ProgressEvent()
    data object Refresh : ProgressEvent()
}

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProgressScreenState())
    val state: StateFlow<ProgressScreenState> = _state.asStateFlow()

    private val _scoreHistory = MutableStateFlow<List<DailyStats>>(emptyList())
    private val _overallStats = MutableStateFlow<OverallStats?>(null)

    init {
        viewModelScope.launch {
            combine(
                _scoreHistory,
                _overallStats
            ) { history, stats ->
                ProgressScreenState(
                    isLoading = false,
                    scoreHistory = history,
                    overallStats = stats
                )
            }.collect { state ->
                _state.value = state
            }
        }

        loadData()
    }

    fun onEvent(event: ProgressEvent) {
        when (event) {
            is ProgressEvent.SelectTimeRange -> {
                _state.value = _state.value.copy(selectedTimeRange = event.range)
                viewModelScope.launch {
                    loadScoreHistoryData(event.range)
                }
            }
            is ProgressEvent.Refresh -> {
                loadData()
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            loadScoreHistoryData(_state.value.selectedTimeRange)

            progressRepository.getOverallStats().collect { stats ->
                _overallStats.value = stats
            }
        }
    }

    private suspend fun loadScoreHistoryData(range: TimeRange) {
        val days = when (range) {
            TimeRange.LAST_7_DAYS -> 7
            TimeRange.LAST_30_DAYS -> 30
            TimeRange.ALL_TIME -> 365 // Show up to a year
        }

        progressRepository.getScoreHistory(days).collect { history ->
            _scoreHistory.value = history
        }
    }
}
