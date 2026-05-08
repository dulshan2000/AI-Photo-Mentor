package com.aiphoto.mentor.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = AccentPrimary,
    onPrimary = TextPrimary,
    primaryContainer = AccentSecondary,
    onPrimaryContainer = TextPrimary,
    secondary = AccentSecondary,
    onSecondary = TextPrimary,
    secondaryContainer = BackgroundTertiary,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentSuccess,
    onTertiary = TextPrimary,
    tertiaryContainer = BackgroundTertiary,
    onTertiaryContainer = TextPrimary,
    error = AccentError,
    onError = TextPrimary,
    errorContainer = BackgroundTertiary,
    onErrorContainer = AccentError,
    background = BackgroundPrimary,
    onBackground = TextPrimary,
    surface = BackgroundSecondary,
    onSurface = TextPrimary,
    surfaceVariant = BackgroundTertiary,
    onSurfaceVariant = TextSecondary,
    outline = TextTertiary
)

@Composable
fun AIPhotoMentorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
