package com.emicalculator.app.presentation.compare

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
import androidx.compose.material.icons.filled.EmojiEvents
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

@Composable
fun CompareScreen(
    onBack: () -> Unit,
    viewModel: CompareViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val comparison = state.comparison

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Text("Compare Loans", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LoanSection("Loan A", state.loanA, state.currency, viewModel::updateA)
            LoanSection("Loan B", state.loanB, state.currency, viewModel::updateB)

            if (comparison != null) {
                SectionHeader(title = "Comparison")
                ComparisonCard(comparison, state.currency)
            }
        }
    }
}

@Composable
private fun LoanSection(
    title: String,
    inputs: LoanInputs,
    currency: com.emicalculator.app.domain.model.Currency,
    onUpdate: ((LoanInputs) -> LoanInputs) -> Unit
) {
    GlassCard {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = AppPalette.Primary)
            InputCard("Loan Amount", Formatters.currency(inputs.amount, currency),
                { onUpdate { it.copy(amount = it.amount + 100000) } },
                { onUpdate { it.copy(amount = (it.amount - 100000).coerceAtLeast(0.0)) } })
            InputCard("Interest Rate", Formatters.percent(inputs.rate),
                { onUpdate { it.copy(rate = it.rate + 0.1) } },
                { onUpdate { it.copy(rate = (it.rate - 0.1).coerceAtLeast(0.1)) } })
            InputCard("Tenure", Formatters.tenure(inputs.tenure),
                { onUpdate { it.copy(tenure = (it.tenure + 12).coerceAtMost(600)) } },
                { onUpdate { it.copy(tenure = (it.tenure - 12).coerceAtLeast(12)) } })
        }
    }
}

@Composable
private fun ComparisonCard(
    comparison: com.emicalculator.app.domain.model.LoanComparison,
    currency: com.emicalculator.app.domain.model.Currency
) {
    GlassCard {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AppPalette.Warning)
                Text(
                    if (comparison.cheaperIsA) "Loan A is cheaper" else "Loan B is cheaper",
                    style = MaterialTheme.typography.titleMedium,
                    color = AppPalette.Warning
                )
            }
            CompareRow("EMI", Formatters.currencyPrecise(comparison.loanA.emi, currency), Formatters.currencyPrecise(comparison.loanB.emi, currency))
            CompareRow("Total Interest", Formatters.currency(comparison.loanA.totalInterest, currency), Formatters.currency(comparison.loanB.totalInterest, currency))
            CompareRow("Total Cost", Formatters.currency(comparison.loanA.totalPayment, currency), Formatters.currency(comparison.loanB.totalPayment, currency))
            CompareRow("Tenure", Formatters.tenure(comparison.loanA.tenureMonths), Formatters.tenure(comparison.loanB.tenureMonths))
        }
    }
}

@Composable
private fun CompareRow(label: String, a: String, b: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(a, style = MaterialTheme.typography.titleSmall, color = AppPalette.Primary)
            Text(b, style = MaterialTheme.typography.titleSmall, color = AppPalette.Error)
        }
    }
}
