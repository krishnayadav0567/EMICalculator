package com.emicalculator.app.presentation.compare

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.core.util.Formatters
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.domain.model.LoanComparison
import com.emicalculator.app.domain.usecase.LoanMath
import com.emicalculator.app.presentation.components.EmeraldHeader
import com.emicalculator.app.presentation.components.GlassCard
import com.emicalculator.app.presentation.components.NumberField
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun CompareScreen(
    onBack: () -> Unit,
    viewModel: CompareViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val comparison = state.comparison

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        EmeraldHeader(
            title = "Compare Loans",
            subtitle = "Side-by-side loan offer analysis",
            onBack = onBack,
            bottomPadding = 20.dp
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (comparison != null) {
                WinnerBannerCard(comparison = comparison, currency = state.currency)
            }

            // Side-by-side Loan A & Loan B input cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CompactLoanCard(
                    title = "LOAN A",
                    accentColor = AppPalette.AccentBlue,
                    inputs = state.loanA,
                    currency = state.currency,
                    onUpdate = viewModel::updateA,
                    modifier = Modifier.weight(1f)
                )
                CompactLoanCard(
                    title = "LOAN B",
                    accentColor = AppPalette.Primary,
                    inputs = state.loanB,
                    currency = state.currency,
                    onUpdate = viewModel::updateB,
                    modifier = Modifier.weight(1f)
                )
            }

            if (comparison != null) {
                DetailedComparisonCard(comparison = comparison, currency = state.currency)
            }
        }
    }
}

@Composable
private fun WinnerBannerCard(comparison: LoanComparison, currency: Currency) {
    val winnerLabel = if (comparison.cheaperIsA) "Loan A" else "Loan B"
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(AppPalette.PrimaryDark, AppPalette.Primary, AppPalette.PrimaryMid)
                )
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "BEST OPTION",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White.copy(alpha = 0.85f)
                )
                Text(
                    "$winnerLabel saves you ${Formatters.currency(comparison.totalDifference, currency)}!",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
                Text(
                    "Lower total payable over full tenure",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactLoanCard(
    title: String,
    accentColor: Color,
    inputs: LoanInputs,
    currency: Currency,
    onUpdate: ((LoanInputs) -> LoanInputs) -> Unit,
    modifier: Modifier = Modifier
) {
    val indian = currency == Currency.INR
    GlassCard(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(accentColor)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        title,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = accentColor
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Amount (${currency.symbol})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    NumberField(
                        value = inputs.amount,
                        onValueChange = { v -> onUpdate { it.copy(amount = v) } },
                        prefix = "",
                        suffix = "",
                        decimals = 0,
                        minAllowed = 1_000.0,
                        maxAllowed = 1e9,
                        indianGrouping = indian,
                        grouping = true,
                        accent = accentColor
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Interest (% p.a.)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    NumberField(
                        value = inputs.rate,
                        onValueChange = { v -> onUpdate { it.copy(rate = v) } },
                        prefix = "",
                        suffix = "",
                        decimals = 2,
                        minAllowed = 0.0,
                        maxAllowed = LoanMath.MAX_ANNUAL_RATE,
                        indianGrouping = false,
                        grouping = false,
                        accent = accentColor
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Tenure (Years)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    NumberField(
                        value = (inputs.tenure / 12.0),
                        onValueChange = { yrs -> onUpdate { it.copy(tenure = (yrs * 12).roundToInt().coerceIn(1, 600)) } },
                        prefix = "",
                        suffix = "",
                        decimals = 0,
                        minAllowed = 1.0,
                        maxAllowed = 50.0,
                        indianGrouping = false,
                        grouping = false,
                        accent = accentColor
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailedComparisonCard(comparison: LoanComparison, currency: Currency) {
    GlassCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "DETAILED COMPARISON",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ComparisonRow(
                label = "Monthly EMI",
                valueA = Formatters.currencyPrecise(comparison.loanA.emi, currency),
                valueB = Formatters.currencyPrecise(comparison.loanB.emi, currency),
                aIsBetter = comparison.loanA.emi <= comparison.loanB.emi,
                savings = Formatters.currencyPrecise(abs(comparison.loanA.emi - comparison.loanB.emi), currency)
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            ComparisonRow(
                label = "Total Interest",
                valueA = Formatters.currency(comparison.loanA.totalInterest, currency),
                valueB = Formatters.currency(comparison.loanB.totalInterest, currency),
                aIsBetter = comparison.loanA.totalInterest <= comparison.loanB.totalInterest,
                savings = Formatters.currency(abs(comparison.loanA.totalInterest - comparison.loanB.totalInterest), currency)
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            ComparisonRow(
                label = "Total Payable",
                valueA = Formatters.currency(comparison.loanA.totalPayment, currency),
                valueB = Formatters.currency(comparison.loanB.totalPayment, currency),
                aIsBetter = comparison.loanA.totalPayment <= comparison.loanB.totalPayment,
                savings = Formatters.currency(comparison.totalDifference, currency)
            )
        }
    }
}

@Composable
private fun ComparisonRow(
    label: String,
    valueA: String,
    valueB: String,
    aIsBetter: Boolean,
    savings: String
) {
    val winner = if (aIsBetter) "A" else "B"
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "$winner saves $savings",
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(AppPalette.PrimarySoft)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = AppPalette.Primary
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "A: $valueA",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (aIsBetter) AppPalette.Primary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                "B: $valueB",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (!aIsBetter) AppPalette.Primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
