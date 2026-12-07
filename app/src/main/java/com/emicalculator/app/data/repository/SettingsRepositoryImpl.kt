package com.emicalculator.app.data.repository

import com.emicalculator.app.core.theme.ThemeMode
import com.emicalculator.app.data.local.AppDatabase
import com.emicalculator.app.data.local.toDomain
import com.emicalculator.app.data.local.toEntity
import com.emicalculator.app.domain.model.AppSettings
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val db: AppDatabase
) : SettingsRepository {

    private val dao = db.settingsDao()

    override val settings: Flow<AppSettings> =
        dao.observe().map { it?.toDomain() ?: AppSettings() }

    private suspend fun update(transform: (AppSettings) -> AppSettings) {
        val current = dao.get()?.toDomain() ?: AppSettings()
        dao.upsert(transform(current).toEntity())
    }

    override suspend fun updateThemeMode(mode: ThemeMode) = update { it.copy(themeMode = mode) }

    override suspend fun updateColorTheme(theme: com.emicalculator.app.core.theme.AppColorTheme) =
        update { it.copy(colorTheme = theme) }

    override suspend fun updateCardCornerStyle(style: com.emicalculator.app.core.theme.CardCornerStyle) =
        update { it.copy(cardCornerStyle = style) }

    override suspend fun updateCurrency(currency: Currency) = update { it.copy(currency = currency) }

    override suspend fun updateIndianNumberFormat(useIndian: Boolean) =
        update { it.copy(useIndianNumberFormat = useIndian) }

    override suspend fun updateDefaultTenureInYears(inYears: Boolean) =
        update { it.copy(defaultTenureInYears = inYears) }

    override suspend fun updateNotifications(enabled: Boolean) =
        update { it.copy(notificationsEnabled = enabled) }

    override suspend fun updateAds(enabled: Boolean) = update { it.copy(adsEnabled = enabled) }

    override suspend fun setPremiumUnlocked(unlocked: Boolean) =
        update { it.copy(premiumUnlocked = unlocked) }

    override suspend fun resetDefaults() {
        dao.upsert(AppSettings().toEntity())
    }
}
