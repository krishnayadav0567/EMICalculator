package com.emicalculator.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emicalculator.app.core.theme.AppColorTheme
import com.emicalculator.app.core.theme.CardCornerStyle
import com.emicalculator.app.core.theme.ThemeMode
import com.emicalculator.app.data.backup.BackupManager
import com.emicalculator.app.domain.model.AppSettings
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val backupManager: BackupManager
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsRepository.updateThemeMode(mode) }
    fun setColorTheme(theme: AppColorTheme) = viewModelScope.launch { settingsRepository.updateColorTheme(theme) }
    fun setCardCornerStyle(style: CardCornerStyle) = viewModelScope.launch { settingsRepository.updateCardCornerStyle(style) }
    fun setCurrency(currency: Currency) = viewModelScope.launch { settingsRepository.updateCurrency(currency) }
    fun setIndianNumberFormat(useIndian: Boolean) = viewModelScope.launch { settingsRepository.updateIndianNumberFormat(useIndian) }
    fun setDefaultTenureInYears(inYears: Boolean) = viewModelScope.launch { settingsRepository.updateDefaultTenureInYears(inYears) }
    fun setNotifications(enabled: Boolean) = viewModelScope.launch { settingsRepository.updateNotifications(enabled) }
    fun setAds(enabled: Boolean) = viewModelScope.launch { settingsRepository.updateAds(enabled) }
    fun unlockPremium() = viewModelScope.launch { settingsRepository.setPremiumUnlocked(true) }
    fun resetDefaults() = viewModelScope.launch { settingsRepository.resetDefaults() }

    suspend fun exportBackup(): File = backupManager.export()
    suspend fun importBackup(file: File): Int = backupManager.import(file)
}
