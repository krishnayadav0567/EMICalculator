package com.emicalculator.app.presentation.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.emicalculator.app.core.util.Formatters
import com.emicalculator.app.domain.model.CalculatorMode

@Composable
fun CalculatorScreen(
    onNavigateResult: (Double, Double, Int, String) -> Unit,
    onBack: () -> Unit,
    viewModel: CalculatorViewModel = hiltViewModel()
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
            Text("EMI Calculator", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LoanTypeChips(selected = state.loanType, onSelect = viewModel::setLoanType)
            ModeSelector(selected = state.mode, onSelect = viewModel::setMode)

            when (state.mode) {
                CalculatorMode.EMI -> {
                    InputCard("Loan Amount", Formatters.currency(state.amount, state.currency),
                        { viewModel.incrementAmount() }, { viewModel.decrementAmount() })
                    InputCard("Interest Rate", Formatters.percent(state.rate),
                        { viewModel.incrementRate() }, { viewModel.decrementRate() })
                    TenureInput(state, viewModel)
                }
                CalculatorMode.AMOUNT -> {
                    InputCard("Monthly EMI", Formatters.currency(state.emi, state.currency),
                        { viewModel.incrementEmi() }, { viewModel.decrementEmi() })
                    InputCard("Interest Rate", Formatters.percent(state.rate),
                        { viewModel.incrementRate() }, { viewModel.decrementRate() })
                    TenureInput(state, viewModel)
                }
                CalculatorMode.RATE -> {
                    InputCard("Loan Amount", Formatters.currency(state.amount, state.currency),
                        { viewModel.incrementAmount() }, { viewModel.decrementAmount() })
                    InputCard("Monthly EMI", Formatters.currency(state.emi, state.currency),
                        { viewModel.incrementEmi() }, { viewModel.decrementEmi() })
                    TenureInput(state, viewModel)
                }
                CalculatorMode.TENURE -> {
                    InputCard("Loan Amount", Formatters.currency(state.amount, state.currency),
                        { viewModel.incrementAmount() }, { viewModel.decrementAmount() })
                    InputCard("Interest Rate", Formatters.percent(state.rate),
                        { viewModel.incrementRate() }, { viewModel.decrementRate() })
                    InputCard("Monthly EMI", Formatters.currency(state.emi, state.currency),
                        { viewModel.incrementEmi() }, { viewModel.decrementEmi() })
                }
            }

            Spacer(Modifier.height(8.dp))
        }

        if (result != null) {
            SummaryCard(
                state = state,
                onViewBreakdown = {
                    onNavigateResult(result.principal, result.annualRate, result.tenureMonths, state.mode.name)
                }
            )
        }
    }
}
