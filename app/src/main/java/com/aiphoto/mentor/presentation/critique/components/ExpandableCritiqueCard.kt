package com.aiphoto.mentor.presentation.critique.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aiphoto.mentor.domain.model.CategoryCritique
import com.aiphoto.mentor.ui.theme.AccentPrimary
import com.aiphoto.mentor.ui.theme.BackgroundSecondary
import com.aiphoto.mentor.ui.theme.BackgroundTertiary
import com.aiphoto.mentor.ui.theme.ScoreAverage
import com.aiphoto.mentor.ui.theme.ScoreExcellent
import com.aiphoto.mentor.ui.theme.ScoreGood
import com.aiphoto.mentor.ui.theme.ScorePoor
import com.aiphoto.mentor.ui.theme.TextPrimary
import com.aiphoto.mentor.ui.theme.TextSecondary

data class CritiqueCardData(
    val title: String,
    val critique: CategoryCritique,
    val icon: String
)

@Composable
fun ExpandableCritiqueCard(
    data: CritiqueCardData,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }

    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "arrow_rotation"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(durationMillis = 300))
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = BackgroundSecondary
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp,
            pressedElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Icon
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                color = getScoreColor(data.critique.score).copy(alpha = 0.15f),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val iconVector = when (data.icon) {
                            "straighten" -> Icons.Outlined.Straighten
                            "lightbulb" -> Icons.Outlined.Lightbulb
                            "settings" -> Icons.Outlined.Settings
                            else -> Icons.Outlined.Straighten
                        }
                        Icon(
                            imageVector = iconVector,
                            contentDescription = data.title,
                            tint = getScoreColor(data.critique.score),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = data.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )

                        Text(
                            text = "Score: ${data.critique.score}/10",
                            style = MaterialTheme.typography.bodyMedium,
                            color = getScoreColor(data.critique.score)
                        )
                    }
                }

                // Score badge
                ScoreBadge(score = data.critique.score)

                Spacer(modifier = Modifier.width(12.dp))

                // Expand/collapse arrow
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(rotation),
                    tint = TextSecondary
                )
            }

            // Expanded content
            AnimatedContent(
                targetState = expanded,
                label = "card_content"
            ) { isExpanded ->
                if (isExpanded) {
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))

                        // Divider
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(BackgroundTertiary)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Critique",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = data.critique.critique.takeIf { it.isNotBlank() }
                                ?: "No specific critique available for this category.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary,
                            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
                        )
                    }
                } else {
                    // Empty box for animation
                    Box {}
                }
            }
        }
    }
}

@Composable
private fun ScoreBadge(
    score: Int,
    modifier: Modifier = Modifier
) {
    val backgroundColor = getScoreColor(score)

    Box(
        modifier = modifier
            .size(40.dp)
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(10.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = score.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.Black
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
