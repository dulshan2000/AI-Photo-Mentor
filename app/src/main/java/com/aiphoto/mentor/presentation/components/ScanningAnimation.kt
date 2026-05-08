package com.aiphoto.mentor.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aiphoto.mentor.presentation.critique.ProcessingStep
import com.aiphoto.mentor.ui.theme.AccentPrimary
import com.aiphoto.mentor.ui.theme.BackgroundPrimary
import com.aiphoto.mentor.ui.theme.TextPrimary
import com.aiphoto.mentor.ui.theme.TextSecondary

@Composable
fun ScanningAnimation(
    step: ProcessingStep,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundPrimary),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            ScanningVisualizer(step = step)

            Spacer(modifier = Modifier.height(48.dp))

            val (title, subtitle) = when (step) {
                ProcessingStep.RESIZING -> Pair("Preparing", "Optimizing image...")
                ProcessingStep.UPLOADING -> Pair("Uploading", "Sending to AI...")
                ProcessingStep.ANALYZING -> Pair("Analyzing", "AI is reviewing your photo...")
                else -> Pair("Processing", "Please wait...")
            }

            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            CircularProgressIndicator(
                modifier = Modifier.size(32.dp),
                color = AccentPrimary,
                strokeWidth = 3.dp
            )
        }
    }
}

@Composable
private fun ScanningVisualizer(
    step: ProcessingStep,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanning")

    val scanProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scan_progress"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = modifier
            .size(200.dp)
            .scale(pulseScale),
        contentAlignment = Alignment.Center
    ) {
        // Outer ring
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val strokeWidth = 4.dp.toPx()
            val radius = (size.minDimension / 2) - strokeWidth

            // Background circle
            drawCircle(
                color = Color.White.copy(alpha = 0.1f),
                radius = radius,
                style = Stroke(width = strokeWidth)
            )

            // Animated arc
            val startAngle = scanProgress * 360f - 90f
            drawArc(
                color = AccentPrimary,
                startAngle = startAngle,
                sweepAngle = 60f,
                useCenter = false,
                style = Stroke(width = strokeWidth),
                size = Size(radius * 2, radius * 2),
                topLeft = Offset(
                    center.x - radius,
                    center.y - radius
                )
            )
        }

        // Inner scanning line
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            val lineY = size.height * scanProgress

            // Scanning line with glow effect
            drawLine(
                color = AccentPrimary.copy(alpha = 0.8f),
                start = Offset(0f, lineY),
                end = Offset(size.width, lineY),
                strokeWidth = 3.dp.toPx()
            )

            // Glow effect
            drawLine(
                color = AccentPrimary.copy(alpha = 0.3f),
                start = Offset(0f, lineY - 8.dp.toPx()),
                end = Offset(size.width, lineY - 8.dp.toPx()),
                strokeWidth = 12.dp.toPx()
            )
        }

        // Center icon based on step
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(
                    color = AccentPrimary.copy(alpha = 0.2f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            val iconVector = when (step) {
                ProcessingStep.RESIZING -> Icons.Outlined.AspectRatio
                ProcessingStep.UPLOADING -> Icons.Outlined.CloudUpload
                ProcessingStep.ANALYZING -> Icons.Outlined.Psychology
                else -> Icons.Outlined.AutoAwesome
            }

            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = AccentPrimary,
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

@Composable
fun LoadingOverlay(
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    if (isLoading) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f))
                .alpha(0.9f),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = AccentPrimary,
                modifier = Modifier.size(48.dp),
                strokeWidth = 4.dp
            )
        }
    }
}
