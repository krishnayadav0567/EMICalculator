package com.emicalculator.app.presentation.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emicalculator.app.domain.model.AppSettings
import com.emicalculator.app.domain.model.Calculation
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.domain.model.Loan
import com.emicalculator.app.domain.repository.CalculationRepository
import com.emicalculator.app.domain.repository.LoanRepository
import com.emicalculator.app.domain.repository.SettingsRepository
import com.emicalculator.app.presentation.calculator.CalculatorPrefill
import com.emicalculator.app.presentation.calculator.CalculatorPrefillData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.TimeZone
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
    private val settingsRepository: SettingsRepository,
    private val calculatorPrefill: CalculatorPrefill
) : ViewModel() {

    fun setCurrency(currency: Currency) {
        viewModelScope.launch {
            settingsRepository.updateCurrency(currency)
        }
    }

    fun detectCurrencyFromLocation(): Currency {
        val tz = TimeZone.getDefault().id
        val country = Locale.getDefault().country.uppercase()
        val detected = when {
            tz.contains("Calcutta", ignoreCase = true) ||
                tz.contains("Kolkata", ignoreCase = true) ||
                country == "IN" -> Currency.INR
            tz.contains("London", ignoreCase = true) || country == "GB" -> Currency.GBP
            tz.contains("Tokyo", ignoreCase = true) || country == "JP" -> Currency.JPY
            tz.startsWith("Australia/", ignoreCase = true) || country == "AU" -> Currency.AUD
            tz.contains("Dubai", ignoreCase = true) || country == "AE" -> Currency.AED
            tz.contains("Riyadh", ignoreCase = true) || country == "SA" -> Currency.SAR
            tz.startsWith("Europe/", ignoreCase = true) -> Currency.EUR
            else -> Currency.USD
        }
        setCurrency(detected)
        return detected
    }

    fun openInCalculator(calc: Calculation) {
        calculatorPrefill.submit(
            CalculatorPrefillData(
                loanType = calc.loanType,
                mode = calc.mode,
                amount = calc.principal,
                rate = calc.annualRate,
                tenureMonths = calc.tenureMonths,
                emi = calc.emi
            )
        )
    }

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
