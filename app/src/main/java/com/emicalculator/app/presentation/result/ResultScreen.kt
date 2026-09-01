package com.emicalculator.app.presentation.result

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.core.util.Formatters
import com.emicalculator.app.presentation.components.DonutChart
import com.emicalculator.app.presentation.components.GlassCard
import com.emicalculator.app.presentation.components.SectionHeader

@Composable
fun ResultScreen(
    onBack: () -> Unit,
    onAmortization: (Double, Double, Int) -> Unit,
    viewModel: ResultViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val result = state.result ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Text("EMI Result", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
            IconButton(onClick = {
                scope.launch {
                    val file = viewModel.exportPdf()
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Export PDF"))
                }
            }) {
                Icon(Icons.Default.FileDownload, contentDescription = "Export PDF", tint = MaterialTheme.colorScheme.onBackground)
            }
            IconButton(onClick = {
                val text = "EMI: ${Formatters.currencyPrecise(result.emi, state.currency)}\n" +
                    "Principal: ${Formatters.currency(result.principal, state.currency)}\n" +
                    "Interest: ${Formatters.currency(result.totalInterest, state.currency)}\n" +
                    "Tenure: ${Formatters.tenure(result.tenureMonths)}"
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                context.startActivity(Intent.createChooser(intent, "Share Result"))
            }) {
                Icon(Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.onBackground)
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DonutChart(
                        principal = result.principal,
                        interest = result.totalInterest,
                        centerTop = "Monthly EMI",
                        centerBottom = Formatters.currencyPrecise(result.emi, state.currency),
                        modifier = Modifier.size(220.dp)
                    )
                    LegendRow(result, state.currency)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryStat("Principal", Formatters.currency(result.principal, state.currency), AppPalette.Primary, Modifier.weight(1f))
                SummaryStat("Interest", Formatters.currency(result.totalInterest, state.currency), AppPalette.Error, Modifier.weight(1f))
            }
            SummaryStat("Total Payment", Formatters.currency(result.totalPayment, state.currency), AppPalette.Success, Modifier.fillMaxWidth())

            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(if (state.saved) "Loan Saved" else "Save this loan", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text("Track it in My Loans", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { viewModel.saveLoan("Loan ${Formatters.date(System.currentTimeMillis())}", state.loanType) }) {
                        Icon(Icons.Default.Save, contentDescription = "Save", tint = if (state.saved) AppPalette.Success else AppPalette.Primary)
                    }
                }
            }

            SectionHeader(title = "Amortization Schedule")
            AmortizationPreview(state, onAmortization, result)

            SectionHeader(title = "Loan Summary")
            LoanSummaryCard(result, state.currency)
        }
    }
}
