package com.emicalculator.app.presentation.history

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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.emicalculator.app.domain.model.Calculation
import com.emicalculator.app.presentation.components.BannerAd
import com.emicalculator.app.presentation.components.EmptyState
import com.emicalculator.app.presentation.components.GlassCard

@Composable
fun HistoryScreen(
    onOpenCalculator: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::setQuery,
                label = { Text("Search history") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            IconButton(onClick = viewModel::clearAll) {
                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear all", tint = AppPalette.Error)
            }
        }

        if (state.filtered.isEmpty()) {
            EmptyState(
                icon = Icons.Default.Delete,
                title = "No History",
                subtitle = "Your calculations will appear here.",
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.filtered, key = { it.id }) { calc ->
                    HistoryItem(
                        calc = calc,
                        currency = state.settings.currency,
                        onClick = {
                            viewModel.openInCalculator(calc)
                            onOpenCalculator()
                        },
                        onDelete = { viewModel.delete(calc) }
                    )
                }
                item { BannerAd(enabled = state.settings.adsEnabled && !state.settings.premiumUnlocked) }
            }
        }
    }
}

@Composable
private fun HistoryItem(
    calc: Calculation,
    currency: com.emicalculator.app.domain.model.Currency,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${calc.loanType.displayName} • ${calc.mode.displayName}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(Formatters.dateTime(calc.timestamp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("EMI ${Formatters.currencyPrecise(calc.emi, currency)} • ${Formatters.tenure(calc.tenureMonths)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(Formatters.currencyPrecise(calc.emi, currency), style = MaterialTheme.typography.titleLarge, color = AppPalette.Success)
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AppPalette.Error)
                }
            }
        }
    }
}
