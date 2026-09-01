package com.emicalculator.app.presentation.result

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emicalculator.app.core.analytics.AnalyticsTracker
import com.emicalculator.app.data.pdf.PdfExporter
import com.emicalculator.app.domain.model.AmortizationEntry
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

@Immutable
data class ResultUiState(
    val result: EmiResult? = null,
    val schedule: List<AmortizationEntry> = emptyList(),
    val currency: Currency = Currency.INR,
    val loanType: LoanType = LoanType.HOME,
    val mode: CalculatorMode = CalculatorMode.EMI,
    val saved: Boolean = false
)

@HiltViewModel
class ResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val calculationRepository: CalculationRepository,
    private val loanRepository: LoanRepository,
    private val pdfExporter: PdfExporter,
    private val analytics: AnalyticsTracker,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val principal: Double = savedStateHandle.get<Double>("principal") ?: 0.0
    private val rate: Double = savedStateHandle.get<Double>("rate") ?: 0.0
    private val tenure: Int = savedStateHandle.get<Int>("tenure") ?: 0
    private val modeArg: String = savedStateHandle.get<String>("mode") ?: "EMI"

    private val _state = MutableStateFlow(ResultUiState())
    val state: StateFlow<ResultUiState> = _state.asStateFlow()

    init {
        val result = LoanMath.calculateEmi(principal, rate, tenure)
        val schedule = LoanMath.amortization(result)
        val mode = runCatching { CalculatorMode.valueOf(modeArg) }.getOrDefault(CalculatorMode.EMI)
        _state.value = ResultUiState(result = result, schedule = schedule, mode = mode)

        viewModelScope.launch {
            settingsRepository.settings.collect { s ->
                _state.value = _state.value.copy(currency = s.currency)
            }
        }

        // Record the calculation in history + analytics.
        viewModelScope.launch {
            calculationRepository.saveCalculation(
                Calculation(
                    timestamp = System.currentTimeMillis(),
                    loanType = LoanType.HOME,
                    mode = mode,
                    principal = result.principal,
                    annualRate = result.annualRate,
                    tenureMonths = result.tenureMonths,
                    emi = result.emi,
                    totalInterest = result.totalInterest,
                    totalPayment = result.totalPayment
                )
            )
            analytics.logCalculation(mode.name, LoanType.HOME.name)
        }
    }

    fun saveLoan(name: String, type: LoanType) {
        val result = _state.value.result ?: return
        viewModelScope.launch {
            loanRepository.saveLoan(
                Loan(
                    name = name,
                    type = type,
                    principal = result.principal,
                    annualRate = result.annualRate,
                    tenureMonths = result.tenureMonths,
                    emi = result.emi,
                    startDate = System.currentTimeMillis(),
                    nextDueDate = System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000
                )
            )
            analytics.logLoanSaved(type.name)
            _state.value = _state.value.copy(saved = true)
        }
    }

    suspend fun exportPdf(): File = withContext(Dispatchers.IO) {
        val s = _state.value
        pdfExporter.export(s.result!!, s.schedule, s.currency)
    }
}
