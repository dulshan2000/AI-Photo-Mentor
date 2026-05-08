package com.aiphoto.mentor.presentation.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiphoto.mentor.data.repository.LearnRepository
import com.aiphoto.mentor.domain.model.Lesson
import com.aiphoto.mentor.domain.model.LessonCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LearnScreenState(
    val isLoading: Boolean = true,
    val lessons: List<Lesson> = emptyList(),
    val completedLessonIds: Set<String> = emptySet(),
    val selectedCategory: LessonCategory? = null,
    val overallProgress: Float = 0f
)

sealed class LearnEvent {
    data class SelectCategory(val category: LessonCategory?) : LearnEvent()
    data class MarkLessonComplete(val lessonId: String) : LearnEvent()
    data object Refresh : LearnEvent()
}

@HiltViewModel
class LearnViewModel @Inject constructor(
    private val learnRepository: LearnRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LearnScreenState())
    val state: StateFlow<LearnScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                learnRepository.getAllLessons(),
                learnRepository.getCompletedLessons(),
                learnRepository.getLessonProgress()
            ) { lessons, completed, progress ->
                Triple(lessons, completed, progress)
            }.collect { (lessons, completed, progress) ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    lessons = lessons,
                    completedLessonIds = completed,
                    overallProgress = progress
                )
            }
        }
    }

    fun onEvent(event: LearnEvent) {
        when (event) {
            is LearnEvent.SelectCategory -> {
                _state.value = _state.value.copy(selectedCategory = event.category)
                loadLessons(event.category)
            }
            is LearnEvent.MarkLessonComplete -> {
                viewModelScope.launch {
                    learnRepository.markLessonComplete(event.lessonId)
                }
            }
            is LearnEvent.Refresh -> {
                // Reload data
            }
        }
    }

    private fun loadLessons(category: LessonCategory?) {
        viewModelScope.launch {
            val lessonsFlow = if (category != null) {
                learnRepository.getLessonsByCategory(category)
            } else {
                learnRepository.getAllLessons()
            }

            lessonsFlow.collect { lessons ->
                _state.value = _state.value.copy(lessons = lessons)
            }
        }
    }
}
