package com.aiphoto.mentor.presentation.camera.components

import android.content.Context
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.aiphoto.mentor.presentation.camera.CameraEvent
import com.aiphoto.mentor.presentation.camera.CameraViewModel
import com.aiphoto.mentor.ui.theme.GridLineColor
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun CameraPreview(
    viewModel: CameraViewModel,
    onImageCaptured: (String) -> Unit,
    modifier: Modifier = Modifier,
    showGrid: Boolean = true,
    showHorizon: Boolean = false
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        // Camera Preview
        var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }

        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    previewViewRef = this
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Start camera only when previewView is ready
        LaunchedEffect(previewViewRef, lifecycleOwner) {
            previewViewRef?.let { previewView ->
                startCamera(
                    context = context,
                    lifecycleOwner = lifecycleOwner,
                    previewView = previewView,
                    onImageCaptureReady = { capture ->
                        imageCapture = capture
                    }
                )
            }
        }

        // Rule of Thirds Grid Overlay
        if (showGrid) {
            RuleOfThirdsGrid()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    // Handle capture event from ViewModel
    val state by viewModel.state.collectAsState()
    var captureTriggered by remember { mutableStateOf(false) }

    imageCapture?.let { capture ->
        if (state.isCapturing && !captureTriggered) {
            captureTriggered = true
            LaunchedEffect(Unit) {
                captureImage(
                    imageCapture = capture,
                    context = context,
                    executor = cameraExecutor,
                    onImageCaptured = { uri ->
                        viewModel.onEvent(CameraEvent.PhotoCaptured(uri))
                        onImageCaptured(uri)
                    },
                    onError = { error ->
                        Log.e("CameraPreview", "Image capture failed: $error")
                        viewModel.resetCapture()
                    }
                )
            }
        }

        if (!state.isCapturing) {
            captureTriggered = false
        }
    }
}

@Composable
private fun RuleOfThirdsGrid() {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        val width = size.width
        val height = size.height

        // Vertical lines at 1/3 and 2/3
        val x1 = width / 3f
        val x2 = (width / 3f) * 2f

        // Horizontal lines at 1/3 and 2/3
        val y1 = height / 3f
        val y2 = (height / 3f) * 2f

        val lineColor = GridLineColor
        val strokeWidth = 1.5f

        // Draw vertical lines
        drawLine(
            color = lineColor,
            start = Offset(x1, 0f),
            end = Offset(x1, height),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = lineColor,
            start = Offset(x2, 0f),
            end = Offset(x2, height),
            strokeWidth = strokeWidth
        )

        // Draw horizontal lines
        drawLine(
            color = lineColor,
            start = Offset(0f, y1),
            end = Offset(width, y1),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = lineColor,
            start = Offset(0f, y2),
            end = Offset(width, y2),
            strokeWidth = strokeWidth
        )
    }
}

private fun startCamera(
    context: Context,
    lifecycleOwner: LifecycleOwner,
    previewView: PreviewView,
    onImageCaptureReady: (ImageCapture) -> Unit
) {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

    cameraProviderFuture.addListener({
        val cameraProvider = cameraProviderFuture.get()

        val preview = Preview.Builder()
            .build()
            .also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

        val imageCapture = ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()

        onImageCaptureReady(imageCapture)

        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageCapture
            )
        } catch (e: Exception) {
            Log.e("CameraPreview", "Camera binding failed", e)
        }
    }, ContextCompat.getMainExecutor(context))
}

private fun captureImage(
    imageCapture: ImageCapture,
    context: Context,
    executor: ExecutorService,
    onImageCaptured: (String) -> Unit,
    onError: (String) -> Unit
) {
    val photoFile = File(
        context.cacheDir,
        "captured_${System.currentTimeMillis()}.jpg"
    )

    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions,
        executor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                ContextCompat.getMainExecutor(context).execute {
                    onImageCaptured(photoFile.absolutePath)
                }
            }

            override fun onError(exception: ImageCaptureException) {
                ContextCompat.getMainExecutor(context).execute {
                    onError(exception.message ?: "Unknown error")
                }
            }
        }
    )
}
