package com.emicalculator.app.presentation.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.emicalculator.app.domain.usecase.LoanMath
import com.emicalculator.app.presentation.components.EmeraldHeader
import com.emicalculator.app.presentation.components.GlassCard
import com.emicalculator.app.presentation.components.NumberField

@Composable
fun TenureFinderScreen(
    onBack: () -> Unit,
    viewModel: TenureFinderViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val result = state.result
    val indian = state.useIndianFormat

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        EmeraldHeader(
            title = "Tenure Finder",
            subtitle = "Calculate payoff time for your budget EMI",
            onBack = onBack,
            bottomPadding = 20.dp
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Emerald Hero Result Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(AppPalette.PrimaryDark, AppPalette.Primary, AppPalette.PrimaryMid)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        "ESTIMATED LOAN TENURE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    if (result != null) {
                        val years = result.tenureMonths / 12
                        val months = result.tenureMonths % 12
                        val tenureText = buildString {
                            if (years > 0) append("$years ${if (years == 1) "Yr" else "Yrs"} ")
                            append("$months ${if (months == 1) "Mo" else "Mos"}")
                        }.trim()
                        Text(
                            tenureText,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Total Interest",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    Formatters.currency(result.totalInterest, state.currency),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Total Payment",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    Formatters.currency(result.totalPayment, state.currency),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    } else {
                        Text(
                            "EMI too low to cover interest",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            "Increase your target monthly EMI above the monthly interest charge.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Inputs Card
            GlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Loan Amount (${state.currency.symbol})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        NumberField(
                            value = state.loanAmount,
                            onValueChange = viewModel::setLoanAmount,
                            prefix = state.currency.symbol,
                            suffix = "",
                            decimals = 0,
                            minAllowed = 1_000.0,
                            maxAllowed = 1e9,
                            indianGrouping = indian,
                            grouping = true,
                            accent = AppPalette.Primary
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Interest Rate (% p.a.)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        NumberField(
                            value = state.annualRate,
                            onValueChange = viewModel::setAnnualRate,
                            prefix = "",
                            suffix = "%",
                            decimals = 2,
                            minAllowed = 0.1,
                            maxAllowed = LoanMath.MAX_ANNUAL_RATE,
                            indianGrouping = false,
                            grouping = false,
                            accent = AppPalette.Primary
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Target Monthly EMI (${state.currency.symbol})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        NumberField(
                            value = state.targetEmi,
                            onValueChange = viewModel::setTargetEmi,
                            prefix = state.currency.symbol,
                            suffix = "",
                            decimals = 0,
                            minAllowed = 500.0,
                            maxAllowed = 1e8,
                            indianGrouping = indian,
                            grouping = true,
                            accent = AppPalette.Primary
                        )
                    }
                }
            }
        }
    }
}
