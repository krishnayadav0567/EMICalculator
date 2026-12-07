package com.emicalculator.app.presentation.partpayment

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.domain.model.PartPaymentResult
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
data class PartPaymentState(
    val originalLoan: Double = 3_000_000.0,
    val rate: Double = 8.5,
    val tenureYears: Int = 20,
    val emisPaid: Int = 24,
    val extraPayment: Double = 300_000.0,
    val balance: Double = 0.0,
    val emi: Double = 0.0,
    val currency: Currency = Currency.INR,
    val useIndianFormat: Boolean = true,
    val result: PartPaymentResult? = null
)

@HiltViewModel
class PartPaymentViewModel @Inject constructor(
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PartPaymentState())
    val state: StateFlow<PartPaymentState> = _state.asStateFlow()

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

    fun setOriginalLoan(v: Double) = update { it.copy(originalLoan = v.coerceAtLeast(1_000.0)) }
    fun setRate(v: Double) = update { it.copy(rate = v.coerceIn(0.1, LoanMath.MAX_ANNUAL_RATE)) }
    fun setTenureYears(yrs: Int) = update {
        val clampedYrs = yrs.coerceIn(1, 40)
        it.copy(
            tenureYears = clampedYrs,
            emisPaid = it.emisPaid.coerceIn(0, clampedYrs * 12 - 1)
        )
    }
    fun setEmisPaid(paid: Int) = update {
        it.copy(emisPaid = paid.coerceIn(0, it.tenureYears * 12 - 1))
    }
    fun setExtra(v: Double) = update { it.copy(extraPayment = v.coerceAtLeast(0.0)) }

    private fun update(transform: (PartPaymentState) -> PartPaymentState) {
        _state.update(transform)
        recompute()
    }

    private fun recompute() {
        val s = _state.value
        val totalMonths = s.tenureYears * 12
        val baseEmi = LoanMath.calculateEmi(s.originalLoan, s.rate, totalMonths).emi
        val outstanding = LoanMath.outstandingBalance(
            principal = s.originalLoan,
            annualRate = s.rate,
            emi = baseEmi,
            paidMonths = s.emisPaid,
            tenureMonths = totalMonths
        )
        val result = LoanMath.partPayment(outstanding, s.rate, baseEmi, s.extraPayment)
        _state.update { it.copy(balance = outstanding, emi = baseEmi, result = result) }
    }
}
