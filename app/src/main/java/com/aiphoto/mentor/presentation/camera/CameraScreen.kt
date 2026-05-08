package com.aiphoto.mentor.presentation.camera

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.view.HapticFeedbackConstants
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Grid4x4
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Camera
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Grid4x4
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.aiphoto.mentor.presentation.camera.components.CameraPreview
import com.aiphoto.mentor.presentation.util.glassmorphismButton
import com.aiphoto.mentor.ui.theme.BackgroundPrimary
import com.aiphoto.mentor.ui.theme.TextPrimary
import com.aiphoto.mentor.ui.theme.TextSecondary

@Composable
fun CameraScreen(
    viewModel: CameraViewModel,
    onNavigateToSettings: () -> Unit,
    onNavigateToGallery: () -> Unit,
    onNavigateToProgress: () -> Unit,
    onNavigateToLearn: () -> Unit,
    onImageCaptured: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.onEvent(CameraEvent.GrantPermission)
        } else {
            viewModel.onEvent(CameraEvent.DenyPermission)
        }
    }

    // Photo picker launcher for importing images
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            // Convert content URI to a file path
            scope.launch {
                val path = viewModel.copyUriToCache(context, selectedUri)
                path?.let { onImageCaptured(it) }
            }
        }
    }

    // Check permission on first launch
    LaunchedEffect(Unit) {
        when (ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        )) {
            PackageManager.PERMISSION_GRANTED -> {
                viewModel.onEvent(CameraEvent.GrantPermission)
            }
            else -> {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPrimary)
    ) {
        Crossfade(
            targetState = state.hasCameraPermission,
            animationSpec = tween(durationMillis = 400),
            label = "camera_permission"
        ) { hasPermission ->
            if (hasPermission) {
                CameraContent(
                    viewModel = viewModel,
                    state = state,
                    onCapture = {
                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                        viewModel.onEvent(CameraEvent.CapturePhoto)
                    },
                    onToggleGrid = {
                        viewModel.onEvent(CameraEvent.ToggleGrid)
                    },
                    onNavigateToSettings = onNavigateToSettings,
                    onNavigateToGallery = onNavigateToGallery,
                    onNavigateToProgress = onNavigateToProgress,
                    onNavigateToLearn = onNavigateToLearn,
                    onImageCaptured = onImageCaptured,
                    onImportPhoto = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )
            } else {
                PermissionDeniedContent(
                    onRequestPermission = {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                )
            }
        }
    }
}

@Composable
private fun CameraContent(
    viewModel: CameraViewModel,
    state: CameraScreenState,
    onCapture: () -> Unit,
    onToggleGrid: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToGallery: () -> Unit,
    onNavigateToProgress: () -> Unit,
    onNavigateToLearn: () -> Unit,
    onImageCaptured: (String) -> Unit,
    onImportPhoto: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Camera Preview
        CameraPreview(
            viewModel = viewModel,
            onImageCaptured = onImageCaptured,
            showGrid = state.gridEnabled
        )

        // Top Controls Overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 32.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Grid Toggle Button
                IconButton(
                    onClick = onToggleGrid,
                    modifier = Modifier
                        .size(48.dp)
                        .glassmorphismButton(isActive = state.gridEnabled)
                ) {
                    Crossfade(
                        targetState = state.gridEnabled,
                        animationSpec = tween(durationMillis = 200),
                        label = "grid_toggle"
                    ) { enabled ->
                        Icon(
                            imageVector = if (enabled) Icons.Filled.Grid4x4 else Icons.Outlined.Grid4x4,
                            contentDescription = if (enabled) "Grid on" else "Grid off",
                            tint = if (enabled) TextPrimary else TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Learn Button
                IconButton(
                    onClick = onNavigateToLearn,
                    modifier = Modifier
                        .size(48.dp)
                        .glassmorphismButton()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.School,
                        contentDescription = "Learn",
                        tint = TextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Progress Button
                IconButton(
                    onClick = onNavigateToProgress,
                    modifier = Modifier
                        .size(48.dp)
                        .glassmorphismButton()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Insights,
                        contentDescription = "Progress",
                        tint = TextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Gallery Button
                IconButton(
                    onClick = onNavigateToGallery,
                    modifier = Modifier
                        .size(48.dp)
                        .glassmorphismButton()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Collections,
                        contentDescription = "Gallery",
                        tint = TextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            IconButton(
                onClick = onNavigateToSettings,
                modifier = Modifier
                    .size(48.dp)
                    .glassmorphismButton()
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = TextPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Bottom Controls: Import button on the left, Capture in center
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp, start = 48.dp, end = 48.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Import Photo Button
            IconButton(
                onClick = onImportPhoto,
                modifier = Modifier
                    .size(56.dp)
                    .glassmorphismButton()
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Import photo",
                    tint = TextPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Capture Button
            CaptureButton(
                onClick = onCapture,
                isCapturing = state.isCapturing
            )

            // Spacer for visual balance
            Spacer(modifier = Modifier.size(56.dp))
        }

        // Bottom gradient overlay for better contrast
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.6f)
                        )
                    )
                )
        )
    }
}

@Composable
private fun CaptureButton(
    onClick: () -> Unit,
    isCapturing: Boolean,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isCapturing) 0.85f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "capture_button_scale"
    )

    Box(
        modifier = modifier
            .size(80.dp)
            .clip(CircleShape)
            .background(
                if (isCapturing) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                else Color.Transparent
            )
            .padding(4.dp)
            .clip(CircleShape)
            .background(Color.White)
            .padding(3.dp)
            .clip(CircleShape)
            .background(
                if (isCapturing) MaterialTheme.colorScheme.primary
                else Color.Transparent
            ),
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = "●",
                fontSize = 32.sp,
                color = if (isCapturing) Color.White else Color.Black
            )
        }
    }
}

@Composable
private fun PermissionDeniedContent(
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = modifier
                .size(64.dp)
                .glassmorphismButton(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Camera,
                contentDescription = "Camera",
                tint = TextPrimary,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Camera Access Required",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Please grant camera permission to use the photo critique feature.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        androidx.compose.material3.Button(
            onClick = onRequestPermission,
            shape = CircleShape
        ) {
            Text("Grant Permission")
        }
    }
}
