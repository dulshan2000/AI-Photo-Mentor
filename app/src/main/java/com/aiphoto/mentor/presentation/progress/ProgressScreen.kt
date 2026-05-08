package com.aiphoto.mentor.presentation.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aiphoto.mentor.domain.model.DailyStats
import com.aiphoto.mentor.domain.model.OverallStats
import com.aiphoto.mentor.presentation.util.glassmorphismButton
import com.aiphoto.mentor.ui.theme.BackgroundPrimary
import com.aiphoto.mentor.ui.theme.BackgroundSecondary
import com.aiphoto.mentor.ui.theme.TextPrimary
import com.aiphoto.mentor.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    onNavigateBack: () -> Unit,
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your Progress") },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.glassmorphismButton()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundPrimary,
                    titleContentColor = TextPrimary
                ),
                modifier = Modifier.statusBarsPadding()
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundPrimary)
                .padding(paddingValues)
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                else -> {
                    ProgressContent(
                        scoreHistory = state.scoreHistory,
                        overallStats = state.overallStats,
                        selectedRange = state.selectedTimeRange,
                        onRangeSelected = { range ->
                            viewModel.onEvent(ProgressEvent.SelectTimeRange(range))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressContent(
    scoreHistory: List<DailyStats>,
    overallStats: OverallStats?,
    selectedRange: TimeRange,
    onRangeSelected: (TimeRange) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Time Range Filter
        item {
            TimeRangeSelector(
                selectedRange = selectedRange,
                onRangeSelected = onRangeSelected
            )
        }

        // Overall Stats Cards
        item {
            OverallStatsCards(overallStats = overallStats)
        }

        // Score History Chart
        item {
            ScoreHistoryChart(scoreHistory = scoreHistory)
        }

        // Recent Activity
        if (scoreHistory.isNotEmpty()) {
            item {
                Text(
                    text = "Recent Activity",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(scoreHistory.take(7)) { dayStats ->
                DailyStatsCard(dayStats = dayStats)
            }
        }

        // Bottom spacing
        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun TimeRangeSelector(
    selectedRange: TimeRange,
    onRangeSelected: (TimeRange) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TimeRange.entries.forEach { range ->
            FilterChip(
                selected = selectedRange == range,
                onClick = { onRangeSelected(range) },
                label = { Text(range.displayName()) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    containerColor = BackgroundSecondary,
                    labelColor = TextPrimary
                )
            )
        }
    }
}

@Composable
private fun OverallStatsCards(overallStats: OverallStats?) {
    if (overallStats == null) return

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Main stats row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Total Critiques",
                value = overallStats.totalCritiques.toString(),
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.PhotoCamera
            )
            StatCard(
                title = "Active Days",
                value = overallStats.activeDays.toString(),
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.DateRange
            )
        }

        // Score stats row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Avg Score",
                value = "${overallStats.overallAverageScore.toInt()}",
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.School
            )
            StatCard(
                title = "Best Score",
                value = overallStats.bestScore.toString(),
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.EmojiEvents
            )
        }

        // Streak row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Current Streak",
                value = "${overallStats.currentStreak} days",
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.LocalFireDepartment,
                highlight = overallStats.currentStreak > 0
            )
            StatCard(
                title = "Longest Streak",
                value = "${overallStats.longestStreak} days",
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.EmojiEvents
            )
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    highlight: Boolean = false
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
            } else {
                BackgroundSecondary
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            icon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = if (highlight) MaterialTheme.colorScheme.primary else TextSecondary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = if (highlight) MaterialTheme.colorScheme.primary else TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ScoreHistoryChart(scoreHistory: List<DailyStats>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundSecondary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Score Trend",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (scoreHistory.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No data yet. Start taking photos!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            } else {
                // Simple score visualization using Compose
                val sortedHistory = scoreHistory.sortedBy { it.date }.takeLast(10)
                val maxScore = 100f

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Y-axis labels
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("100", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text("75", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text("50", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text("25", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text("0", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }

                    // Bars
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        sortedHistory.forEach { dayStats ->
                            val barHeight = (dayStats.averageScore / maxScore).toFloat()
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .fillMaxHeight(barHeight.coerceIn(0.05f, 1f))
                                        .background(
                                            color = when {
                                                dayStats.averageScore >= 80 -> MaterialTheme.colorScheme.primary
                                                dayStats.averageScore >= 60 -> MaterialTheme.colorScheme.secondary
                                                else -> MaterialTheme.colorScheme.error
                                            },
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyStatsCard(dayStats: DailyStats) {
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("MMM dd")
    }
    val date = try {
        LocalDate.parse(dayStats.date)
    } catch (e: Exception) {
        null
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundSecondary)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = date?.format(dateFormatter) ?: dayStats.date,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "${dayStats.critiqueCount} photo${if (dayStats.critiqueCount > 1) "s" else ""}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryScore(label = "Comp", score = dayStats.compositionAvg.toInt())
                CategoryScore(label = "Light", score = dayStats.lightingAvg.toInt())
                CategoryScore(label = "Tech", score = dayStats.technicalAvg.toInt())

                Spacer(modifier = Modifier.width(8.dp))

                // Overall score
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            when {
                                dayStats.averageScore >= 80 -> Color(0xFF4CAF50)
                                dayStats.averageScore >= 60 -> Color(0xFFFFC107)
                                else -> Color(0xFFF44336)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dayStats.averageScore.toInt().toString(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryScore(label: String, score: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = score.toString(),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

private fun TimeRange.displayName(): String {
    return when (this) {
        TimeRange.LAST_7_DAYS -> "7 Days"
        TimeRange.LAST_30_DAYS -> "30 Days"
        TimeRange.ALL_TIME -> "All Time"
    }
}
