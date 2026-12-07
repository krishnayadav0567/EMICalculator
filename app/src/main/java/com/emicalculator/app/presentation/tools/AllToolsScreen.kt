package com.emicalculator.app.presentation.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.presentation.components.EmeraldHeader
import com.emicalculator.app.presentation.components.GlassCard

private data class FinancialToolItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color,
    val onClick: () -> Unit
)

@Composable
fun AllToolsScreen(
    onBack: () -> Unit,
    onCalculate: () -> Unit,
    onCompare: () -> Unit,
    onPartPayment: () -> Unit,
    onEligibility: () -> Unit,
    onFlatVsReducing: () -> Unit,
    onTenureFinder: () -> Unit
) {
    val tools = listOf(
        FinancialToolItem(
            title = "Calculate EMI",
            description = "Home, Car, Personal & Edu loans",
            icon = Icons.Default.Home,
            iconTint = AppPalette.AccentBlue,
            iconBg = AppPalette.AccentBlueSoft,
            onClick = onCalculate
        ),
        FinancialToolItem(
            title = "Compare Loans",
            description = "Find the cheaper loan offer",
            icon = Icons.AutoMirrored.Filled.CompareArrows,
            iconTint = AppPalette.Primary,
            iconBg = AppPalette.PrimarySoft,
            onClick = onCompare
        ),
        FinancialToolItem(
            title = "Part Payment",
            description = "Prepayment savings calculator",
            icon = Icons.Default.CreditCard,
            iconTint = AppPalette.AccentOrange,
            iconBg = AppPalette.AccentOrangeSoft,
            onClick = onPartPayment
        ),
        FinancialToolItem(
            title = "Loan Eligibility",
            description = "Max loan based on your income",
            icon = Icons.Default.Percent,
            iconTint = AppPalette.AccentPurple,
            iconBg = AppPalette.AccentPurpleSoft,
            onClick = onEligibility
        ),
        FinancialToolItem(
            title = "Flat vs Reducing",
            description = "Uncover true effective interest",
            icon = Icons.Default.BarChart,
            iconTint = AppPalette.AccentPink,
            iconBg = AppPalette.AccentPinkSoft,
            onClick = onFlatVsReducing
        ),
        FinancialToolItem(
            title = "Tenure Finder",
            description = "Find payoff time for target EMI",
            icon = Icons.Default.Schedule,
            iconTint = AppPalette.InterestAmber,
            iconBg = AppPalette.AccentAmberSoft,
            onClick = onTenureFinder
        )
    )

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        EmeraldHeader(
            title = "All Financial Tools",
            subtitle = "Smart calculators for every borrowing need",
            onBack = onBack,
            bottomPadding = 20.dp
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tools) { tool ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = tool.onClick)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tool.iconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                tool.icon,
                                contentDescription = tool.title,
                                tint = tool.iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                tool.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                tool.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                minLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}
