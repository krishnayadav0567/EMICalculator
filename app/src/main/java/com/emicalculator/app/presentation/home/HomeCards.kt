package com.emicalculator.app.presentation.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.core.theme.LocalAppColorTheme
import com.emicalculator.app.core.theme.LocalCardCornerStyle
import com.emicalculator.app.core.theme.LocalIsDarkTheme
import com.emicalculator.app.presentation.components.GlassCard

@Composable
fun HeroCard(onCalculate: () -> Unit) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCalculate)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Calculate EMI",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Know your monthly\npayment in seconds",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onCalculate,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppPalette.Primary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        "Get Started",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))
            HeroIllustration(modifier = Modifier.size(104.dp))
        }
    }
}

@Composable
private fun HeroIllustration(modifier: Modifier = Modifier) {
    val theme = LocalAppColorTheme.current
    val isDark = LocalIsDarkTheme.current
    val backdropColor = if (isDark) theme.primary.copy(alpha = 0.16f) else theme.primarySoft
    val roofColor = theme.primary
    val doorColor = theme.primaryLight
    val accentBtnColor = theme.primaryLight

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Theme-tinted backdrop circle
        drawCircle(
            color = backdropColor,
            radius = w * 0.44f,
            center = Offset(w * 0.52f, h * 0.52f)
        )

        // House silhouette on the right
        val housePath = Path().apply {
            moveTo(w * 0.52f, h * 0.44f)
            lineTo(w * 0.72f, h * 0.28f)
            lineTo(w * 0.92f, h * 0.44f)
            close()
        }
        drawPath(housePath, color = roofColor)
        drawRoundRect(
            color = Color(0xFFFFFFFF),
            topLeft = Offset(w * 0.56f, h * 0.44f),
            size = Size(w * 0.32f, h * 0.30f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRect(
            color = doorColor,
            topLeft = Offset(w * 0.68f, h * 0.54f),
            size = Size(w * 0.08f, h * 0.20f)
        )

        // Dark slate calculator tilted slightly on the left
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(w * 0.14f, h * 0.20f),
            size = Size(w * 0.42f, h * 0.56f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        // Calculator screen
        drawRoundRect(
            color = Color(0xFF93C5FD),
            topLeft = Offset(w * 0.19f, h * 0.26f),
            size = Size(w * 0.32f, h * 0.14f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Calculator buttons grid
        val cols = 3
        val rows = 3
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val bx = w * (0.20f + c * 0.105f)
                val by = h * (0.45f + r * 0.09f)
                drawRoundRect(
                    color = if (r == 2 && c == 2) accentBtnColor else Color(0xFF64748B),
                    topLeft = Offset(bx, by),
                    size = Size(w * 0.075f, h * 0.065f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }

        // Gold coins stack in front
        for (i in 0..3) {
            val cy = h * (0.76f - i * 0.065f)
            drawOval(
                color = Color(0xFFD97706),
                topLeft = Offset(w * 0.42f, cy),
                size = Size(w * 0.28f, h * 0.09f)
            )
            drawOval(
                color = Color(0xFFFBBF24),
                topLeft = Offset(w * 0.42f, cy - 2f),
                size = Size(w * 0.28f, h * 0.075f)
            )
        }
    }
}

@Composable
fun TrackLoansPromoCard(onTryNow: () -> Unit) {
    val theme = LocalAppColorTheme.current
    val isDark = LocalIsDarkTheme.current
    val cardRadius = LocalCardCornerStyle.current.radiusDp
    val shape = RoundedCornerShape(cardRadius)

    val bgBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(theme.primaryDark.copy(alpha = 0.28f), theme.primary.copy(alpha = 0.14f))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(theme.primarySoft, theme.primarySoft.copy(alpha = 0.7f))
        )
    }
    val borderColor = if (isDark) theme.primary.copy(alpha = 0.35f) else theme.primary.copy(alpha = 0.22f)
    val iconBoxBg = if (isDark) theme.primary.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.85f)
    val titleColor = if (isDark) MaterialTheme.colorScheme.onSurface else theme.primaryDark
    val subtitleColor = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else theme.primary

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isDark) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent)
            .background(bgBrush)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onTryNow)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBoxBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.TrendingUp,
                    contentDescription = null,
                    tint = theme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Track Your Loans",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = titleColor
                )
                Text(
                    "Keep a record of all your loans",
                    style = MaterialTheme.typography.bodySmall,
                    color = subtitleColor
                )
            }
            Button(
                onClick = onTryNow,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) theme.primary else theme.primaryDark,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    "Try Now",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun SavedLoanCard(
    loan: com.emicalculator.app.domain.model.Loan,
    currency: com.emicalculator.app.domain.model.Currency,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppPalette.PrimarySoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.AccountBalance,
                    contentDescription = null,
                    tint = AppPalette.Primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    loan.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "${loan.paidEmiCount}/${loan.tenureMonths} EMIs paid",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                com.emicalculator.app.core.util.Formatters.currency(loan.emi, currency),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = AppPalette.Primary
            )
        }
    }
}
