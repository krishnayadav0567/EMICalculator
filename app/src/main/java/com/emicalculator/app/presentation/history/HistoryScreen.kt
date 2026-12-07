package com.emicalculator.app.presentation.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.core.util.Formatters
import com.emicalculator.app.domain.model.Calculation
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.domain.model.LoanType
import com.emicalculator.app.presentation.components.BannerAd
import com.emicalculator.app.presentation.components.EmeraldHeader
import com.emicalculator.app.presentation.components.EmptyState
import com.emicalculator.app.presentation.components.GlassCard
import com.emicalculator.app.presentation.home.loanTypeIcon

@Composable
fun HistoryScreen(
    onOpenCalculator: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val filterTypes: List<LoanType?> = listOf(null, LoanType.HOME, LoanType.CAR, LoanType.PERSONAL, LoanType.EDUCATION)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        EmeraldHeader(
            title = "History",
            subtitle = "Tap any item to reload in calculator",
            bottomPadding = 28.dp,
            trailing = {
                if (state.calculations.isNotEmpty()) {
                    Text(
                        "Clear All",
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.2f))
                            .clickable(onClick = viewModel::clearAll)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        )

        // Filter Chips overlapping/below header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-14).dp)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filterTypes.forEach { type ->
                val selected = state.selectedType == type
                val label = type?.displayName ?: "All"
                Text(
                    text = label,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) AppPalette.Primary else MaterialTheme.colorScheme.surfaceContainer)
                        .clickable { viewModel.setSelectedType(type) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (state.filtered.isEmpty()) {
            EmptyState(
                icon = Icons.Default.History,
                title = "No History",
                subtitle = "Your saved EMI calculations will appear here.",
                actionLabel = "Open Calculator",
                onAction = onOpenCalculator,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.filtered, key = { it.id }) { calc ->
                    HistoryItemCard(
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
private fun HistoryItemCard(
    calc: Calculation,
    currency: Currency,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppPalette.PrimarySoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    loanTypeIcon(calc.loanType),
                    contentDescription = null,
                    tint = AppPalette.Primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "${calc.loanType.displayName} Loan",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "${Formatters.date(calc.timestamp)} • ${Formatters.compact(calc.principal, currency)}\n@ ${Formatters.percent(calc.annualRate)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    Formatters.currencyPrecise(calc.emi, currency),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = AppPalette.Primary
                )
                Text(
                    "Monthly EMI",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
