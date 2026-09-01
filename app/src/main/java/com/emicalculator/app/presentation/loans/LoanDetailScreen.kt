package com.emicalculator.app.presentation.loans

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.emicalculator.app.presentation.components.GlassCard
import com.emicalculator.app.presentation.components.PrimaryButton
import com.emicalculator.app.presentation.components.SectionHeader
import com.emicalculator.app.presentation.components.StatCard

@Composable
fun LoanDetailScreen(
    onBack: () -> Unit,
    viewModel: LoanDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val loan = state.loan ?: return

    val remaining = (loan.tenureMonths - loan.paidEmiCount).coerceAtLeast(0)
    val progress = (loan.paidEmiCount.toFloat() / loan.tenureMonths.coerceAtLeast(1)).coerceIn(0f, 1f)

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Text(loan.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
            IconButton(onClick = { viewModel.deleteLoan(onBack) }) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AppPalette.Error)
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassCard {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Monthly EMI", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Formatters.currencyPrecise(loan.emi, state.settings.currency), style = MaterialTheme.typography.headlineLarge, color = AppPalette.Success)
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), color = AppPalette.Primary, trackColor = MaterialTheme.colorScheme.surfaceVariant)
                    Text("${loan.paidEmiCount} of ${loan.tenureMonths} EMIs paid", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Icons.Default.CheckCircle, "EMIs Paid", "${loan.paidEmiCount}", Modifier.weight(1f), AppPalette.Success)
                StatCard(Icons.Default.CheckCircle, "EMIs Remaining", "$remaining", Modifier.weight(1f), AppPalette.Warning)
            }

            SectionHeader(title = "Payment History")
            if (state.payments.isEmpty()) {
                Text("No payments recorded yet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                state.payments.take(10).forEach { payment ->
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(Formatters.date(payment.date), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(Formatters.currency(payment.amount, state.settings.currency), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            PrimaryButton(text = "Pay EMI", onClick = viewModel::markPaid, modifier = Modifier.fillMaxWidth())
        }
    }
}
