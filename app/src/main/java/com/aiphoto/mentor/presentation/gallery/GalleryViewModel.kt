package com.aiphoto.mentor.presentation.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiphoto.mentor.domain.model.PhotoCritique
import com.aiphoto.mentor.domain.repository.GalleryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GalleryScreenState(
    val critiques: List<PhotoCritique> = emptyList(),
    val isLoading: Boolean = false,
    val selectedCritique: PhotoCritique? = null,
    val errorMessage: String? = null
)

sealed class GalleryEvent {
    data class OnCritiqueSelected(val critique: PhotoCritique) : GalleryEvent()
    data class OnDeleteCritique(val id: Long) : GalleryEvent()
    data object OnDismissDetail : GalleryEvent()
    data object OnClearError : GalleryEvent()
}

@HiltViewModel
class GalleryViewModel @Inject constructor(
    private val galleryRepository: GalleryRepository
) : ViewModel() {

    val critiques = galleryRepository.getAllCritiques()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    private val _screenState = MutableStateFlow(GalleryScreenState())
    val screenState: StateFlow<GalleryScreenState> = _screenState.asStateFlow()

    fun onEvent(event: GalleryEvent) {
        when (event) {
            is GalleryEvent.OnCritiqueSelected -> {
                _screenState.value = _screenState.value.copy(
                    selectedCritique = event.critique
                )
            }
            is GalleryEvent.OnDeleteCritique -> {
                deleteCritique(event.id)
            }
            is GalleryEvent.OnDismissDetail -> {
                _screenState.value = _screenState.value.copy(
                    selectedCritique = null
                )
            }
            is GalleryEvent.OnClearError -> {
                _screenState.value = _screenState.value.copy(
                    errorMessage = null
                )
            }
        }
    }

    private fun deleteCritique(id: Long) {
        viewModelScope.launch {
            try {
                galleryRepository.deleteCritiqueById(id)
                // Dismiss the detail dialog after successful deletion
                _screenState.value = _screenState.value.copy(
                    selectedCritique = null
                )
            } catch (e: Exception) {
                _screenState.value = _screenState.value.copy(
                    errorMessage = "Failed to delete: ${e.message}"
                )
            }
        }
    }
}
