package com.emicalculator.app.presentation.loans

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emicalculator.app.domain.model.AppSettings
import com.emicalculator.app.domain.model.Loan
import com.emicalculator.app.domain.repository.LoanRepository
import com.emicalculator.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class MyLoansUiState(
    val loans: List<Loan> = emptyList(),
    val settings: AppSettings = AppSettings()
)

@HiltViewModel
class MyLoansViewModel @Inject constructor(
    private val loanRepository: LoanRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<MyLoansUiState> = combine(
        loanRepository.observeLoans(),
        settingsRepository.settings
    ) { loans, settings ->
        MyLoansUiState(loans = loans, settings = settings)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MyLoansUiState())

    fun deleteLoan(loan: Loan) {
        viewModelScope.launch { loanRepository.deleteLoan(loan) }
    }

    fun markPaid(loan: Loan) {
        viewModelScope.launch { loanRepository.markEmiPaid(loan) }
    }
}
