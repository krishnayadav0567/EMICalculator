package com.emicalculator.app.presentation.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.core.util.Formatters
import com.emicalculator.app.domain.model.CalculatorMode
import com.emicalculator.app.presentation.components.GlassCard
import com.emicalculator.app.presentation.components.PrimaryButton
import com.emicalculator.app.presentation.components.Stepper

@Composable
internal fun TenureInput(state: CalculatorState, viewModel: CalculatorViewModel) {
    GlassCard {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Loan Tenure", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Stepper(
                    value = if (state.useYears) Formatters.tenure(state.tenureMonths) else "${state.tenureMonths} months",
                    onIncrement = viewModel::incrementTenure,
                    onDecrement = viewModel::decrementTenure
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                UnitToggle("Years", state.useYears) { viewModel.toggleUnit() }
                UnitToggle("Months", !state.useYears) { viewModel.toggleUnit() }
            }
        }
    }
}

@Composable
private fun UnitToggle(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) AppPalette.Primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        style = MaterialTheme.typography.labelMedium,
        color = if (selected) AppPalette.Primary else MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
internal fun SummaryCard(state: CalculatorState, onViewBreakdown: () -> Unit) {
    val result = state.result ?: return
    GlassCard(modifier = Modifier.padding(16.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                when (state.mode) {
                    CalculatorMode.EMI -> "Monthly EMI"
                    CalculatorMode.AMOUNT -> "Loan Amount"
                    CalculatorMode.RATE -> "Interest Rate"
                    CalculatorMode.TENURE -> "Loan Tenure"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                when (state.mode) {
                    CalculatorMode.EMI -> Formatters.currencyPrecise(result.emi, state.currency)
                    CalculatorMode.AMOUNT -> Formatters.currency(result.principal, state.currency)
                    CalculatorMode.RATE -> Formatters.percent(result.annualRate)
                    CalculatorMode.TENURE -> Formatters.tenure(result.tenureMonths)
                },
                style = MaterialTheme.typography.headlineLarge,
                color = AppPalette.Success
            )
            PrimaryButton(text = "View Full Breakdown", onClick = onViewBreakdown, modifier = Modifier.fillMaxWidth())
        }
    }
}
