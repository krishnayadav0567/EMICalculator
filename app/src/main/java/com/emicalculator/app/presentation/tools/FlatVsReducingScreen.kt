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
import kotlin.math.roundToInt

@Composable
fun FlatVsReducingScreen(
    onBack: () -> Unit,
    viewModel: FlatVsReducingViewModel = hiltViewModel()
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
            title = "Flat vs Reducing Rate",
            subtitle = "Discover the real cost of flat-rate loans",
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
            if (result != null) {
                GlassCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Pink/Rose effective rate banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(AppPalette.AccentPinkSoft)
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "Effective Reducing Rate of ${Formatters.percent(state.rate)} Flat",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color(0xFF9D174D)
                                )
                                Text(
                                    "${Formatters.percent(state.effectiveReducingRate)} p.a.",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color(0xFF831843)
                                )
                                Text(
                                    "Flat rate costs ${Formatters.currency(result.interestSavedWithReducing, state.currency)} extra interest!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF9D174D)
                                )
                            }
                        }

                        // Side-by-side comparison boxes
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        "FLAT RATE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "${Formatters.currency(result.flatEmi, state.currency)}/mo",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        "Int: ${Formatters.compact(result.flatTotalInterest, state.currency)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AppPalette.PrimarySoft)
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        "REDUCING RATE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = AppPalette.Primary
                                    )
                                    Text(
                                        "${Formatters.currency(result.reducingEmi, state.currency)}/mo",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = AppPalette.PrimaryDark
                                    )
                                    Text(
                                        "Int: ${Formatters.compact(result.reducingTotalInterest, state.currency)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AppPalette.Primary
                                    )
                                }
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
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Loan Amount (${state.currency.symbol})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        NumberField(
                            value = state.amount,
                            onValueChange = viewModel::setAmount,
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Tenure (Years)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            NumberField(
                                value = state.tenureMonths / 12.0,
                                onValueChange = { viewModel.setTenureMonths((it * 12).roundToInt().coerceIn(1, 600)) },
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
                    }
                }
            }
        }
    }
}
