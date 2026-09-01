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
    val balance: Double = 1_000_000.0,
    val rate: Double = 8.5,
    val emi: Double = 10_000.0,
    val extraPayment: Double = 100_000.0,
    val currency: Currency = Currency.INR,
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
                _state.update { it.copy(currency = s.currency) }
            }
        }
        recompute()
    }

    fun setBalance(v: Double) = update { it.copy(balance = v) }
    fun setRate(v: Double) = update { it.copy(rate = v) }
    fun setEmi(v: Double) = update { it.copy(emi = v) }
    fun setExtra(v: Double) = update { it.copy(extraPayment = v) }

    private fun update(transform: (PartPaymentState) -> PartPaymentState) {
        _state.update(transform)
        recompute()
    }

    private fun recompute() {
        val s = _state.value
        val result = LoanMath.partPayment(s.balance, s.rate, s.emi, s.extraPayment)
        _state.update { it.copy(result = result) }
    }
}
