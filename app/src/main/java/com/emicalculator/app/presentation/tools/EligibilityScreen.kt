package com.emicalculator.app.presentation.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.core.util.Formatters
import com.emicalculator.app.domain.usecase.LoanMath
import com.emicalculator.app.presentation.components.EmeraldButton
import com.emicalculator.app.presentation.components.EmeraldHeader
import com.emicalculator.app.presentation.components.GlassCard
import com.emicalculator.app.presentation.components.NumberField
import com.emicalculator.app.presentation.components.SliderInputContent
import kotlin.math.roundToInt

@Composable
fun EligibilityScreen(
    onBack: () -> Unit,
    onCalculateWithAmount: () -> Unit,
    viewModel: EligibilityViewModel = hiltViewModel()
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
            title = "Loan Eligibility",
            subtitle = "Find your maximum borrowing power",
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
            // Purple-accented Eligibility Result Card
            if (result != null) {
                GlassCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .background(AppPalette.AccentPurple)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "MAXIMUM ELIGIBLE LOAN",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = AppPalette.AccentPurple
                            )
                            Text(
                                Formatters.currency(result.maxEligibleLoan, state.currency),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Max Affordable EMI",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "${Formatters.currency(result.maxMonthlyEmi, state.currency)} / month",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AppPalette.Primary
                                )
                            }
                            EmeraldButton(
                                onClick = {
                                    viewModel.prepareCalculatorPrefill()
                                    onCalculateWithAmount()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "Calculate EMI with this amount",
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
                    }
                }
            }

            // Inputs Card
            GlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SliderInputContent(
                        label = "Monthly Net Income",
                        value = state.monthlyIncome,
                        onValueChange = viewModel::setIncome,
                        sliderRange = 10_000.0..2_000_000.0,
                        prefix = state.currency.symbol,
                        sliderStep = 5_000.0,
                        minAllowed = 1_000.0,
                        maxAllowed = 1e8,
                        indianGrouping = indian
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    SliderInputContent(
                        label = "Existing Monthly EMIs",
                        value = state.existingEmis,
                        onValueChange = viewModel::setExistingEmis,
                        sliderRange = 0.0..500_000.0,
                        prefix = state.currency.symbol,
                        sliderStep = 1_000.0,
                        minAllowed = 0.0,
                        maxAllowed = 1e8,
                        indianGrouping = indian
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Interest (%)",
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
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Tenure (Yrs)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            NumberField(
                                value = state.tenureMonths / 12.0,
                                onValueChange = { viewModel.setTenureMonths((it * 12).roundToInt().coerceIn(1, 360)) },
                                prefix = "",
                                suffix = "",
                                decimals = 0,
                                minAllowed = 1.0,
                                maxAllowed = 30.0,
                                indianGrouping = false,
                                grouping = false,
                                accent = AppPalette.Primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "FOIR (%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            NumberField(
                                value = state.foirPercent,
                                onValueChange = viewModel::setFoir,
                                prefix = "",
                                suffix = "",
                                decimals = 0,
                                minAllowed = 10.0,
                                maxAllowed = 85.0,
                                indianGrouping = false,
                                grouping = false,
                                accent = AppPalette.Primary
                            )
                        }
                    }
                }
            }
        }
    }
}
