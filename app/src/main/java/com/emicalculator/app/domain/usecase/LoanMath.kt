package com.emicalculator.app.domain.usecase

import com.emicalculator.app.domain.model.AmortizationEntry
import com.emicalculator.app.domain.model.AmortizationYear
import com.emicalculator.app.domain.model.EligibilityResult
import com.emicalculator.app.domain.model.EmiResult
import com.emicalculator.app.domain.model.FlatVsReducingResult
import com.emicalculator.app.domain.model.LoanComparison
import com.emicalculator.app.domain.model.PartPaymentResult
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.ln
import kotlin.math.pow

/**
 * Pure financial math engine. No Android dependencies — fully unit-testable.
 *
 * Reducing-balance EMI formula:
 *
 *     EMI = P × R × (1+R)^N / ((1+R)^N − 1)
 *
 * where P = principal, R = monthly rate (annual % / 12 / 100), N = months.
 * For R = 0 the formula degenerates to EMI = P / N.
 *
 * Inverse solvers:
 *  - Amount : P = EMI × ((1+R)^N − 1) / (R × (1+R)^N)
 *  - Tenure : N = −ln(1 − P×R / EMI) / ln(1+R)   (only valid while EMI > P×R)
 *  - Rate   : no closed form → bisection on the monotonic EMI(rate) curve.
 */
object LoanMath {

    /** Upper bound for any tenure handled by the app (50 years). */
    const val MAX_TENURE_MONTHS = 600

    /** Upper bound for the interest-rate solver (annual %). */
    const val MAX_ANNUAL_RATE = 100.0

    /** Tolerance used when rounding solved tenures (guards against 180.0000001 → 181). */
    private const val TENURE_EPSILON = 1e-6

    fun monthlyRate(annualRatePercent: Double): Double = annualRatePercent / 12.0 / 100.0

    /** Raw EMI for the given inputs. Returns 0 for non-positive principal/tenure. */
    fun emiFor(principal: Double, annualRate: Double, tenureMonths: Int): Double {
        if (principal <= 0.0 || tenureMonths <= 0) return 0.0
        val r = monthlyRate(annualRate.coerceAtLeast(0.0))
        if (r == 0.0) return principal / tenureMonths
        val pow = (1 + r).pow(tenureMonths)
        return principal * r * pow / (pow - 1)
    }

    /** Monthly interest on [principal] — any EMI at or below this never repays the loan. */
    fun minimumEmi(principal: Double, annualRate: Double): Double =
        principal.coerceAtLeast(0.0) * monthlyRate(annualRate.coerceAtLeast(0.0))

    /** Computes the EMI for a given principal, annual rate and tenure. */
    fun calculateEmi(principal: Double, annualRate: Double, tenureMonths: Int): EmiResult {
        val p = principal.coerceAtLeast(0.0)
        val rate = annualRate.coerceAtLeast(0.0)
        val n = tenureMonths.coerceIn(1, MAX_TENURE_MONTHS)
        return build(p, rate, n, emiFor(p, rate, n))
    }

    /** Solves for the loan amount (P) given EMI, rate and tenure. */
    fun calculateAmount(emi: Double, annualRate: Double, tenureMonths: Int): EmiResult {
        val e = emi.coerceAtLeast(0.0)
        val rate = annualRate.coerceAtLeast(0.0)
        val n = tenureMonths.coerceIn(1, MAX_TENURE_MONTHS)
        val r = monthlyRate(rate)
        val principal = if (r == 0.0) {
            e * n
        } else {
            val pow = (1 + r).pow(n)
            e * (pow - 1) / (r * pow)
        }
        return build(principal, rate, n, e)
    }

    /**
     * Solves for the tenure (N) given principal, EMI and rate.
     *
     * The month count is rounded **up** (a partial final month is still a month),
     * and the EMI is re-normalised for that whole number of months.
     *
     * @return null when the EMI can never repay the loan (EMI ≤ monthly interest)
     *         or would need more than [MAX_TENURE_MONTHS].
     */
    fun calculateTenure(principal: Double, annualRate: Double, emi: Double): EmiResult? {
        if (principal <= 0.0 || emi <= 0.0) return null
        val rate = annualRate.coerceAtLeast(0.0)
        val r = monthlyRate(rate)
        val months = if (r == 0.0) {
            principal / emi
        } else {
            if (emi <= principal * r) return null
            -ln(1 - principal * r / emi) / ln(1 + r)
        }
        if (months.isNaN() || months.isInfinite()) return null
        val n = ceil(months - TENURE_EPSILON).toInt().coerceAtLeast(1)
        if (n > MAX_TENURE_MONTHS) return null
        return calculateEmi(principal, rate, n)
    }

