package com.aiphoto.mentor.presentation.critique.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.aiphoto.mentor.ui.theme.AccentPrimary
import com.aiphoto.mentor.ui.theme.AccentSuccess
import com.aiphoto.mentor.ui.theme.BackgroundSecondary
import com.aiphoto.mentor.ui.theme.BackgroundTertiary
import com.aiphoto.mentor.ui.theme.TextPrimary
import com.aiphoto.mentor.ui.theme.TextSecondary
import com.aiphoto.mentor.ui.theme.TextTertiary

@Composable
fun ImprovementChecklist(
    steps: List<String>,
    modifier: Modifier = Modifier,
    completedSteps: Set<Int> = emptySet(),
    onStepToggle: (Int, Boolean) -> Unit = { _, _ -> }
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = BackgroundSecondary
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "💡 Improvement Steps",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Tap items to mark as completed",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Progress indicator
            val completedCount = completedSteps.size
            val totalCount = steps.size
            val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .background(
                            color = BackgroundTertiary,
                            shape = RoundedCornerShape(2.dp)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(4.dp)
                            .background(
                                color = AccentSuccess,
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "$completedCount/$totalCount",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (completedCount == totalCount) AccentSuccess else TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Checklist items
            steps.forEachIndexed { index, step ->
                val isCompleted = completedSteps.contains(index)

                ChecklistItem(
                    step = step,
                    isCompleted = isCompleted,
                    index = index,
                    onToggle = {
                        onStepToggle(index, !isCompleted)
                    }
                )

                if (index < steps.size - 1) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun ChecklistItem(
    step: String,
    isCompleted: Boolean,
    index: Int,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isCompleted) 0.95f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "scale"
    )

    val checkColor by animateColorAsState(
        targetValue = if (isCompleted) AccentSuccess else BackgroundTertiary,
        animationSpec = tween(durationMillis = 200),
        label = "check_color"
    )

    val textColor by animateColorAsState(
        targetValue = if (isCompleted) TextTertiary else TextPrimary,
        animationSpec = tween(durationMillis = 200),
        label = "text_color"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .scale(scale)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Checkbox
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(
                    color = checkColor,
                    shape = RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Completed",
                    modifier = Modifier.size(18.dp),
                    tint = androidx.compose.ui.graphics.Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Step text
        Text(
            text = "${index + 1}. $step",
            style = MaterialTheme.typography.bodyLarge,
            color = textColor,
            textDecoration = if (isCompleted) TextDecoration.LineThrough else null
        )
    }
}
