package com.emicalculator.app.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** User-selectable theme mode (Settings → Theme). */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

val LocalAppColorTheme = staticCompositionLocalOf { AppColorTheme.EMERALD }
val LocalCardCornerStyle = staticCompositionLocalOf { CardCornerStyle.SOFT_ROUNDED }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

private fun buildDarkColors(theme: AppColorTheme): ColorScheme = darkColorScheme(
    primary = theme.primary,
    onPrimary = AppPalette.OnPrimary,
    primaryContainer = theme.primaryDark,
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
    inversePrimary = theme.primaryDark,
    scrim = AppPalette.ShadowColor
)

private fun buildLightColors(theme: AppColorTheme): ColorScheme = lightColorScheme(
    primary = theme.primary,
    onPrimary = AppPalette.OnPrimary,
    primaryContainer = theme.primaryDark,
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
    inversePrimary = theme.primaryDark,
    scrim = LightPalette.ShadowColor
)

/**
 * Root theme composable. Applies the user-selected [ThemeMode], [AppColorTheme],
 * and [CardCornerStyle], deriving the Material color scheme & shapes dynamically.
 */
@Composable
fun EmiCalculatorTheme(
    mode: ThemeMode = ThemeMode.LIGHT,
    colorTheme: AppColorTheme = AppColorTheme.EMERALD,
    cardCornerStyle: CardCornerStyle = CardCornerStyle.SOFT_ROUNDED,
    content: @Composable () -> Unit
) {
    val darkTheme = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    AppPalette.applyTheme(colorTheme, darkTheme)
    val colorScheme = if (darkTheme) buildDarkColors(colorTheme) else buildLightColors(colorTheme)
    val shapes = AppShape.copy(large = RoundedCornerShape(cardCornerStyle.radiusDp))

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as android.app.Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalAppColorTheme provides colorTheme,
        LocalCardCornerStyle provides cardCornerStyle,
        LocalIsDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = shapes,
            content = content
        )
    }
}
