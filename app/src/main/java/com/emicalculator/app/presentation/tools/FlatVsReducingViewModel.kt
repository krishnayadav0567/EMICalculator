package com.emicalculator.app.presentation.tools

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.domain.model.FlatVsReducingResult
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
data class FlatVsReducingState(
    val amount: Double = 500_000.0,
    val rate: Double = 10.5,
    val tenureMonths: Int = 60,
    val currency: Currency = Currency.INR,
    val useIndianFormat: Boolean = true,
    val effectiveReducingRate: Double = 0.0,
    val result: FlatVsReducingResult? = null
)

@HiltViewModel
class FlatVsReducingViewModel @Inject constructor(
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(FlatVsReducingState())
    val state: StateFlow<FlatVsReducingState> = _state.asStateFlow()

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

    fun setAmount(v: Double) = update { it.copy(amount = v) }
    fun setRate(v: Double) = update { it.copy(rate = v) }
    fun setTenureMonths(m: Int) = update { it.copy(tenureMonths = m) }

    private fun update(transform: (FlatVsReducingState) -> FlatVsReducingState) {
        _state.update(transform)
        recompute()
    }

    private fun recompute() {
        val s = _state.value
        val res = LoanMath.calculateFlatVsReducing(s.amount, s.rate, s.tenureMonths)
        val effectiveRate = LoanMath.calculateRate(s.amount, res.flatEmi, s.tenureMonths)?.annualRate ?: s.rate
        _state.update { it.copy(result = res, effectiveReducingRate = effectiveRate) }
    }
}
