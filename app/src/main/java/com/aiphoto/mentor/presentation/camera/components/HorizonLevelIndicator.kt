package com.aiphoto.mentor.presentation.camera.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * A dynamic horizon level indicator that responds to device orientation.
 * Uses the rotation vector sensor to show when the camera is level.
 */
@Composable
fun HorizonLevelIndicator(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var roll by remember { mutableFloatStateOf(0f) }
    var isLevel by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    val rotationMatrix = FloatArray(9)
                    val orientationAngles = FloatArray(3)

                    SensorManager.getRotationMatrixFromVector(rotationMatrix, it.values)
                    SensorManager.getOrientation(rotationMatrix, orientationAngles)

                    // orientationAngles[2] is roll (rotation around Z axis when phone is landscape)
                    // Convert to degrees
                    val rollRad = orientationAngles[2]
                    roll = Math.toDegrees(rollRad.toDouble()).toFloat()

                    // Check if level (within 2 degrees)
                    isLevel = if (abs(roll) < 2f) 1f else 0f
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        rotationSensor?.let {
            sensorManager.registerListener(
                listener,
                it,
                SensorManager.SENSOR_DELAY_UI
            )
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val centerX = canvasWidth / 2
        val centerY = canvasHeight / 2

        // Dynamic color based on levelness
        val lineColor = when {
            abs(roll) < 2f -> Color(0xFF4CAF50) // Green when level
            abs(roll) < 5f -> Color(0xFFFFC107) // Yellow when close
            else -> Color(0xFFF44336) // Red when tilted
        }

        rotate(degrees = roll, pivot = Offset(centerX, centerY)) {
            // Main horizon line
            drawLine(
                color = lineColor.copy(alpha = 0.9f),
                start = Offset(x = 0f, y = centerY),
                end = Offset(x = canvasWidth, y = centerY),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Fixed reference center marker
        val markerSize = 20.dp.toPx()
        drawLine(
            color = Color.White.copy(alpha = 0.8f),
            start = Offset(x = centerX, y = centerY - markerSize),
            end = Offset(x = centerX, y = centerY + markerSize),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Level indicator bubble
        val bubbleColor = if (abs(roll) < 2f) {
            Color(0xFF4CAF50).copy(alpha = 0.6f)
        } else {
            Color.White.copy(alpha = 0.4f)
        }

        drawCircle(
            color = bubbleColor,
            radius = 12.dp.toPx(),
            center = Offset(centerX, centerY)
        )

        // Tilt angle text indicator (visual only)
        if (abs(roll) >= 2f) {
            val direction = if (roll > 0) "→" else "←"
            // The arrow shows which way to tilt to level
        }
    }
}

