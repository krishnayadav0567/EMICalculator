package com.emicalculator.app.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** User-selectable theme mode (Settings → Theme). */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

private val DarkColors = darkColorScheme(
    primary = AppPalette.Primary,
    onPrimary = AppPalette.OnPrimary,
    primaryContainer = AppPalette.PrimaryDark,
    onPrimaryContainer = AppPalette.OnPrimary,
    secondary = AppPalette.AccentTeal,
    onSecondary = AppPalette.TextPrimary,
    tertiary = AppPalette.AccentPurple,
    onTertiary = AppPalette.TextPrimary,
    background = AppPalette.Background,
    onBackground = AppPalette.TextPrimary,
    surface = AppPalette.Surface,
    onSurface = AppPalette.TextPrimary,
    surfaceVariant = AppPalette.SurfaceVariant,
    onSurfaceVariant = AppPalette.TextSecondary,
    outline = AppPalette.Outline,
    error = AppPalette.Error,
    onError = Color.White,
    surfaceContainer = AppPalette.Card,
    surfaceContainerHigh = AppPalette.SurfaceVariant,
    surfaceContainerHighest = AppPalette.Outline,
    surfaceContainerLow = AppPalette.Surface,
    surfaceContainerLowest = AppPalette.Background,
    surfaceBright = AppPalette.SurfaceVariant,
    surfaceDim = AppPalette.Background,
    inverseSurface = AppPalette.TextPrimary,
    inverseOnSurface = AppPalette.Background,
    inversePrimary = AppPalette.PrimaryDark,
    scrim = AppPalette.ShadowColor
)

private val LightColors = lightColorScheme(
    primary = AppPalette.Primary,
    onPrimary = AppPalette.OnPrimary,
    primaryContainer = AppPalette.PrimaryDark,
    onPrimaryContainer = AppPalette.OnPrimary,
    secondary = AppPalette.AccentTeal,
    onSecondary = LightPalette.TextPrimary,
    tertiary = AppPalette.AccentPurple,
    onTertiary = LightPalette.TextPrimary,
    background = LightPalette.Background,
    onBackground = LightPalette.TextPrimary,
    surface = LightPalette.Surface,
    onSurface = LightPalette.TextPrimary,
    surfaceVariant = LightPalette.SurfaceVariant,
    onSurfaceVariant = LightPalette.TextSecondary,
    outline = LightPalette.Outline,
    error = AppPalette.Error,
    onError = Color.White,
    surfaceContainer = LightPalette.Card,
    surfaceContainerHigh = LightPalette.SurfaceVariant,
    surfaceContainerHighest = LightPalette.Outline,
    surfaceContainerLow = LightPalette.Surface,
    surfaceContainerLowest = LightPalette.Background,
    surfaceBright = LightPalette.Card,
    surfaceDim = LightPalette.Surface,
    inverseSurface = LightPalette.TextPrimary,
    inverseOnSurface = LightPalette.Background,
    inversePrimary = AppPalette.PrimaryDark,
    scrim = LightPalette.ShadowColor
)

/**
 * Root theme composable. Applies the user-selected [ThemeMode] and derives the
 * Material color scheme from the centralized [AppPalette].
 */
@Composable
fun EmiCalculatorTheme(
    mode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColors else LightColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as android.app.Activity).window
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShape,
        content = content
    )
}
