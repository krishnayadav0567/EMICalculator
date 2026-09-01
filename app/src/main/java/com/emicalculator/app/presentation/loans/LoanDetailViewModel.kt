package com.emicalculator.app.presentation.loans

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emicalculator.app.domain.model.AppSettings
import com.emicalculator.app.domain.model.Loan
import com.emicalculator.app.domain.model.PaymentRecord
import com.emicalculator.app.domain.repository.LoanRepository
import com.emicalculator.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoanDetailUiState(
    val loan: Loan? = null,
    val payments: List<PaymentRecord> = emptyList(),
    val settings: AppSettings = AppSettings()
)

@HiltViewModel
class LoanDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val loanRepository: LoanRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val loanId: Long = savedStateHandle.get<Long>("loanId") ?: 0L

    val uiState: StateFlow<LoanDetailUiState> = combine(
        loanRepository.observeLoan(loanId),
        loanRepository.observePayments(loanId),
        settingsRepository.settings
    ) { loan, payments, settings ->
        LoanDetailUiState(loan = loan, payments = payments, settings = settings)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LoanDetailUiState())

    fun markPaid() {
        val loan = uiState.value.loan ?: return
        viewModelScope.launch { loanRepository.markEmiPaid(loan) }
    }

    fun deleteLoan(onDeleted: () -> Unit) {
        val loan = uiState.value.loan ?: return
        viewModelScope.launch {
            loanRepository.deleteLoan(loan)
            onDeleted()
        }
    }
}
