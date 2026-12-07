package com.emicalculator.app.presentation.calculator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TableRows
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.core.util.Formatters
import com.emicalculator.app.domain.model.EmiResult
import com.emicalculator.app.domain.usecase.LoanMath
import com.emicalculator.app.presentation.components.DonutChart
import com.emicalculator.app.presentation.components.EmeraldButton
import com.emicalculator.app.presentation.components.EmeraldHeader
import com.emicalculator.app.presentation.components.GlassCard
import com.emicalculator.app.presentation.components.SliderInputContent
import kotlin.math.roundToInt

@Composable
fun CalculatorScreen(
    onNavigateAmortization: (Double, Double, Int) -> Unit,
    onNavigateLoans: () -> Unit,
    onBack: () -> Unit,
    viewModel: CalculatorViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val result = state.result
    val limits = state.loanType.limits
    val indian = state.useIndianFormat
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            EmeraldHeader(
                title = "Calculate EMI",
                subtitle = "Instant monthly payment breakdown",
                onBack = onBack,
                bottomPadding = 16.dp,
                trailing = {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .clickable(onClick = viewModel::reset),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Reset",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LoanTypeChips(selected = state.loanType, onSelect = viewModel::setLoanType)

                if (result != null) {
                    LiveEmiResultCard(result = result, state = state)
                }

                // Unified Inputs Card
                GlassCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SliderInputContent(
                            label = "Loan Amount",
                            value = state.amount,
                            onValueChange = viewModel::setAmount,
                            sliderRange = limits.amountRange,
                            prefix = state.currency.symbol,
                            decimals = 0,
                            sliderStep = 10_000.0,
                            minAllowed = 1_000.0,
                            maxAllowed = 1e9,
                            minLabel = Formatters.compact(limits.amountRange.start, state.currency),
                            maxLabel = Formatters.compact(limits.amountRange.endInclusive, state.currency),
                            indianGrouping = indian
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                        SliderInputContent(
                            label = "Interest Rate (% p.a.)",
                            value = state.rate,
                            onValueChange = viewModel::setRate,
                            sliderRange = 1.0..24.0,
                            suffix = "%",
                            decimals = 2,
                            sliderStep = 0.1,
                            minAllowed = 0.0,
                            maxAllowed = LoanMath.MAX_ANNUAL_RATE,
                            minLabel = "1%",
                            maxLabel = "24%",
                            grouping = false
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                        val displayTenure = if (state.useYears) (state.tenureMonths / 12.0) else state.tenureMonths.toDouble()
                        val maxTenure = if (state.useYears) limits.maxTenureYears.toDouble() else (limits.maxTenureYears * 12).toDouble()
                        SliderInputContent(
                            label = "Loan Tenure",
                            value = displayTenure,
                            onValueChange = { v ->
                                val months = if (state.useYears) (v * 12).roundToInt() else v.roundToInt()
                                viewModel.setTenureMonths(months.coerceIn(1, limits.maxTenureYears * 12))
                            },
                            sliderRange = 1.0..maxTenure,
                            decimals = 0,
                            sliderStep = 1.0,
                            minAllowed = 1.0,
                            maxAllowed = maxTenure,
                            minLabel = if (state.useYears) "1 Yr" else "1 Mo",
                            maxLabel = if (state.useYears) "${limits.maxTenureYears} Yrs" else "${limits.maxTenureYears * 12} Mos",
                            grouping = false,
                            headerExtra = {
                                YrMoToggle(
                                    useYears = state.useYears,
                                    onSelect = viewModel::setUseYears
                                )
                            }
                        )
                    }
                }

                if (result != null) {
                    EmeraldButton(
                        onClick = {
                            onNavigateAmortization(result.principal, result.annualRate, result.tenureMonths)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.TableRows,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "View Amortization Schedule",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = viewModel::saveCalculation,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            Icon(
                                Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Save Calculation",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.trackThisLoan()
                                onNavigateLoans()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AppPalette.Primary.copy(alpha = 0.4f)),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                tint = AppPalette.Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Track This Loan",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = AppPalette.Primary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun LiveEmiResultCard(result: EmiResult, state: CalculatorState) {
    val total = result.totalPayment.coerceAtLeast(1.0)
    val principalPct = ((result.principal / total) * 100).roundToInt()
    val tenureSubtitle = if (result.tenureMonths >= 12 && result.tenureMonths % 12 == 0) {
        "${result.tenureMonths / 12} Years"
    } else {
        "${result.tenureMonths} Months"
    }

    GlassCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "MONTHLY EMI",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        Formatters.currencyPrecise(result.emi, state.currency),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = AppPalette.Primary
                    )
                    Text(
                        "For $tenureSubtitle @ ${Formatters.percent(result.annualRate)} p.a.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                DonutChart(
                    principal = result.principal,
                    interest = result.totalInterest,
                    centerTop = "$principalPct%",
                    centerBottom = "Principal",
                    modifier = Modifier.size(86.dp),
                    principalColor = AppPalette.Primary,
                    interestColor = AppPalette.InterestAmber,
                    compact = true
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BreakdownStat(
                    dotColor = AppPalette.Primary,
                    label = "Principal",
                    value = Formatters.currency(result.principal, state.currency)
                )
                BreakdownStat(
                    dotColor = AppPalette.InterestAmber,
                    label = "Interest",
                    value = Formatters.currency(result.totalInterest, state.currency)
                )
                BreakdownStat(
                    dotColor = null,
                    label = "Total Payable",
                    value = Formatters.currency(result.totalPayment, state.currency)
                )
            }
        }
    }
}

@Composable
private fun BreakdownStat(dotColor: Color?, label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            value,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun YrMoToggle(useYears: Boolean, onSelect: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        listOf(true to "Yr", false to "Mo").forEach { (isYr, label) ->
            val selected = useYears == isYr
            Text(
                text = label,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selected) AppPalette.Primary else Color.Transparent)
                    .clickable { onSelect(isYr) }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
