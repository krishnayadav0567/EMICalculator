package com.emicalculator.app.presentation.amortization

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.emicalculator.app.core.theme.AppPalette
import com.emicalculator.app.core.util.Formatters
import com.emicalculator.app.domain.model.AmortizationEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun AmortizationScreen(
    onBack: () -> Unit,
    viewModel: AmortizationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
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
            Text("Amortization Schedule", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
            IconButton(onClick = {
                scope.launch {
                    val file = withContext(Dispatchers.IO) {
                        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                        val f = File(dir, "schedule.csv")
                        val csv = buildString {
                            appendLine("Month,EMI,Interest,Principal,Balance")
                            state.schedule.forEach { e ->
                                appendLine("${e.month},${e.emi},${e.interest},${e.principal},${e.balance}")
                            }
                        }
                        f.writeText(csv)
                        f
                    }
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Export Schedule"))
                }
            }) {
                Icon(Icons.Default.FileDownload, contentDescription = "Export", tint = MaterialTheme.colorScheme.onBackground)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::setQuery,
                label = { Text("Search month") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = state.jumpMonth,
                onValueChange = viewModel::setJumpMonth,
                label = { Text("From month") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        TableHeader()
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(state.filtered) { entry ->
                TableRow(entry, state.currency)
            }
        }
    }
}

@Composable
private fun TableHeader() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        listOf("Month", "EMI", "Interest", "Principal", "Balance").forEach { h ->
            Text(h, style = MaterialTheme.typography.labelMedium, color = AppPalette.Primary, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun TableRow(entry: AmortizationEntry, currency: com.emicalculator.app.domain.model.Currency) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("${entry.month}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Text(Formatters.currencyPrecise(entry.emi, currency), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Text(Formatters.currencyPrecise(entry.interest, currency), style = MaterialTheme.typography.bodySmall, color = AppPalette.Error, modifier = Modifier.weight(1f))
        Text(Formatters.currencyPrecise(entry.principal, currency), style = MaterialTheme.typography.bodySmall, color = AppPalette.Success, modifier = Modifier.weight(1f))
        Text(Formatters.currency(entry.balance, currency), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
    }
}
