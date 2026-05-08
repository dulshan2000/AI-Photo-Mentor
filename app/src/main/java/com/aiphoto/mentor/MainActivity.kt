package com.aiphoto.mentor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aiphoto.mentor.presentation.camera.CameraScreen
import com.aiphoto.mentor.presentation.camera.CameraViewModel
import com.aiphoto.mentor.presentation.critique.CritiqueScreen
import com.aiphoto.mentor.presentation.gallery.GalleryScreen
import com.aiphoto.mentor.presentation.learn.LearnScreen
import com.aiphoto.mentor.presentation.learn.LessonDetailScreen
import com.aiphoto.mentor.presentation.navigation.NavRoutes
import com.aiphoto.mentor.presentation.progress.ProgressScreen
import com.aiphoto.mentor.presentation.settings.SettingsScreen
import com.aiphoto.mentor.ui.theme.AIPhotoMentorTheme
import com.aiphoto.mentor.ui.theme.BackgroundPrimary
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AIPhotoMentorTheme {
                PhotoMentorApp()
            }
        }
    }
}

@Composable
fun PhotoMentorApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NavRoutes.Camera.route,
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPrimary),
        enterTransition = {
            fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(300))
        }
    ) {
        composable(NavRoutes.Camera.route) {
            val cameraViewModel: CameraViewModel = hiltViewModel()
            CameraScreen(
                viewModel = cameraViewModel,
                onNavigateToSettings = {
                    navController.navigate(NavRoutes.Settings.route)
                },
                onNavigateToGallery = {
                    navController.navigate(NavRoutes.Gallery.route)
                },
                onNavigateToProgress = {
                    navController.navigate(NavRoutes.Progress.route)
                },
                onNavigateToLearn = {
                    navController.navigate(NavRoutes.Learn.route)
                },
                onImageCaptured = { imageUri ->
                    navController.navigate(NavRoutes.Critique.createRoute(imageUri))
                }
            )
        }

        composable(NavRoutes.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(NavRoutes.Gallery.route) {
            GalleryScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(NavRoutes.Progress.route) {
            ProgressScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(NavRoutes.Learn.route) {
            LearnScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onLessonClick = { lessonId ->
                    navController.navigate(NavRoutes.LessonDetail.createRoute(lessonId))
                }
            )
        }

        composable(
            route = NavRoutes.LessonDetail.route,
            arguments = listOf(
                navArgument("lessonId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: ""
            LessonDetailScreen(
                lessonId = lessonId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToCamera = { _ ->
                    navController.popBackStack(NavRoutes.Camera.route, inclusive = false)
                }
            )
        }

        composable(
            route = NavRoutes.Critique.route,
            arguments = listOf(
                navArgument("imageUri") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val imageUri = backStackEntry.arguments?.getString("imageUri")
            if (imageUri != null) {
                CritiqueScreen(
                    imageUri = imageUri,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                // Handle null case - show error and navigate back
                navController.popBackStack()
            }
        }
    }
}
