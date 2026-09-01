package com.emicalculator.app.domain.model

import androidx.compose.runtime.Immutable

/**
 * Raw inputs for an EMI calculation.
 *
 * @param principal       loan amount (P)
 * @param annualRate      annual interest rate in percent (e.g. 8.5)
 * @param tenureMonths    total tenure in months (N)
 */
@Immutable
data class EmiInput(
    val principal: Double,
    val annualRate: Double,
    val tenureMonths: Int
)

/** The resolved result of an EMI calculation. */
@Immutable
data class EmiResult(
    val emi: Double,
    val principal: Double,
    val totalInterest: Double,
    val totalPayment: Double,
    val tenureMonths: Int,
    val annualRate: Double
) {
    val monthlyRate: Double get() = annualRate / 12.0 / 100.0
}

/** A single row of the amortization schedule. */
@Immutable
data class AmortizationEntry(
    val month: Int,
    val emi: Double,
    val interest: Double,
    val principal: Double,
    val balance: Double
)

/** Outcome of a part-payment analysis. */
@Immutable
data class PartPaymentResult(
    val originalEmi: Double,
    val newEmi: Double,
    val interestSaved: Double,
    val monthsReduced: Int,
    val newTenureMonths: Int,
    val originalTotalInterest: Double,
    val newTotalInterest: Double
)

/** Side-by-side comparison of two loans. */
@Immutable
data class LoanComparison(
    val loanA: EmiResult,
    val loanB: EmiResult
) {
    /** The cheaper loan by total payment. */
    val cheaper: EmiResult get() = if (loanA.totalPayment <= loanB.totalPayment) loanA else loanB
    val cheaperIsA: Boolean get() = loanA.totalPayment <= loanB.totalPayment
    val emiDifference: Double get() = kotlin.math.abs(loanA.emi - loanB.emi)
    val interestDifference: Double get() = kotlin.math.abs(loanA.totalInterest - loanB.totalInterest)
    val totalDifference: Double get() = kotlin.math.abs(loanA.totalPayment - loanB.totalPayment)
}

/** A saved loan (domain model). */
@Immutable
data class Loan(
    val id: Long = 0,
    val name: String,
    val type: LoanType,
    val principal: Double,
    val annualRate: Double,
    val tenureMonths: Int,
    val emi: Double,
    val startDate: Long,
    val paidEmiCount: Int = 0,
    val nextDueDate: Long = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val outstandingBalance: Double
        get() = (principal - emi * paidEmiCount).coerceAtLeast(0.0)
}

/** A recorded payment against a loan. */
@Immutable
data class PaymentRecord(
    val id: Long = 0,
    val loanId: Long,
    val date: Long,
    val amount: Double,
    val type: PaymentType
)

/** An EMI reminder. */
@Immutable
data class Reminder(
    val id: Long = 0,
    val loanId: Long,
    val type: ReminderType,
    val dayOfMonth: Int = 1,
    val hour: Int = 9,
    val minute: Int = 0,
    val enabled: Boolean = true
)

/** A stored calculation for the History screen. */
@Immutable
data class Calculation(
    val id: Long = 0,
    val timestamp: Long,
    val loanType: LoanType,
    val mode: CalculatorMode,
    val principal: Double,
    val annualRate: Double,
    val tenureMonths: Int,
    val emi: Double,
    val totalInterest: Double,
    val totalPayment: Double
)

/** App-wide user settings (persisted via DataStore). */
@Immutable
data class AppSettings(
    val themeMode: com.emicalculator.app.core.theme.ThemeMode =
        com.emicalculator.app.core.theme.ThemeMode.SYSTEM,
    val currency: Currency = Currency.INR,
    val notificationsEnabled: Boolean = true,
    val adsEnabled: Boolean = true,
    val premiumUnlocked: Boolean = false
)
