package com.emicalculator.app.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Centralized shapes. Cards = 24dp, buttons = 20dp per design spec.
 */
object AppShapes {
    val CardCorner = 24.dp
    val ButtonCorner = 20.dp
    val InputCorner = 16.dp
    val SheetCorner = 28.dp
}

val AppShape = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(AppShapes.ButtonCorner),
    large = RoundedCornerShape(AppShapes.CardCorner),
    extraLarge = RoundedCornerShape(AppShapes.SheetCorner)
)
