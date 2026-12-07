package com.emicalculator.app.domain.repository

import com.emicalculator.app.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun updateThemeMode(mode: com.emicalculator.app.core.theme.ThemeMode)
    suspend fun updateColorTheme(theme: com.emicalculator.app.core.theme.AppColorTheme)
    suspend fun updateCardCornerStyle(style: com.emicalculator.app.core.theme.CardCornerStyle)
    suspend fun updateCurrency(currency: com.emicalculator.app.domain.model.Currency)
    suspend fun updateIndianNumberFormat(useIndian: Boolean)
    suspend fun updateDefaultTenureInYears(inYears: Boolean)
    suspend fun updateNotifications(enabled: Boolean)
    suspend fun updateAds(enabled: Boolean)
    suspend fun setPremiumUnlocked(unlocked: Boolean)
    suspend fun resetDefaults()
}
