package com.aiphoto.mentor.presentation.navigation

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

sealed class NavRoutes(val route: String) {
    data object Camera : NavRoutes("camera")
    data object Critique : NavRoutes("critique/{imageUri}") {
        fun createRoute(imageUri: String): String {
            val encodedUri = URLEncoder.encode(imageUri, StandardCharsets.UTF_8.toString())
            return "critique/$encodedUri"
        }
    }
    data object Gallery : NavRoutes("gallery")
    data object Settings : NavRoutes("settings")
    data object Progress : NavRoutes("progress")
    data object Learn : NavRoutes("learn")
    data object LessonDetail : NavRoutes("lesson/{lessonId}") {
        fun createRoute(lessonId: String): String = "lesson/$lessonId"
    }
}
