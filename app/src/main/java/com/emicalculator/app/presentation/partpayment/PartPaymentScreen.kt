package com.emicalculator.app.presentation.partpayment

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.core.util.Formatters
import com.emicalculator.app.domain.model.PartPaymentResult
import com.emicalculator.app.domain.usecase.LoanMath
import com.emicalculator.app.presentation.components.EmeraldHeader
import com.emicalculator.app.presentation.components.GlassCard
import com.emicalculator.app.presentation.components.NumberField
import kotlin.math.roundToInt

@Composable
fun PartPaymentScreen(
    onBack: () -> Unit,
    viewModel: PartPaymentViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val result = state.result
    val indian = state.useIndianFormat
    var strategyIndex by remember { mutableIntStateOf(0) } // 0 = Reduce Tenure, 1 = Reduce EMI

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        EmeraldHeader(
            title = "Part Payment",
            subtitle = "See how prepayment cuts your interest",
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
            // Segmented Toggle: Reduce Tenure | Reduce EMI
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Reduce Tenure", "Reduce EMI").forEachIndexed { idx, label ->
                    val selected = strategyIndex == idx
                    Text(
                        text = label,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) AppPalette.Primary else Color.Transparent)
                            .clickable { strategyIndex = idx }
                            .padding(vertical = 10.dp),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Emerald Hero Result Card
            if (result != null && result.isValid) {
                PartPaymentHeroCard(
                    result = result,
                    reduceTenure = strategyIndex == 0,
                    currency = state.currency
                )
            }

            // 2x2 Grid Inputs Card + Part Payment Amount Slider
            GlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Original Loan (${state.currency.symbol})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            NumberField(
                                value = state.originalLoan,
                                onValueChange = viewModel::setOriginalLoan,
                                prefix = "",
                                suffix = "",
                                decimals = 0,
                                minAllowed = 1_000.0,
                                maxAllowed = 1e9,
                                indianGrouping = indian,
                                grouping = true,
                                accent = AppPalette.Primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Interest Rate (%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            NumberField(
                                value = state.rate,
                                onValueChange = viewModel::setRate,
                                prefix = "",
                                suffix = "",
                                decimals = 2,
                                minAllowed = 0.1,
                                maxAllowed = LoanMath.MAX_ANNUAL_RATE,
                                indianGrouping = false,
                                grouping = false,
                                accent = AppPalette.Primary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Orig. Tenure (Yrs)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            NumberField(
                                value = state.tenureYears.toDouble(),
                                onValueChange = { viewModel.setTenureYears(it.roundToInt()) },
                                prefix = "",
                                suffix = "",
                                decimals = 0,
                                minAllowed = 1.0,
                                maxAllowed = 40.0,
                                indianGrouping = false,
                                grouping = false,
                                accent = AppPalette.Primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "EMIs Already Paid",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            NumberField(
                                value = state.emisPaid.toDouble(),
                                onValueChange = { viewModel.setEmisPaid(it.roundToInt()) },
                                prefix = "",
                                suffix = "",
                                decimals = 0,
                                minAllowed = 0.0,
                                maxAllowed = (state.tenureYears * 12 - 1).toDouble(),
                                indianGrouping = false,
                                grouping = false,
                                accent = AppPalette.Primary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Part Payment Amount",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        NumberField(
                            value = state.extraPayment,
                            onValueChange = viewModel::setExtra,
                            prefix = state.currency.symbol,
                            suffix = "",
                            decimals = 0,
                            minAllowed = 0.0,
                            maxAllowed = state.balance.coerceAtLeast(1_000.0),
                            indianGrouping = indian,
                            grouping = true,
                            accent = AppPalette.AccentOrange
                        )
                    }

                    val maxPrepay = state.balance.coerceAtLeast(10_000.0).toFloat()
                    Slider(
                        value = state.extraPayment.toFloat().coerceIn(0f, maxPrepay),
                        onValueChange = { viewModel.setExtra(it.toDouble()) },
                        valueRange = 0f..maxPrepay,
                        colors = SliderDefaults.colors(
                            thumbColor = AppPalette.Primary,
                            activeTrackColor = AppPalette.Primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Remaining Interest: Before vs After
            if (result != null && result.isValid) {
                val afterInterest = if (strategyIndex == 0) result.newTotalInterest else result.reducedEmiTotalInterest
                val beforeInterest = result.originalTotalInterest.coerceAtLeast(1.0)
                val afterFraction = (afterInterest / beforeInterest).toFloat().coerceIn(0f, 1f)

                GlassCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Remaining Interest: Before vs. After",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        InterestProgressRow(
                            label = "Before Part Payment",
                            amount = Formatters.currency(result.originalTotalInterest, state.currency),
                            fraction = 1f,
                            barColor = AppPalette.InterestAmber
                        )
                        InterestProgressRow(
                            label = "After Part Payment",
                            amount = Formatters.currency(afterInterest, state.currency),
                            fraction = afterFraction,
                            barColor = AppPalette.Primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PartPaymentHeroCard(
    result: PartPaymentResult,
    reduceTenure: Boolean,
    currency: com.emicalculator.app.domain.model.Currency
) {
    val saved = if (reduceTenure) result.interestSaved else result.reducedEmiInterestSaved
    val badge = if (reduceTenure) "Tenure Cut" else "EMI Cut"
    val yrs = result.monthsReduced / 12
    val mos = result.monthsReduced % 12
    val tenureReducedText = buildString {
        if (yrs > 0) append("$yrs ${if (yrs == 1) "Yr" else "Yrs"} ")
        append("$mos ${if (mos == 1) "Mo" else "Mos"}")
    }.trim()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(AppPalette.PrimaryDark, AppPalette.Primary, AppPalette.PrimaryMid)
                )
            )
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "TOTAL INTEREST SAVED",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White.copy(alpha = 0.85f)
                )
                Text(
                    badge,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            Text(
                Formatters.currency(saved, currency),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (reduceTenure) "Tenure Reduced" else "New Monthly EMI",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        if (reduceTenure) tenureReducedText else Formatters.currency(result.newEmi, currency),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (reduceTenure) "Monthly EMI (Same)" else "Tenure (Same)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        if (reduceTenure) Formatters.currency(result.originalEmi, currency) else "${result.originalTenureMonths} Mos",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun InterestProgressRow(
    label: String,
    amount: String,
    fraction: Float,
    barColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(amount, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(barColor)
            )
        }
    }
}
