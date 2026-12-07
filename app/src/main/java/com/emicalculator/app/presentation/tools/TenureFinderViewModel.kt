package com.emicalculator.app.presentation.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.domain.model.EmiResult
import com.emicalculator.app.domain.repository.SettingsRepository
import com.emicalculator.app.domain.usecase.LoanMath
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TenureFinderState(
    val loanAmount: Double = 15_00_000.0,
    val annualRate: Double = 8.75,
    val targetEmi: Double = 18_000.0,
    val currency: Currency = Currency.INR,
    val useIndianFormat: Boolean = true,
    val result: EmiResult? = LoanMath.calculateTenure(15_00_000.0, 8.75, 18_000.0)
)

@HiltViewModel
class TenureFinderViewModel @Inject constructor(
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TenureFinderState())
    val state: StateFlow<TenureFinderState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _state.update {
                    it.copy(
                        currency = settings.currency,
                        useIndianFormat = settings.useIndianNumberFormat
                    )
                }
            }
        }
    }

    fun setLoanAmount(amount: Double) = update { it.copy(loanAmount = amount) }
    fun setAnnualRate(rate: Double) = update { it.copy(annualRate = rate) }
    fun setTargetEmi(emi: Double) = update { it.copy(targetEmi = emi) }

    private fun update(transform: (TenureFinderState) -> TenureFinderState) {
        _state.update { current ->
            val next = transform(current)
            next.copy(
                result = LoanMath.calculateTenure(
                    principal = next.loanAmount,
                    annualRate = next.annualRate,
                    emi = next.targetEmi
                )
            )
        }
    }
}
