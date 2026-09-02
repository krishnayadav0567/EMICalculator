package com.emicalculator.app.presentation.partpayment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.core.util.Formatters
import com.emicalculator.app.presentation.calculator.InputCard
import com.emicalculator.app.presentation.components.GlassCard
import com.emicalculator.app.presentation.components.SectionHeader
import com.emicalculator.app.presentation.components.StatCard

@Composable
fun PartPaymentScreen(
    onBack: () -> Unit,
    viewModel: PartPaymentViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val result = state.result

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Text("Part Payment", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            InputCard("Outstanding Balance", Formatters.currency(state.balance, state.currency),
                { viewModel.setBalance(state.balance + 100000) }, { viewModel.setBalance((state.balance - 100000).coerceAtLeast(0.0)) })
            InputCard("Interest Rate", Formatters.percent(state.rate),
                { viewModel.setRate(state.rate + 0.1) }, { viewModel.setRate((state.rate - 0.1).coerceAtLeast(0.1)) })
            InputCard("Current EMI", Formatters.currency(state.emi, state.currency),
                { viewModel.setEmi(state.emi + 1000) }, { viewModel.setEmi((state.emi - 1000).coerceAtLeast(0.0)) })
            InputCard("Extra Payment", Formatters.currency(state.extraPayment, state.currency),
                { viewModel.setExtra(state.extraPayment + 50000) }, { viewModel.setExtra((state.extraPayment - 50000).coerceAtLeast(0.0)) })

            if (result != null) {
                SectionHeader(title = "Savings Analysis")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(Icons.AutoMirrored.Filled.TrendingDown, "Interest Saved", Formatters.currency(result.interestSaved, state.currency), Modifier.weight(1f), AppPalette.Success)
                    StatCard(Icons.Default.Schedule, "Months Reduced", "${result.monthsReduced}", Modifier.weight(1f), AppPalette.Warning)
                }
                GlassCard {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("New Tenure", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(Formatters.tenure(result.newTenureMonths), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("New EMI", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(Formatters.currencyPrecise(result.newEmi, state.currency), style = MaterialTheme.typography.titleSmall, color = AppPalette.Success)
                        }
                    }
                }
            }
        }
    }
}
