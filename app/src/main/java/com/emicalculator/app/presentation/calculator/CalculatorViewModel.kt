package com.emicalculator.app.presentation.calculator

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emicalculator.app.domain.model.Calculation
import com.emicalculator.app.domain.model.CalculatorMode
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.domain.model.EmiResult
import com.emicalculator.app.domain.model.Loan
import com.emicalculator.app.domain.model.LoanType
import com.emicalculator.app.domain.repository.CalculationRepository
import com.emicalculator.app.domain.repository.LoanRepository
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
    val useYears: Boolean = true,
    val useIndianFormat: Boolean = true,
    val result: EmiResult? = null,
    val currency: Currency = Currency.INR,
    val statusMessage: String? = null
)

@HiltViewModel
class CalculatorViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    private val calculatorPrefill: CalculatorPrefill,
    private val calculationRepository: CalculationRepository,
    private val loanRepository: LoanRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CalculatorState())
    val state: StateFlow<CalculatorState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { s ->
                _state.update {
                    it.copy(
                        currency = s.currency,
                        useIndianFormat = s.useIndianNumberFormat,
                        useYears = s.defaultTenureInYears
                    )
                }
            }
        }
        // Apply any values handed off from the History / Eligibility screen before showing the calculator.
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

    fun reset() {
        val limits = _state.value.loanType.limits
        _state.update {
            it.copy(
                amount = 1_000_000.0,
                rate = limits.defaultRate,
                tenureMonths = limits.defaultTenureMonths,
                statusMessage = null
            )
        }
        recompute()
    }

    fun clearStatusMessage() = _state.update { it.copy(statusMessage = null) }

    fun saveCalculation() {
        val s = _state.value
        val res = s.result ?: return
        viewModelScope.launch {
            calculationRepository.saveCalculation(
                Calculation(
                    timestamp = System.currentTimeMillis(),
                    loanType = s.loanType,
                    mode = s.mode,
                    principal = res.principal,
                    annualRate = res.annualRate,
                    tenureMonths = res.tenureMonths,
                    emi = res.emi,
                    totalInterest = res.totalInterest,
                    totalPayment = res.totalPayment
                )
            )
            _state.update { it.copy(statusMessage = "Calculation saved to History") }
        }
    }

    fun trackThisLoan() {
        val s = _state.value
        val res = s.result ?: return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val nextMonth = now + 30L * 24 * 60 * 60 * 1000
            loanRepository.saveLoan(
                Loan(
                    name = "${s.loanType.displayName} Loan",
                    type = s.loanType,
                    principal = res.principal,
                    annualRate = res.annualRate,
                    tenureMonths = res.tenureMonths,
                    emi = res.emi,
                    startDate = now,
                    paidEmiCount = 0,
                    nextDueDate = nextMonth,
                    createdAt = now
                )
            )
            _state.update { it.copy(statusMessage = "Loan added to My Loans") }
        }
    }

    fun setLoanType(type: LoanType) = _state.update { it.copy(loanType = type) }

    fun setMode(mode: CalculatorMode) = _state.update { it.copy(mode = mode) }.also { recompute() }

    fun toggleUnit() = _state.update { it.copy(useYears = !it.useYears) }
    fun setUseYears(useYears: Boolean) = _state.update { it.copy(useYears = useYears) }

    fun setAmount(value: Double) = adjust { it.copy(amount = value.coerceAtLeast(0.0)) }
    fun setRate(value: Double) = adjust { it.copy(rate = value.coerceIn(0.0, LoanMath.MAX_ANNUAL_RATE)) }
    fun setTenureMonths(months: Int) = adjust { it.copy(tenureMonths = months.coerceIn(1, LoanMath.MAX_TENURE_MONTHS)) }
    fun setEmi(value: Double) = adjust { it.copy(emi = value.coerceAtLeast(0.0)) }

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
                val solved = LoanMath.calculateRate(s.amount, s.emi, s.tenureMonths)
                solved ?: LoanMath.calculateEmi(s.amount, s.rate, s.tenureMonths)
            }
            CalculatorMode.TENURE -> {
                val solved = LoanMath.calculateTenure(s.amount, s.rate, s.emi)
                solved ?: LoanMath.calculateEmi(s.amount, s.rate, s.tenureMonths)
            }
        }
        _state.update { it.copy(result = result) }
    }
}
