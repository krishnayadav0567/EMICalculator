package com.emicalculator.app.core.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Curated color themes from the prototype (Screen 13). */
enum class AppColorTheme(
    val displayName: String,
    val tagline: String,
    val primaryDark: Color,
    val primary: Color,
    val primaryMid: Color,
    val primaryLight: Color,
    val primarySoft: Color
) {
    EMERALD(
        displayName = "Emerald Green",
        tagline = "Fresh wealth & growth",
        primaryDark = Color(0xFF0B6E40),
        primary = Color(0xFF0D7A48),
        primaryMid = Color(0xFF159154),
        primaryLight = Color(0xFF1DA35D),
        primarySoft = Color(0xFFE6F9EE)
    ),
    OCEAN_BLUE(
        displayName = "Ocean Blue",
        tagline = "Trustworthy banking",
        primaryDark = Color(0xFF1D4ED8),
        primary = Color(0xFF2563EB),
        primaryMid = Color(0xFF3B82F6),
        primaryLight = Color(0xFF60A5FA),
        primarySoft = Color(0xFFDBEAFE)
    ),
    ROYAL_VIOLET(
        displayName = "Royal Violet",
        tagline = "Modern fintech luxury",
        primaryDark = Color(0xFF6D28D9),
        primary = Color(0xFF7C3AED),
        primaryMid = Color(0xFF8B5CF6),
        primaryLight = Color(0xFFA78BFA),
        primarySoft = Color(0xFFF3E8FF)
    ),
    SUNSET_AMBER(
        displayName = "Sunset Amber",
        tagline = "Warm gold prosperity",
        primaryDark = Color(0xFFB45309),
        primary = Color(0xFFD97706),
        primaryMid = Color(0xFFF59E0B),
        primaryLight = Color(0xFFFBBF24),
        primarySoft = Color(0xFFFEF3C7)
    ),
    CRIMSON_ROSE(
        displayName = "Crimson Rose",
        tagline = "Bold & energetic",
        primaryDark = Color(0xFFBE123C),
        primary = Color(0xFFE11D48),
        primaryMid = Color(0xFFF43F5E),
        primaryLight = Color(0xFFFB7185),
        primarySoft = Color(0xFFFFE4E6)
    ),
    MIDNIGHT_TEAL(
        displayName = "Midnight Teal",
        tagline = "Calm & analytical",
        primaryDark = Color(0xFF0F766E),
        primary = Color(0xFF0D9488),
        primaryMid = Color(0xFF14B8A6),
        primaryLight = Color(0xFF2DD4BF),
        primarySoft = Color(0xFFCCFBF1)
    )
}

/** Card corner radius presets (Screen 13). */
enum class CardCornerStyle(
    val displayName: String,
    val subtitle: String,
    val radiusDp: Dp
) {
    SOFT_ROUNDED("Soft Rounded", "20px radius", 20.dp),
    SHARP_MODERN("Sharp Modern", "10px radius", 10.dp)
}

/**
 * ═══════════════════════════════════════════════════════════════════════════
 *  SINGLE SOURCE OF TRUTH FOR THE ENTIRE APP'S COLOR PALETTE.
 *
 *  Primary brand tokens are backed by Compose state and updated by
 *  [EmiCalculatorTheme] whenever the user switches [AppColorTheme].
 * ═══════════════════════════════════════════════════════════════════════════
 */
object AppPalette {

    // ── Brand / Core (Dynamically updated by active AppColorTheme) ─────────
    var Primary by mutableStateOf(AppColorTheme.EMERALD.primary)
        private set
    var PrimaryDark by mutableStateOf(AppColorTheme.EMERALD.primaryDark)
        private set
    var PrimaryMid by mutableStateOf(AppColorTheme.EMERALD.primaryMid)
        private set
    var PrimaryLight by mutableStateOf(AppColorTheme.EMERALD.primaryLight)
        private set
    var PrimarySoft by mutableStateOf(AppColorTheme.EMERALD.primarySoft)
        private set
    val OnPrimary = Color(0xFFFFFFFF)

    fun applyTheme(theme: AppColorTheme, darkTheme: Boolean = false) {
        Primary = theme.primary
        PrimaryDark = theme.primaryDark
        PrimaryMid = theme.primaryMid
        PrimaryLight = theme.primaryLight
        PrimarySoft = if (darkTheme) theme.primary.copy(alpha = 0.18f) else theme.primarySoft
        AccentPurpleSoft = if (darkTheme) AccentPurple.copy(alpha = 0.18f) else Color(0xFFF3E8FF)
        AccentPinkSoft = if (darkTheme) AccentPink.copy(alpha = 0.18f) else Color(0xFFFCE7F3)
        AccentOrangeSoft = if (darkTheme) AccentOrange.copy(alpha = 0.18f) else Color(0xFFFFEDD5)
        AccentBlueSoft = if (darkTheme) AccentBlue.copy(alpha = 0.18f) else Color(0xFFDBEAFE)
        AccentAmberSoft = if (darkTheme) Warning.copy(alpha = 0.18f) else Color(0xFFFEF3C7)
    }

    // ── Surfaces (Dark theme) ──────────────────────────────────────────────
    val Background = Color(0xFF07152D)
    val Card = Color(0xFF162640)
    val Surface = Color(0xFF1C2D4A)
    val SurfaceVariant = Color(0xFF243A5E)
    val Outline = Color(0xFF2E4568)

    // ── Semantic ────────────────────────────────────────────────────────────
    val Success = Color(0xFF16A34A)
    val Warning = Color(0xFFF59E0B)
    val InterestAmber = Color(0xFFF59E0B)
    val Error = Color(0xFFEF4444)

    // ── Text ────────────────────────────────────────────────────────────────
    val TextPrimary = Color(0xFFF2F6FF)
    val TextSecondary = Color(0xFFA9B8D0)
    val TextTertiary = Color(0xFF6C7E9C)

    // ── Accents / Charts / Pastel Badges ────────────────────────────────────
    val AccentTeal = Color(0xFF14B8A6)
    val AccentPurple = Color(0xFF8B5CF6)
    var AccentPurpleSoft by mutableStateOf(Color(0xFFF3E8FF))
        private set
    val AccentPink = Color(0xFFEC4899)
    var AccentPinkSoft by mutableStateOf(Color(0xFFFCE7F3))
        private set
    val AccentOrange = Color(0xFFF97316)
    var AccentOrangeSoft by mutableStateOf(Color(0xFFFFEDD5))
        private set
    val AccentBlue = Color(0xFF3B82F6)
    var AccentBlueSoft by mutableStateOf(Color(0xFFDBEAFE))
        private set
    var AccentAmberSoft by mutableStateOf(Color(0xFFFEF3C7))
        private set

    // ── Glassmorphism / Border overlays ─────────────────────────────────────
    val GlassSurface = Color(0x1AFFFFFF)
    val GlassBorder = Color(0xFFE5E7EB)
    val ShadowColor = Color(0x1A000000)
}

/**
 * Light theme palette — matches the Emerald Fintech prototype.
 */
object LightPalette {
    val Background = Color(0xFFF4F7F6)
    val Card = Color(0xFFFFFFFF)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceVariant = Color(0xFFF1F5F9)
    val Outline = Color(0xFFE5E7EB)

    val TextPrimary = Color(0xFF111827)
    val TextSecondary = Color(0xFF6B7280)
    val TextTertiary = Color(0xFF9CA3AF)

    val GlassSurface = Color(0xFFFFFFFF)
    val GlassBorder = Color(0xFFE5E7EB)
    val ShadowColor = Color(0x14000000)
}
