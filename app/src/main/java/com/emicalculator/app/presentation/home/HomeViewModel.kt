package com.emicalculator.app.presentation.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emicalculator.app.domain.model.AppSettings
import com.emicalculator.app.domain.model.Calculation
import com.emicalculator.app.domain.model.Loan
import com.emicalculator.app.domain.repository.CalculationRepository
import com.emicalculator.app.domain.repository.LoanRepository
import com.emicalculator.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@Immutable
data class HomeUiState(
    val recentCalculations: List<Calculation> = emptyList(),
    val savedLoans: List<Loan> = emptyList(),
    val settings: AppSettings = AppSettings()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    calculationRepository: CalculationRepository,
    loanRepository: LoanRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        calculationRepository.observeCalculations(),
        loanRepository.observeLoans(),
        settingsRepository.settings
    ) { calcs, loans, settings ->
        HomeUiState(
            recentCalculations = calcs.take(3),
            savedLoans = loans.take(3),
            settings = settings
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
}