    /**
     * Solves for the annual interest rate given principal, EMI and tenure
     * using bisection (EMI is strictly increasing in rate, so this always converges).
     *
     * @return null when no rate in [0, MAX_ANNUAL_RATE] produces the given EMI
     *         (i.e. EMI × N < principal, or the implied rate exceeds the cap).
     */
    fun calculateRate(principal: Double, emi: Double, tenureMonths: Int): EmiResult? {
        if (principal <= 0.0 || emi <= 0.0 || tenureMonths <= 0) return null
        val n = tenureMonths.coerceAtMost(MAX_TENURE_MONTHS)
        val totalPaid = emi * n
        // Allow a tiny tolerance so a 0% loan (EMI = P/N) is still recognised.
        if (totalPaid < principal * (1 - 1e-9)) return null
        if (abs(totalPaid - principal) <= principal * 1e-9) {
            return calculateEmi(principal, 0.0, n)
        }
        if (emiFor(principal, MAX_ANNUAL_RATE, n) < emi) return null

        var low = 0.0
        var high = MAX_ANNUAL_RATE
        repeat(200) {
            val mid = (low + high) / 2
            if (emiFor(principal, mid, n) > emi) high = mid else low = mid
        }
        return calculateEmi(principal, (low + high) / 2, n)
    }

    /** Builds a normalized [EmiResult]. */
    private fun build(
        principal: Double,
        annualRate: Double,
        tenureMonths: Int,
        emi: Double
    ): EmiResult {
        val totalPayment = emi * tenureMonths
        val totalInterest = totalPayment - principal
        return EmiResult(
            emi = emi,
            principal = principal,
            totalInterest = totalInterest.coerceAtLeast(0.0),
            totalPayment = totalPayment,
            tenureMonths = tenureMonths,
            annualRate = annualRate
        )
    }

    // ── Outstanding balance ───────────────────────────────────────────────

    /**
     * Balance left after [paidMonths] EMIs, using the closed form
     *
     *     B(k) = P(1+R)^k − EMI × ((1+R)^k − 1) / R
     *
     * (Each EMI only partly repays principal — the rest is interest — so the
     * naive `P − EMI × k` badly under-states what is still owed.)
     */
    fun outstandingBalance(
        principal: Double,
        annualRate: Double,
        emi: Double,
        paidMonths: Int,
        tenureMonths: Int
    ): Double {
        if (paidMonths <= 0) return principal.coerceAtLeast(0.0)
        if (paidMonths >= tenureMonths) return 0.0
        val r = monthlyRate(annualRate.coerceAtLeast(0.0))
        val balance = if (r == 0.0) {
            principal - emi * paidMonths
        } else {
            val pow = (1 + r).pow(paidMonths)
            principal * pow - emi * (pow - 1) / r
        }
        return balance.coerceAtLeast(0.0)
    }

    // ── Schedule / part-payment / compare ─────────────────────────────────

    /** Generates the full month-wise amortization schedule. */
    fun amortization(result: EmiResult): List<AmortizationEntry> {
        if (result.tenureMonths <= 0 || result.principal <= 0.0) return emptyList()
        val r = monthlyRate(result.annualRate)
        val entries = ArrayList<AmortizationEntry>(result.tenureMonths)
        var balance = result.principal
        for (month in 1..result.tenureMonths) {
            val interest = balance * r
            var principalPaid = result.emi - interest
            var emi = result.emi
            // Close out on the last month (absorbs floating-point drift) or if
            // the balance would otherwise go negative.
            if (month == result.tenureMonths || principalPaid >= balance) {
                principalPaid = balance
                emi = principalPaid + interest
                balance = 0.0
            } else {
                balance -= principalPaid
            }
            entries.add(
                AmortizationEntry(
                    month = month,
                    emi = emi,
                    interest = interest,
                    principal = principalPaid,
                    balance = balance.coerceAtLeast(0.0)
                )
            )
            if (balance <= 0.0) break
        }
        return entries
    }

    /** Aggregates a monthly schedule into loan-years (months 1–12 = year 1, …). */
    fun yearlySummary(schedule: List<AmortizationEntry>): List<AmortizationYear> =
        schedule.groupBy { (it.month - 1) / 12 + 1 }.map { (year, rows) ->
            AmortizationYear(
                year = year,
                principal = rows.sumOf { it.principal },
                interest = rows.sumOf { it.interest },
                totalPaid = rows.sumOf { it.emi },
                balance = rows.last().balance
            )
        }

    /** Month-by-month payoff simulation with a fixed EMI (exact last payment). */
    private data class Payoff(val months: Int, val totalInterest: Double)

    private fun simulatePayoff(balance: Double, r: Double, emi: Double): Payoff {
        var b = balance
        var months = 0
        var interestTotal = 0.0
        while (b > 0.005 && months < MAX_TENURE_MONTHS * 2) {
            val interest = b * r
            interestTotal += interest
            months++
            if (b + interest <= emi) break
            b = b + interest - emi
        }
        return Payoff(months, interestTotal)
    }

