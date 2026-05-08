package com.aiphoto.mentor.presentation.critique

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.aiphoto.mentor.domain.repository.CritiqueRepository
import com.aiphoto.mentor.domain.repository.CritiqueResult
import com.aiphoto.mentor.domain.repository.GalleryRepository
import com.aiphoto.mentor.domain.repository.ProgressRepository
import com.aiphoto.mentor.domain.util.ImageProcessor
import com.aiphoto.mentor.presentation.util.BaseViewModel
import com.aiphoto.mentor.presentation.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CritiqueScreenState(
    val imageUri: String = "",
    val processingStep: ProcessingStep = ProcessingStep.IDLE
)

enum class ProcessingStep {
    IDLE,
    RESIZING,
    UPLOADING,
    ANALYZING,
    COMPLETE
}

sealed class CritiqueEvent {
    data class SubmitPhoto(val imagePath: String) : CritiqueEvent()
    data object Retry : CritiqueEvent()
    data object DismissError : CritiqueEvent()
}

@HiltViewModel
class CritiqueViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val critiqueRepository: CritiqueRepository,
    private val galleryRepository: GalleryRepository,
    private val progressRepository: ProgressRepository
) : BaseViewModel() {

    private val _screenState = MutableStateFlow(CritiqueScreenState())
    val screenState: StateFlow<CritiqueScreenState> = _screenState.asStateFlow()

    private val _critiqueResult = MutableStateFlow<UiState<com.aiphoto.mentor.domain.model.PhotoCritique>>(UiState.Idle)
    val critiqueResult: StateFlow<UiState<com.aiphoto.mentor.domain.model.PhotoCritique>> = _critiqueResult.asStateFlow()

    fun onEvent(event: CritiqueEvent) {
        when (event) {
            is CritiqueEvent.SubmitPhoto -> {
                submitPhoto(event.imagePath)
            }
            is CritiqueEvent.Retry -> {
                retrySubmission()
            }
            is CritiqueEvent.DismissError -> {
                _critiqueResult.value = UiState.Idle
            }
        }
    }

    private fun submitPhoto(imagePath: String) {
        viewModelScope.launch {
            _screenState.value = _screenState.value.copy(
                imageUri = imagePath,
                processingStep = ProcessingStep.RESIZING
            )
            _critiqueResult.value = UiState.Loading

            // Step 1: Resize image
            val resizedImagePath = ImageProcessor.resizeImage(context, imagePath)

            if (resizedImagePath == null) {
                _critiqueResult.value = UiState.Error("Failed to process image")
                _screenState.value = _screenState.value.copy(processingStep = ProcessingStep.IDLE)
                return@launch
            }

            _screenState.value = _screenState.value.copy(processingStep = ProcessingStep.UPLOADING)

            // Step 2: Upload and get critique
            critiqueRepository.submitPhotoForCritique(resizedImagePath)
                .collect { result ->
                    when (result) {
                        is CritiqueResult.Success -> {
                            _screenState.value = _screenState.value.copy(
                                processingStep = ProcessingStep.COMPLETE
                            )
                            _critiqueResult.value = UiState.Success(result.critique)
                            // Save to database for gallery
                            try {
                                galleryRepository.saveCritique(result.critique)
                                // Record progress stats
                                progressRepository.recordCritique(
                                    overallScore = result.critique.overallScore,
                                    compositionScore = result.critique.composition.score,
                                    lightingScore = result.critique.lighting.score,
                                    technicalScore = result.critique.technical.score
                                )
                            } catch (e: Exception) {
                                // Log error but don't fail the operation - critique was successful
                                e.printStackTrace()
                            }
                        }
                        is CritiqueResult.Error -> {
                            _screenState.value = _screenState.value.copy(
                                processingStep = ProcessingStep.IDLE
                            )
                            _critiqueResult.value = UiState.Error(result.message)
                        }
                    }
                }
        }
    }

    private fun retrySubmission() {
        val currentPath = _screenState.value.imageUri
        if (currentPath.isNotBlank()) {
            submitPhoto(currentPath)
        }
    }

    fun reset() {
        _screenState.value = CritiqueScreenState()
        _critiqueResult.value = UiState.Idle
    }
}
