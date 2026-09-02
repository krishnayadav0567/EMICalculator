package com.emicalculator.app.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Payments
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.core.util.Formatters
import com.emicalculator.app.presentation.components.BannerAd
import com.emicalculator.app.presentation.components.SectionHeader
import com.emicalculator.app.presentation.components.StatCard

@Composable
fun HomeScreen(
    onCalculate: () -> Unit,
    onPartPayment: () -> Unit,
    onCompare: () -> Unit,
    onOpenLoan: (Long) -> Unit,
    onViewAllLoans: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { HeroCard(onCalculate = onCalculate) }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction(Icons.Default.Calculate, "Calculate EMI", onCalculate, Modifier.weight(1f), AppPalette.Primary)
                QuickAction(Icons.Default.Payments, "Part Payment", onPartPayment, Modifier.weight(1f), AppPalette.AccentTeal)
                QuickAction(Icons.AutoMirrored.Filled.CompareArrows, "Compare Loans", onCompare, Modifier.weight(1f), AppPalette.AccentPurple)
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    label = "Saved Loans",
                    value = "${state.savedLoans.size}",
                    modifier = Modifier.weight(1f),
                    accent = AppPalette.AccentOrange
                )
                StatCard(
                    icon = Icons.Default.Payments,
                    label = "Monthly EMI",
                    value = Formatters.compact(state.savedLoans.sumOf { it.emi }, state.settings.currency),
                    modifier = Modifier.weight(1f),
                    accent = AppPalette.Success
                )
            }
        }

        if (state.recentCalculations.isNotEmpty()) {
            item { SectionHeader(title = "Recent Calculations") }
            items(state.recentCalculations.size) { index ->
                RecentCalculationCard(state.recentCalculations[index], state.settings.currency)
            }
        }

        if (state.savedLoans.isNotEmpty()) {
            item { SectionHeader(title = "Saved Loans") }
            items(state.savedLoans.size) { index ->
                val loan = state.savedLoans[index]
                SavedLoanCard(loan, state.settings.currency, onClick = { onOpenLoan(loan.id) })
            }
        }

        item { BannerAd(enabled = state.settings.adsEnabled && !state.settings.premiumUnlocked) }

        if (state.settings.adsEnabled && !state.settings.premiumUnlocked) {
            item { RemoveAdsCard() }
        }
    }
}
