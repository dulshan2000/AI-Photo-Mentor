package com.aiphoto.mentor.presentation.camera

import android.content.Context
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.aiphoto.mentor.data.local.SettingsDataStore
import com.aiphoto.mentor.presentation.util.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) : BaseViewModel() {

    private val _state = MutableStateFlow(CameraScreenState())
    val state: StateFlow<CameraScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val gridEnabled = settingsDataStore.gridEnabled.first()
            _state.value = _state.value.copy(gridEnabled = gridEnabled)
        }
    }

    fun onEvent(event: CameraEvent) {
        when (event) {
            is CameraEvent.GrantPermission -> {
                _state.value = _state.value.copy(hasCameraPermission = true)
            }
            is CameraEvent.DenyPermission -> {
                _state.value = _state.value.copy(hasCameraPermission = false)
            }
            is CameraEvent.CapturePhoto -> {
                _state.value = _state.value.copy(isCapturing = true)
            }
            is CameraEvent.PhotoCaptured -> {
                _state.value = _state.value.copy(
                    isCapturing = false,
                    capturedImageUri = event.uri
                )
            }
            is CameraEvent.ToggleGrid -> {
                val newValue = !_state.value.gridEnabled
                _state.value = _state.value.copy(gridEnabled = newValue)
                viewModelScope.launch {
                    settingsDataStore.setGridEnabled(newValue)
                }
            }
            is CameraEvent.ToggleFlash -> {
                val nextMode = when (_state.value.flashMode) {
                    FlashMode.OFF -> FlashMode.ON
                    FlashMode.ON -> FlashMode.AUTO
                    FlashMode.AUTO -> FlashMode.OFF
                }
                _state.value = _state.value.copy(flashMode = nextMode)
            }
        }
    }

    fun resetCapture() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isCapturing = false,
                capturedImageUri = null
            )
        }
    }

    /**
     * Copies a content URI to the app's cache directory and returns the file path.
     * Used for importing photos from the gallery.
     */
    suspend fun copyUriToCache(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext null

            val fileName = "imported_${System.currentTimeMillis()}.jpg"
            val outputFile = File(context.cacheDir, fileName)

            FileOutputStream(outputFile).use { outputStream ->
                inputStream.use { input ->
                    input.copyTo(outputStream)
                }
            }

            outputFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
