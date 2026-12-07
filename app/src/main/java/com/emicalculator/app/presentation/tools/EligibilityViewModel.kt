package com.emicalculator.app.presentation.tools

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emicalculator.app.domain.model.CalculatorMode
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.domain.model.EligibilityResult
import com.emicalculator.app.domain.model.LoanType
import com.emicalculator.app.domain.repository.SettingsRepository
import com.emicalculator.app.domain.usecase.LoanMath
import com.emicalculator.app.presentation.calculator.CalculatorPrefill
import com.emicalculator.app.presentation.calculator.CalculatorPrefillData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class EligibilityState(
    val monthlyIncome: Double = 120_000.0,
    val existingEmis: Double = 15_000.0,
    val rate: Double = 8.5,
    val tenureMonths: Int = 240,
    val foirPercent: Double = 50.0,
    val currency: Currency = Currency.INR,
    val useIndianFormat: Boolean = true,
    val result: EligibilityResult? = null
)

@HiltViewModel
class EligibilityViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    private val calculatorPrefill: CalculatorPrefill
) : ViewModel() {

    private val _state = MutableStateFlow(EligibilityState())
    val state: StateFlow<EligibilityState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { s ->
                _state.update {
                    it.copy(
                        currency = s.currency,
                        useIndianFormat = s.useIndianNumberFormat
                    )
                }
            }
        }
        recompute()
    }

    fun prepareCalculatorPrefill() {
        val s = _state.value
        val res = s.result ?: return
        calculatorPrefill.submit(
            CalculatorPrefillData(
                loanType = LoanType.HOME,
                mode = CalculatorMode.EMI,
                amount = res.maxEligibleLoan,
                rate = s.rate,
                tenureMonths = s.tenureMonths,
                emi = res.maxMonthlyEmi
            )
        )
    }

    fun setIncome(v: Double) = update { it.copy(monthlyIncome = v) }
    fun setExistingEmis(v: Double) = update { it.copy(existingEmis = v) }
    fun setRate(v: Double) = update { it.copy(rate = v) }
    fun setTenureMonths(m: Int) = update { it.copy(tenureMonths = m) }
    fun setFoir(v: Double) = update { it.copy(foirPercent = v) }

    private fun update(transform: (EligibilityState) -> EligibilityState) {
        _state.update(transform)
        recompute()
    }

    private fun recompute() {
        val s = _state.value
        val res = LoanMath.calculateEligibility(s.monthlyIncome, s.existingEmis, s.rate, s.tenureMonths, s.foirPercent)
        _state.update { it.copy(result = res) }
    }
}
