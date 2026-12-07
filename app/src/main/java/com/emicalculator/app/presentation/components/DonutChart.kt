package com.emicalculator.app.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.emicalculator.app.core.theme.AppPalette

/**
 * Animated donut chart showing the principal vs interest split, with a
 * center label.
 */
@Composable
fun DonutChart(
    principal: Double,
    interest: Double,
    centerTop: String,
    centerBottom: String,
    modifier: Modifier = Modifier,
    principalColor: Color = AppPalette.Primary,
    interestColor: Color = AppPalette.InterestAmber,
    compact: Boolean = false
) {
    val total = (principal + interest).coerceAtLeast(1.0)
    val principalFraction = (principal / total).toFloat()
    val animated by animateFloatAsState(
        targetValue = principalFraction,
        animationSpec = tween(durationMillis = 900),
        label = "donut"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = size.minDimension * 0.16f, cap = StrokeCap.Butt)
            val inset = stroke.width / 2
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = interestColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
            drawArc(
                color = principalColor,
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                centerTop,
                style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelMedium,
                color = if (compact) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                centerBottom,
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.headlineSmall,
                color = if (compact) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
