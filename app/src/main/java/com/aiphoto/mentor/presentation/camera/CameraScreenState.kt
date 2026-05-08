package com.aiphoto.mentor.presentation.camera

data class CameraScreenState(
    val hasCameraPermission: Boolean = false,
    val isCapturing: Boolean = false,
    val capturedImageUri: String? = null,
    val flashMode: FlashMode = FlashMode.OFF,
    val gridEnabled: Boolean = true,
    val horizonEnabled: Boolean = false
)

enum class FlashMode {
    OFF, ON, AUTO
}

sealed class CameraEvent {
    data object GrantPermission : CameraEvent()
    data object DenyPermission : CameraEvent()
    data object CapturePhoto : CameraEvent()
    data class PhotoCaptured(val uri: String) : CameraEvent()
    data object ToggleGrid : CameraEvent()
    data object ToggleFlash : CameraEvent()
}
