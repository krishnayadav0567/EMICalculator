package com.emicalculator.app.presentation.amortization

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emicalculator.app.domain.model.AmortizationEntry
import com.emicalculator.app.domain.model.AmortizationYear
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

@Immutable
data class AmortizationUiState(
    val result: EmiResult? = null,
    val schedule: List<AmortizationEntry> = emptyList(),
    val yearlySchedule: List<AmortizationYear> = emptyList(),
    val currency: Currency = Currency.INR,
    val query: String = "",
    val jumpMonth: String = "",
    val filtered: List<AmortizationEntry> = emptyList()
)

@HiltViewModel
class AmortizationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AmortizationUiState())
    val state: StateFlow<AmortizationUiState> = _state.asStateFlow()

    init {
        val principal = savedStateHandle.get<Double>("principal") ?: 0.0
        val rate = savedStateHandle.get<Double>("rate") ?: 0.0
        val tenure = savedStateHandle.get<Int>("tenure") ?: 0
        val result = LoanMath.calculateEmi(principal, rate, tenure)
        val schedule = LoanMath.amortization(result)
        val yearly = schedule.chunked(12).mapIndexed { index, entries ->
            AmortizationYear(
                year = index + 1,
                principal = entries.sumOf { it.principal },
                interest = entries.sumOf { it.interest },
                totalPaid = entries.sumOf { it.emi },
                balance = entries.last().balance
            )
        }
        _state.value = AmortizationUiState(
            result = result,
            schedule = schedule,
            yearlySchedule = yearly,
            filtered = schedule
        )
        viewModelScope.launch {
            settingsRepository.settings.collect { s ->
                _state.update { it.copy(currency = s.currency) }
            }
        }
    }

    fun setQuery(q: String) = _state.update { it.copy(query = q, filtered = filterSchedule(it.schedule, q, it.jumpMonth)) }
    fun setJumpMonth(m: String) = _state.update { it.copy(jumpMonth = m, filtered = filterSchedule(it.schedule, it.query, m)) }

    private fun filterSchedule(
        schedule: List<AmortizationEntry>,
        query: String,
        jumpMonth: String
    ): List<AmortizationEntry> {
        val q = query.trim()
        val jump = jumpMonth.toIntOrNull()
        return schedule.filter { entry ->
            val matchesQuery = q.isEmpty() || entry.month.toString().contains(q)
            val matchesJump = jump == null || entry.month >= jump
            matchesQuery && matchesJump
        }
    }
}
