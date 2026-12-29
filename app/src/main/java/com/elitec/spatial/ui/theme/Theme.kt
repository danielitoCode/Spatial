package com.elitec.spatial.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * Brand dark scheme — source of truth for Core 1 UI chrome
 * (nav bar, cards, buttons). Keeps purple-navy / lavender identity.
 */
private val DarkColorScheme = darkColorScheme(
    primary = SpatialPrimary,
    onPrimary = SpatialOnPrimary,
    primaryContainer = SpatialPrimaryContainer,
    onPrimaryContainer = SpatialOnSurface,
    secondary = SpatialSecondary,
    onSecondary = SpatialOnPrimary,
    tertiary = SpatialTertiary,
    onTertiary = SpatialOnPrimary,
    background = SpatialBackground,
    onBackground = SpatialOnBackground,
    surface = SpatialSurface,
    onSurface = SpatialOnSurface,
    surfaceVariant = SpatialSurfaceContainer,
    onSurfaceVariant = SpatialOnSurfaceVariant,
    surfaceContainer = SpatialSurfaceContainer,
    surfaceContainerHigh = SpatialSurfaceContainerHigh,
    surfaceContainerHighest = SpatialSurfaceContainerHigh,
    surfaceContainerLow = SpatialSurface,
    surfaceContainerLowest = SpatialBackground,
    outline = SpatialOutline,
    outlineVariant = SpatialOutlineVariant,
    inverseSurface = SpatialOnSurface,
    inverseOnSurface = SpatialBackground,
    inversePrimary = SpatialPrimaryLight,
)

private val LightColorScheme = lightColorScheme(
    primary = SpatialPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = SpatialSurfaceLight,
    onPrimaryContainer = SpatialOnSurfaceLight,
    secondary = PurpleGrey40,
    onSecondary = Color.White,
    tertiary = Pink40,
    onTertiary = Color.White,
    background = SpatialBackgroundLight,
    onBackground = SpatialOnBackgroundLight,
    surface = SpatialSurfaceLight,
    onSurface = SpatialOnSurfaceLight,
    surfaceVariant = SpatialSurfaceLight,
    onSurfaceVariant = PurpleGrey40,
    surfaceContainer = SpatialSurfaceLight,
    surfaceContainerHigh = Color(0xFFDCD6FF),
    surfaceContainerHighest = Color(0xFFD0C8FF),
    outline = PurpleGrey40,
    outlineVariant = Color(0xFFC8C0E0),
)

@Composable
fun SpatialTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    /**
     * Dynamic color follows wallpaper and washes out Spatial brand chrome
     * in dark mode. Default false so tokens stay aligned with cards/buttons.
     */
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
