package com.emicalculator.app.core.theme

import androidx.compose.ui.graphics.Color

/**
 * ═══════════════════════════════════════════════════════════════════════════
 *  SINGLE SOURCE OF TRUTH FOR THE ENTIRE APP'S COLOR PALETTE.
 *
 *  Change any color here and it updates across every screen automatically.
 *  Both Dark and Light themes are derived from this one object, so there are
 *  no hardcoded colors scattered throughout the UI.
 * ═══════════════════════════════════════════════════════════════════════════
 */
object AppPalette {

    // ── Brand / Core ────────────────────────────────────────────────────────
    val Primary = Color(0xFF4A8CFF)
    val PrimaryDark = Color(0xFF2E6FD6)
    val OnPrimary = Color(0xFFFFFFFF)

    // ── Surfaces (Dark theme default) ──────────────────────────────────────
    val Background = Color(0xFF07152D)
    val Card = Color(0xFF162640)
    val Surface = Color(0xFF1C2D4A)
    val SurfaceVariant = Color(0xFF243A5E)
    val Outline = Color(0xFF2E4568)

    // ── Semantic ────────────────────────────────────────────────────────────
    val Success = Color(0xFF36D399)
    val Warning = Color(0xFFF7C531)
    val Error = Color(0xFFFF5A5F)

    // ── Text ────────────────────────────────────────────────────────────────
    val TextPrimary = Color(0xFFF2F6FF)
    val TextSecondary = Color(0xFFA9B8D0)
    val TextTertiary = Color(0xFF6C7E9C)

    // ── Accents / Charts ────────────────────────────────────────────────────
    val AccentTeal = Color(0xFF2DD4BF)
    val AccentPurple = Color(0xFFA78BFA)
    val AccentPink = Color(0xFFF472B6)
    val AccentOrange = Color(0xFFFB923C)
    val AccentBlue = Color(0xFF60A5FA)

    // ── Glassmorphism overlays ──────────────────────────────────────────────
    val GlassSurface = Color(0x1AFFFFFF)   // 10% white overlay
    val GlassBorder = Color(0x33FFFFFF)    // 20% white border
    val ShadowColor = Color(0x66000000)
}

/**
 * Light theme palette — overrides only the values that must differ for a
 * bright background. Everything else falls back to [AppPalette].
 */
object LightPalette {
    val Background = Color(0xFFF4F7FC)
    val Card = Color(0xFFFFFFFF)
    val Surface = Color(0xFFF0F4FA)
    val SurfaceVariant = Color(0xFFE4EBF5)
    val Outline = Color(0xFFD5DEEB)

    val TextPrimary = Color(0xFF0B1B33)
    val TextSecondary = Color(0xFF4A5B76)
    val TextTertiary = Color(0xFF7A8AA3)

    val GlassSurface = Color(0x66FFFFFF)
    val GlassBorder = Color(0x33FFFFFF)
    val ShadowColor = Color(0x33000000)
}
