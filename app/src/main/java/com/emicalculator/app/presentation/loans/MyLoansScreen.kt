package com.emicalculator.app.presentation.loans

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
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
import com.emicalculator.app.domain.model.Loan
import com.emicalculator.app.presentation.components.EmptyState
import com.emicalculator.app.presentation.components.GlassCard

@Composable
fun MyLoansScreen(
    onOpenLoan: (Long) -> Unit,
    onOpenCalculator: () -> Unit,
    viewModel: MyLoansViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.loans.isEmpty()) {
        EmptyState(
            icon = Icons.Default.AccountBalance,
            title = "No Saved Loans Yet",
            subtitle = "Calculate and save your first loan to start tracking it.",
            actionLabel = "Open Calculator",
            onAction = onOpenCalculator,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(state.loans, key = { it.id }) { loan ->
                LoanCard(
                    loan = loan,
                    currency = state.settings.currency,
                    onClick = { onOpenLoan(loan.id) },
                    onDelete = { viewModel.deleteLoan(loan) },
                    onMarkPaid = { viewModel.markPaid(loan) }
                )
            }
        }
    }
}

@Composable
private fun LoanCard(
    loan: Loan,
    currency: com.emicalculator.app.domain.model.Currency,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onMarkPaid: () -> Unit
) {
    val progress = (loan.paidEmiCount.toFloat() / loan.tenureMonths.coerceAtLeast(1)).coerceIn(0f, 1f)
    GlassCard {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f).clickable(onClick = onClick)) {
                    Text(loan.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(loan.type.displayName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    Formatters.currencyPrecise(loan.emi, currency),
                    style = MaterialTheme.typography.titleLarge,
                    color = AppPalette.Primary
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = AppPalette.Primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${loan.paidEmiCount}/${loan.tenureMonths} EMIs paid", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Due ${Formatters.date(loan.nextDueDate)}", style = MaterialTheme.typography.bodySmall, color = AppPalette.Warning)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onMarkPaid) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Mark Paid", tint = AppPalette.Success)
                }
                IconButton(onClick = { }) {
                    Icon(Icons.Default.Notifications, contentDescription = "Reminder", tint = AppPalette.Warning)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AppPalette.Error)
                }
            }
        }
    }
}
