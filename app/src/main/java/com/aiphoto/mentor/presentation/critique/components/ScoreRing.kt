package com.aiphoto.mentor.presentation.critique.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aiphoto.mentor.ui.theme.BackgroundTertiary
import com.aiphoto.mentor.ui.theme.ScoreAverage
import com.aiphoto.mentor.ui.theme.ScoreExcellent
import com.aiphoto.mentor.ui.theme.ScoreGood
import com.aiphoto.mentor.ui.theme.ScorePoor
import com.aiphoto.mentor.ui.theme.TextPrimary
import com.aiphoto.mentor.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun ScoreRing(
    score: Int,
    maxScore: Int = 10,
    size: Dp = 140.dp,
    strokeWidth: Dp = 12.dp,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    var animationStarted by remember { mutableStateOf(false) }
    var hapticTriggered by remember { mutableStateOf(false) }

    val animatedProgress by animateFloatAsState(
        targetValue = if (animationStarted) score.toFloat() / maxScore else 0f,
        animationSpec = tween(
            durationMillis = 1500,
            easing = FastOutSlowInEasing
        ),
        finishedListener = {
            if (!hapticTriggered) {
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                hapticTriggered = true
            }
        },
        label = "score_progress"
    )

    LaunchedEffect(Unit) {
        delay(300) // Small delay for visual effect
        animationStarted = true
    }

    val scoreColor = getScoreColor(score)
    val backgroundColor = BackgroundTertiary.copy(alpha = 0.5f)
    
    // Convert Dp to Px outside Canvas
    val density = LocalDensity.current
    val strokeWidthPx = with(density) { strokeWidth.toPx() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(size)
        ) {
            // Background circle and progress arc combined
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasSizePx: Float = this.size.width
                val diameterPx: Float = canvasSizePx - strokeWidthPx
                val radius: Float = diameterPx / 2f

                // Background circle
                drawCircle(
                    color = backgroundColor,
                    radius = radius,
                    center = center,
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                )

                // Progress arc
                val arcSize = Size(diameterPx, diameterPx)
                val offsetPx: Float = (canvasSizePx - diameterPx) / 2f
                val topLeft = Offset(x = offsetPx, y = offsetPx)

                drawArc(
                    color = scoreColor,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                )
            }

            // Score text
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = score.toString(),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = scoreColor,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "/$maxScore",
                    fontSize = 16.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Score label
        Text(
            text = getScoreLabel(score),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = scoreColor
        )
    }
}

@Composable
private fun getScoreColor(score: Int): Color {
    return when (score) {
        in 9..10 -> ScoreExcellent
        in 7..8 -> ScoreGood
        in 5..6 -> ScoreAverage
        else -> ScorePoor
    }
}

@Composable
private fun getScoreLabel(score: Int): String {
    return when (score) {
        10 -> "Perfect!"
        9 -> "Excellent"
        in 7..8 -> "Very Good"
        in 5..6 -> "Good"
        in 3..4 -> "Fair"
        else -> "Needs Work"
    }
}

