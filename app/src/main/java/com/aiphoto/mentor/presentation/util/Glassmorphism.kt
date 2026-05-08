package com.aiphoto.mentor.presentation.util

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun Modifier.glassmorphismButton(
    isActive: Boolean = false
): Modifier {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isActive) 0.25f else 0.15f),
            Color.White.copy(alpha = if (isActive) 0.10f else 0.05f)
        )
    )

    val borderColor = if (isActive) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
    } else {
        Color.White.copy(alpha = 0.2f)
    }

    return this
        .background(backgroundBrush, shape = CircleShape)
        .border(
            width = 1.dp,
            color = borderColor,
            shape = CircleShape
        )
}

@Composable
fun Modifier.glassmorphismCard(
    isActive: Boolean = false
): Modifier {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isActive) 0.20f else 0.10f),
            Color.White.copy(alpha = if (isActive) 0.08f else 0.03f)
        )
    )

    val borderColor = if (isActive) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
    } else {
        Color.White.copy(alpha = 0.15f)
    }

    return this
        .background(backgroundBrush, shape = CircleShape)
        .border(
            width = 1.dp,
            color = borderColor,
            shape = CircleShape
        )
}

@Composable
fun Modifier.glassmorphismSurface(
    isActive: Boolean = false
): Modifier {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isActive) 0.15f else 0.08f),
            Color.White.copy(alpha = if (isActive) 0.08f else 0.03f)
        )
    )

    return this
        .background(backgroundBrush, shape = CircleShape)
        .border(
            width = 1.dp,
            color = Color.White.copy(alpha = 0.12f),
            shape = CircleShape
        )
}
