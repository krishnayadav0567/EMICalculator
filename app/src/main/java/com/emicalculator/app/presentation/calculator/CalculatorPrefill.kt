package com.emicalculator.app.presentation.calculator

import com.emicalculator.app.domain.model.CalculatorMode
import com.emicalculator.app.domain.model.LoanType
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Structured inputs handed off so that tapping an entry in the History screen can
 * pre-fill the Calculator with that calculation's exact values.
 */
data class CalculatorPrefillData(
    val loanType: LoanType,
    val mode: CalculatorMode,
    val amount: Double,
    val rate: Double,
    val tenureMonths: Int,
    val emi: Double
)

/**
 * Holds at most one pending "open the calculator with these values" request.
 * History submits before navigating; the calculator ViewModel consumes on init.
 */
@Singleton
class CalculatorPrefill @Inject constructor() {

    @Volatile
    private var pending: CalculatorPrefillData? = null

    fun submit(data: CalculatorPrefillData) {
        pending = data
    }

    fun consume(): CalculatorPrefillData? {
        val data = pending
        pending = null
        return data
    }
}