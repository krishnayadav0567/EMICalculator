package com.emicalculator.app.presentation.result

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.core.util.Formatters
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.domain.model.EmiResult
import com.emicalculator.app.presentation.components.GlassCard
import com.emicalculator.app.presentation.components.PrimaryButton

@Composable
internal fun LegendRow(result: EmiResult, currency: Currency) {
    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        LegendItem(AppPalette.Primary, "Principal", Formatters.currency(result.principal, currency))
        LegendItem(AppPalette.Error, "Interest", Formatters.currency(result.totalInterest, currency))
    }
}

@Composable
private fun LegendItem(color: Color, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(12.dp).clip(RoundedCornerShape(4.dp)).background(color))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
internal fun SummaryStat(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, color = accent)
        }
    }
}

@Composable
internal fun AmortizationPreview(
    state: ResultUiState,
    onAmortization: (Double, Double, Int) -> Unit,
    result: EmiResult
) {
    GlassCard {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.schedule.take(5).forEach { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Month ${entry.month}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Formatters.currencyPrecise(entry.emi, state.currency), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
            PrimaryButton(
                text = "View Full Schedule",
                onClick = { onAmortization(result.principal, result.annualRate, result.tenureMonths) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
internal fun LoanSummaryCard(result: EmiResult, currency: Currency) {
    GlassCard {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryRow("Monthly EMI", Formatters.currencyPrecise(result.emi, currency))
            SummaryRow("Interest Rate", Formatters.percent(result.annualRate))
            SummaryRow("Tenure", Formatters.tenure(result.tenureMonths))
            SummaryRow("Principal", Formatters.currency(result.principal, currency))
            SummaryRow("Total Interest", Formatters.currency(result.totalInterest, currency))
            SummaryRow("Total Payment", Formatters.currency(result.totalPayment, currency))
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
    }
}
