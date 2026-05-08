package com.aiphoto.mentor.presentation.critique

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.aiphoto.mentor.domain.model.CategoryCritique
import com.aiphoto.mentor.domain.model.PhotoCritique
import com.aiphoto.mentor.presentation.components.ScanningAnimation
import com.aiphoto.mentor.presentation.critique.components.CritiqueCardData
import com.aiphoto.mentor.presentation.critique.components.ExpandableCritiqueCard
import com.aiphoto.mentor.presentation.critique.components.ImprovementChecklist
import com.aiphoto.mentor.presentation.critique.components.ScoreRing
import com.aiphoto.mentor.presentation.util.UiState
import com.aiphoto.mentor.ui.theme.BackgroundPrimary
import com.aiphoto.mentor.ui.theme.BackgroundSecondary
import com.aiphoto.mentor.ui.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CritiqueScreen(
    imageUri: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CritiqueViewModel = hiltViewModel()
) {
    val screenState by viewModel.screenState.collectAsState()
    val critiqueResult by viewModel.critiqueResult.collectAsState()

    // Submit photo when screen loads
    LaunchedEffect(imageUri) {
        if (screenState.imageUri.isBlank()) {
            viewModel.onEvent(CritiqueEvent.SubmitPhoto(imageUri))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Photo Critique") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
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
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundPrimary)
                .padding(paddingValues)
        ) {
            Crossfade(
                targetState = critiqueResult,
                animationSpec = tween(durationMillis = 400),
                label = "critique_content"
            ) { state ->
                when (state) {
                    is UiState.Loading -> {
                        ScanningAnimation(step = screenState.processingStep)
                    }
                    is UiState.Success -> {
                        CritiqueContent(
                            critique = state.data,
                            imageUri = imageUri,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    is UiState.Error -> {
                        ErrorContent(
                            error = state.message,
                            onRetry = { viewModel.onEvent(CritiqueEvent.Retry) },
                            onDismiss = { viewModel.onEvent(CritiqueEvent.DismissError) }
                        )
                    }
                    else -> {
                        // Idle state - waiting for submission
                        Box(modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
    }
}

@Composable
private fun CritiqueContent(
    critique: PhotoCritique,
    imageUri: String,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Image Section
        item {
            HeroImage(imageUri = imageUri)
        }

        // Overall Score Ring
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                ScoreRing(score = critique.overallScore)
            }
        }

        // Category Cards
        item {
            Text(
                text = "Category Breakdown",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        item {
            ExpandableCritiqueCard(
                data = CritiqueCardData(
                    title = "Composition",
                    critique = critique.composition,
                    icon = "straighten"
                )
            )
        }

        item {
            ExpandableCritiqueCard(
                data = CritiqueCardData(
                    title = "Lighting",
                    critique = critique.lighting,
                    icon = "lightbulb"
                )
            )
        }

        item {
            ExpandableCritiqueCard(
                data = CritiqueCardData(
                    title = "Technical",
                    critique = critique.technical,
                    icon = "settings"
                )
            )
        }

        // Improvement Checklist
        item {
            ImprovementChecklist(steps = critique.improvementSteps)
        }

        // Bottom spacing
        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun HeroImage(
    imageUri: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(20.dp))
    ) {
        AsyncImage(
            model = imageUri,
            contentDescription = "Captured photo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Gradient overlay for better contrast if needed
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.3f)
                        ),
                        startY = 0f,
                        endY = Float.POSITIVE_INFINITY
                    )
                )
        )
    }
}

@Composable
private fun ErrorContent(
    error: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Error,
            contentDescription = "Error",
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Something went wrong",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = error,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Try Again")
        }
    }
}
