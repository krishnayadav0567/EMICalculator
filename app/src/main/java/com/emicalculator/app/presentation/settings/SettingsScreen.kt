package com.emicalculator.app.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import com.emicalculator.app.core.theme.ThemeMode
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.presentation.components.GlassCard
import com.emicalculator.app.presentation.components.SectionHeader

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Settings", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        }

        item { SectionHeader(title = "Theme") }
        item {
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = mode == settings.themeMode
                        Text(
                            mode.name.lowercase().replaceFirstChar { it.uppercase() },
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.setThemeMode(mode) }
                                .padding(vertical = 12.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) AppPalette.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }

        item { SectionHeader(title = "Currency") }
        item {
            GlassCard {
                Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                    Currency.entries.forEach { currency ->
                        val selected = currency == settings.currency
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { viewModel.setCurrency(currency) }.padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${currency.code} (${currency.symbol})", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            if (selected) Text("✓", color = AppPalette.Primary)
                        }
                    }
                }
            }
        }

        item { SectionHeader(title = "Notifications") }
        item { SettingToggle("EMI Reminders", settings.notificationsEnabled) { viewModel.setNotifications(it) } }

        item { SectionHeader(title = "Ads") }
        item { SettingToggle("Show Ads", settings.adsEnabled) { viewModel.setAds(it) } }

        item { SectionHeader(title = "Premium") }
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(if (settings.premiumUnlocked) "Premium Unlocked" else "Remove Ads Forever", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(if (settings.premiumUnlocked) "Enjoy the full experience" else "One-time purchase", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (!settings.premiumUnlocked) {
                        Text("Unlock", modifier = Modifier.clickable { viewModel.unlockPremium() }.padding(8.dp), style = MaterialTheme.typography.labelLarge, color = AppPalette.Warning)
                    }
                }
            }
        }

        item { SectionHeader(title = "Backup & Restore") }
        item { BackupRestoreCard(viewModel) }

        item { SectionHeader(title = "About") }
        item {
            GlassCard {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AboutRow("App Version", "1.0.0")
                    AboutRow("Privacy Policy", "→")
                    AboutRow("Rate App", "→")
                    AboutRow("Share App", "→")
                    AboutRow("Contact Support", "→")
                }
            }
        }
    }
}
