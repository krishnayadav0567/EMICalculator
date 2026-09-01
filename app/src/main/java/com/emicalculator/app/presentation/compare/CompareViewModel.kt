package com.emicalculator.app.presentation.compare

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.domain.model.EmiResult
import com.emicalculator.app.domain.model.LoanComparison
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
data class LoanInputs(
    val amount: Double = 1_000_000.0,
    val rate: Double = 8.5,
    val tenure: Int = 240
)

@Immutable
data class CompareState(
    val loanA: LoanInputs = LoanInputs(),
    val loanB: LoanInputs = LoanInputs(amount = 1_500_000.0, rate = 9.0, tenure = 240),
    val currency: Currency = Currency.INR,
    val comparison: LoanComparison? = null
)

@HiltViewModel
class CompareViewModel @Inject constructor(
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CompareState())
    val state: StateFlow<CompareState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { s ->
                _state.update { it.copy(currency = s.currency) }
            }
        }
        recompute()
    }

    fun updateA(transform: (LoanInputs) -> LoanInputs) = update { it.copy(loanA = transform(it.loanA)) }
    fun updateB(transform: (LoanInputs) -> LoanInputs) = update { it.copy(loanB = transform(it.loanB)) }

    private fun update(transform: (CompareState) -> CompareState) {
        _state.update(transform)
        recompute()
    }

    private fun recompute() {
        val s = _state.value
        val a = LoanMath.calculateEmi(s.loanA.amount, s.loanA.rate, s.loanA.tenure)
        val b = LoanMath.calculateEmi(s.loanB.amount, s.loanB.rate, s.loanB.tenure)
        _state.update { it.copy(comparison = LoanMath.compare(a, b)) }
    }
}
