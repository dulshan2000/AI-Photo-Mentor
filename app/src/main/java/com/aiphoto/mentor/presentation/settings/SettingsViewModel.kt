package com.aiphoto.mentor.presentation.settings

import androidx.lifecycle.viewModelScope
import com.aiphoto.mentor.domain.repository.CritiqueRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val critiqueRepository: CritiqueRepository
) : androidx.lifecycle.ViewModel() {

    private val _ngrokUrl = MutableStateFlow("")
    val ngrokUrl: StateFlow<String> = _ngrokUrl.asStateFlow()

    private val _saveStatus = MutableStateFlow<SaveStatus>(SaveStatus.Idle)
    val saveStatus: StateFlow<SaveStatus> = _saveStatus.asStateFlow()

    init {
        viewModelScope.launch {
            _ngrokUrl.value = critiqueRepository.getNgrokUrl()
        }
    }

    fun onUrlChange(newUrl: String) {
        _ngrokUrl.value = newUrl
        _saveStatus.value = SaveStatus.Idle
    }

    fun saveSettings() {
        viewModelScope.launch {
            try {
                val url = _ngrokUrl.value.trim().trimEnd('/')
                
                // Basic URL validation
                if (url.isNotBlank() && !url.startsWith("http")) {
                    _saveStatus.value = SaveStatus.Error("URL must start with http:// or https://")
                    return@launch
                }

                critiqueRepository.setNgrokUrl(url)
                _saveStatus.value = SaveStatus.Saved
            } catch (e: Exception) {
                _saveStatus.value = SaveStatus.Error("Failed to save: ${e.message}")
            }
        }
    }

    fun dismissStatus() {
        _saveStatus.value = SaveStatus.Idle
    }
}

sealed class SaveStatus {
    data object Idle : SaveStatus()
    data object Saved : SaveStatus()
    data class Error(val message: String) : SaveStatus()
}
