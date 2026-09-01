package com.emicalculator.app.domain.repository

import com.emicalculator.app.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun updateThemeMode(mode: com.emicalculator.app.core.theme.ThemeMode)
    suspend fun updateCurrency(currency: com.emicalculator.app.domain.model.Currency)
    suspend fun updateNotifications(enabled: Boolean)
    suspend fun updateAds(enabled: Boolean)
    suspend fun setPremiumUnlocked(unlocked: Boolean)
}