    /**
     * Analyzes the effect of an extra (part) payment on an outstanding loan.
     *
     * Two strategies are reported:
     *  - **Reduce tenure**: keep the same EMI, finish the loan earlier.
     *  - **Reduce EMI**: keep the remaining tenure, pay a smaller EMI.
     */
    fun partPayment(
        outstandingBalance: Double,
        annualRate: Double,
        emi: Double,
        extraPayment: Double
    ): PartPaymentResult {
        val rate = annualRate.coerceAtLeast(0.0)
        val r = monthlyRate(rate)
        val balance = outstandingBalance.coerceAtLeast(0.0)
        val extra = extraPayment.coerceAtLeast(0.0)

        if (balance <= 0.0) return PartPaymentResult.invalid(emi, "Enter the outstanding loan balance.")
        if (emi <= 0.0) return PartPaymentResult.invalid(emi, "Enter your current EMI.")
        if (emi <= balance * r) {
            return PartPaymentResult.invalid(
                emi,
                "EMI is too low — it doesn't even cover the monthly interest " +
                    "(${"%.2f".format(java.util.Locale.US, balance * r)})."
            )
        }

        val original = simulatePayoff(balance, r, emi)
        val newBalance = (balance - extra).coerceAtLeast(0.0)

        // Strategy 1: same EMI, shorter tenure.
        val shorter = if (newBalance <= 0.0) Payoff(0, 0.0) else simulatePayoff(newBalance, r, emi)

        // Strategy 2: same tenure, lower EMI.
        val reducedEmi = emiFor(newBalance, rate, original.months)
        val reducedEmiInterest = (reducedEmi * original.months - newBalance).coerceAtLeast(0.0)

        return PartPaymentResult(
            isValid = true,
            error = null,
            originalEmi = emi,
            originalTenureMonths = original.months,
            originalTotalInterest = original.totalInterest,
            newTenureMonths = shorter.months,
            newTotalInterest = shorter.totalInterest,
            interestSaved = (original.totalInterest - shorter.totalInterest).coerceAtLeast(0.0),
            monthsReduced = (original.months - shorter.months).coerceAtLeast(0),
            newEmi = reducedEmi,
            reducedEmiTotalInterest = reducedEmiInterest,
            reducedEmiInterestSaved = (original.totalInterest - reducedEmiInterest).coerceAtLeast(0.0),
            loanClosed = newBalance <= 0.0
        )
    }

    /** Compares two EMI results side by side. */
    fun compare(a: EmiResult, b: EmiResult): LoanComparison = LoanComparison(a, b)

    /**
     * Computes maximum eligible loan using Fixed Obligation to Income Ratio (FOIR).
     */
    fun calculateEligibility(
        monthlyIncome: Double,
        existingEmis: Double,
        annualRate: Double,
        tenureMonths: Int,
        foirPercent: Double = 50.0
    ): EligibilityResult {
        val allowedObligation = (monthlyIncome.coerceAtLeast(0.0) * (foirPercent.coerceIn(10.0, 80.0) / 100.0))
        val maxEmi = (allowedObligation - existingEmis.coerceAtLeast(0.0)).coerceAtLeast(0.0)
        val maxLoan = if (maxEmi <= 0.0) 0.0 else calculateAmount(maxEmi, annualRate, tenureMonths).principal
        return EligibilityResult(
            maxEligibleLoan = maxLoan,
            maxMonthlyEmi = maxEmi,
            disposableIncome = (monthlyIncome - existingEmis).coerceAtLeast(0.0),
            foirPercent = foirPercent
        )
    }

    /**
     * Compares a Flat Interest Rate loan against a Reducing Balance loan for the same inputs.
     */
    fun calculateFlatVsReducing(
        principal: Double,
        annualRate: Double,
        tenureMonths: Int
    ): FlatVsReducingResult {
        val p = principal.coerceAtLeast(0.0)
        val n = tenureMonths.coerceIn(1, MAX_TENURE_MONTHS)
        val years = n / 12.0
        val flatInterest = p * (annualRate.coerceAtLeast(0.0) / 100.0) * years
        val flatTotal = p + flatInterest
        val flatEmi = flatTotal / n

        val reducing = calculateEmi(p, annualRate, n)
        return FlatVsReducingResult(
            flatEmi = flatEmi,
            flatTotalInterest = flatInterest,
            flatTotalPayment = flatTotal,
            reducingEmi = reducing.emi,
            reducingTotalInterest = reducing.totalInterest,
            reducingTotalPayment = reducing.totalPayment,
            interestSavedWithReducing = (flatInterest - reducing.totalInterest).coerceAtLeast(0.0)
        )
    }
}
