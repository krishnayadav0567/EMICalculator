package com.emicalculator.app.presentation.calculator

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emicalculator.app.domain.model.CalculatorMode
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.domain.model.EmiResult
import com.emicalculator.app.domain.model.LoanType
import com.emicalculator.app.domain.repository.SettingsRepository
import com.emicalculator.app.domain.usecase.LoanMath
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class CalculatorState(
    val loanType: LoanType = LoanType.HOME,
    val mode: CalculatorMode = CalculatorMode.EMI,
    val amount: Double = 1_000_000.0,
    val rate: Double = 8.5,
    val tenureMonths: Int = 240,
    val emi: Double = 10_000.0,
    val useYears: Boolean = false,
    val result: EmiResult? = null,
    val currency: Currency = Currency.INR
)

@HiltViewModel
class CalculatorViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    private val calculatorPrefill: CalculatorPrefill
) : ViewModel() {

    private val _state = MutableStateFlow(CalculatorState())
    val state: StateFlow<CalculatorState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { s ->
                _state.update { it.copy(currency = s.currency) }
            }
        }
        // Apply any values handed off from the History screen before showing the calculator.
        calculatorPrefill.consume()?.let { p ->
            _state.update {
                it.copy(
                    loanType = p.loanType,
                    mode = p.mode,
                    amount = p.amount,
                    rate = p.rate,
                    tenureMonths = p.tenureMonths,
                    emi = p.emi
                )
            }
        }
        recompute()
    }

    fun setLoanType(type: LoanType) = _state.update { it.copy(loanType = type) }

    fun setMode(mode: CalculatorMode) = _state.update { it.copy(mode = mode) }.also { recompute() }

    fun toggleUnit() = _state.update { it.copy(useYears = !it.useYears) }

    fun incrementAmount() = adjust { it.copy(amount = it.amount + step(it.amount)) }
    fun decrementAmount() = adjust { it.copy(amount = (it.amount - step(it.amount)).coerceAtLeast(0.0)) }
    fun incrementRate() = adjust { it.copy(rate = (it.rate + 0.1).coerceAtMost(30.0)) }
    fun decrementRate() = adjust { it.copy(rate = (it.rate - 0.1).coerceAtLeast(0.1)) }
    fun incrementTenure() = adjust { it.copy(tenureMonths = (it.tenureMonths + tenureStep(it)).coerceAtMost(600)) }
    fun decrementTenure() = adjust { it.copy(tenureMonths = (it.tenureMonths - tenureStep(it)).coerceAtLeast(1)) }
    fun incrementEmi() = adjust { it.copy(emi = it.emi + 1000.0) }
    fun decrementEmi() = adjust { it.copy(emi = (it.emi - 1000.0).coerceAtLeast(0.0)) }

    private fun adjust(transform: (CalculatorState) -> CalculatorState) {
        _state.update(transform)
        recompute()
    }

    private fun step(value: Double): Double = when {
        value >= 1_000_000 -> 100_000.0
        value >= 100_000 -> 10_000.0
        else -> 1_000.0
    }

    private fun tenureStep(state: CalculatorState): Int =
        if (state.useYears) 12 else 1

    /** Fills the "solved" value for the current mode and computes the EMI result. */
    private fun recompute() {
        val s = _state.value
        val result = when (s.mode) {
            CalculatorMode.EMI -> LoanMath.calculateEmi(s.amount, s.rate, s.tenureMonths)
            CalculatorMode.AMOUNT -> {
                val amount = LoanMath.calculateAmount(s.emi, s.rate, s.tenureMonths).principal
                LoanMath.calculateEmi(amount, s.rate, s.tenureMonths)
            }
            CalculatorMode.RATE -> {
                val rate = LoanMath.calculateRate(s.amount, s.emi, s.tenureMonths).annualRate
                LoanMath.calculateEmi(s.amount, rate, s.tenureMonths)
            }
            CalculatorMode.TENURE -> {
                val tenure = LoanMath.calculateTenure(s.amount, s.rate, s.emi).tenureMonths
                LoanMath.calculateEmi(s.amount, s.rate, tenure)
            }
        }
        _state.update { it.copy(result = result) }
    }
}
