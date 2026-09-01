package com.emicalculator.app.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emicalculator.app.domain.model.AppSettings
import com.emicalculator.app.domain.model.Calculation
import com.emicalculator.app.domain.repository.CalculationRepository
import com.emicalculator.app.domain.repository.SettingsRepository
import com.emicalculator.app.presentation.calculator.CalculatorPrefill
import com.emicalculator.app.presentation.calculator.CalculatorPrefillData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val calculations: List<Calculation> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val query: String = ""
) {
    val filtered: List<Calculation>
        get() {
            val q = query.trim().lowercase()
            if (q.isEmpty()) return calculations
            return calculations.filter {
                it.loanType.displayName.lowercase().contains(q) ||
                    it.mode.displayName.lowercase().contains(q)
            }
        }
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val calculationRepository: CalculationRepository,
    settingsRepository: SettingsRepository,
    private val calculatorPrefill: CalculatorPrefill
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")

    val uiState: StateFlow<HistoryUiState> = combine(
        calculationRepository.observeCalculations(),
        settingsRepository.settings,
        queryFlow
    ) { calcs, settings, query ->
        HistoryUiState(calculations = calcs, settings = settings, query = query)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HistoryUiState())

    fun setQuery(q: String) = queryFlow.update { q }

    /** Stages this calculation into the calculator and triggers navigation to it. */
    fun openInCalculator(calculation: Calculation) {
        calculatorPrefill.submit(
            CalculatorPrefillData(
                loanType = calculation.loanType,
                mode = calculation.mode,
                amount = calculation.principal,
                rate = calculation.annualRate,
                tenureMonths = calculation.tenureMonths,
                emi = calculation.emi
            )
        )
    }

    fun delete(calculation: Calculation) {
        viewModelScope.launch { calculationRepository.deleteCalculation(calculation) }
    }

    fun clearAll() {
        viewModelScope.launch { calculationRepository.clearAll() }
    }
}
