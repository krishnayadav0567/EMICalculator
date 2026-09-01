package com.emicalculator.app.domain.usecase

import com.emicalculator.app.domain.model.AmortizationEntry
import com.emicalculator.app.domain.model.EmiResult
import com.emicalculator.app.domain.model.LoanComparison
import com.emicalculator.app.domain.model.PartPaymentResult
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Pure financial math engine. No Android dependencies — fully unit-testable.
 *
 * EMI = P × R × (1+R)^N / ((1+R)^N − 1)
 *   where P = principal, R = monthly rate, N = months.
 */
object LoanMath {

    fun monthlyRate(annualRatePercent: Double): Double = annualRatePercent / 12.0 / 100.0

    /** Computes the EMI for a given principal, annual rate and tenure. */
    fun calculateEmi(principal: Double, annualRate: Double, tenureMonths: Int): EmiResult {
        val r = monthlyRate(annualRate)
        val n = tenureMonths
        val emi = if (r == 0.0) {
            principal / n
        } else {
            val pow = (1 + r).pow(n)
            principal * r * pow / (pow - 1)
        }
        return build(principal, annualRate, tenureMonths, emi)
    }

    /** Solves for the loan amount (P) given EMI, rate and tenure. */
    fun calculateAmount(emi: Double, annualRate: Double, tenureMonths: Int): EmiResult {
        val r = monthlyRate(annualRate)
        val n = tenureMonths
        val principal = if (r == 0.0) {
            emi * n
        } else {
            val pow = (1 + r).pow(n)
            emi * (pow - 1) / (r * pow)
        }
        return build(principal, annualRate, tenureMonths, emi)
    }

    /** Solves for the tenure (N) given principal, EMI and rate. */
    fun calculateTenure(principal: Double, annualRate: Double, emi: Double): EmiResult {
        val r = monthlyRate(annualRate)
        val months = if (r == 0.0) {
            principal / emi
        } else {
            val denom = emi - principal * r
            if (denom <= 0) return build(principal, annualRate, 360, emi)
            ln(emi / denom) / ln(1 + r)
        }
        val n = months.roundToInt().coerceIn(1, 600)
        return build(principal, annualRate, n, emi)
    }

    /**
     * Solves for the annual interest rate given principal, EMI and tenure
     * using the bisection method (robust, no derivative needed).
     */
    fun calculateRate(principal: Double, emi: Double, tenureMonths: Int): EmiResult {
        val n = tenureMonths
        var low = 0.0
        var high = 1.0
        var mid = 0.0
        repeat(120) {
            mid = (low + high) / 2
            val fMid = fRate(principal, emi, n, mid)
            if (fMid > 0) high = mid else low = mid
        }
        val annualRate = mid * 12.0 * 100.0
        return build(principal, annualRate.coerceIn(0.0, 100.0), n, emi)
    }

    private fun fRate(p: Double, emi: Double, n: Int, r: Double): Double {
        val pow = (1 + r).pow(n)
        return p * r * pow / (pow - 1) - emi
    }

    /** Builds a normalized [EmiResult] (recomputes EMI from resolved values). */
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
            totalInterest = maxOf(totalInterest, 0.0),
            totalPayment = totalPayment,
            tenureMonths = tenureMonths,
            annualRate = annualRate
        )
    }

    // ── Schedule / part-payment / compare ─────────────────────────────────

    /** Generates the full month-wise amortization schedule. */
    fun amortization(result: EmiResult): List<AmortizationEntry> {
        val r = monthlyRate(result.annualRate)
        val entries = ArrayList<AmortizationEntry>(result.tenureMonths)
        var balance = result.principal
        for (month in 1..result.tenureMonths) {
            val interest = balance * r
            var principalPaid = result.emi - interest
            var emi = result.emi
            if (month == result.tenureMonths) {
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
        }
        return entries
    }

    /**
     * Analyzes the effect of an extra (part) payment on an outstanding loan,
     * keeping the same EMI and shortening the tenure.
     */
    fun partPayment(
        outstandingBalance: Double,
        annualRate: Double,
        emi: Double,
        extraPayment: Double
    ): PartPaymentResult {
        val r = monthlyRate(annualRate)

        val originalTenure = (if (r == 0.0) {
            outstandingBalance / emi
        } else {
            ln(emi / (emi - outstandingBalance * r)) / ln(1 + r)
        }).roundToInt().coerceAtLeast(1)

        val originalTotalInterest = emi * originalTenure - outstandingBalance

        val newBalance = (outstandingBalance - extraPayment).coerceAtLeast(0.0)
        val newTenure = (if (newBalance <= 0.0) {
            0.0
        } else if (r == 0.0) {
            newBalance / emi
        } else {
            ln(emi / (emi - newBalance * r)) / ln(1 + r)
        }).roundToInt().coerceAtLeast(0)

        val newTotalInterest = emi * newTenure - newBalance
        val interestSaved = originalTotalInterest - newTotalInterest
        val monthsReduced = originalTenure - newTenure

        return PartPaymentResult(
            originalEmi = emi,
            newEmi = emi,
            interestSaved = interestSaved.coerceAtLeast(0.0),
            monthsReduced = monthsReduced.coerceAtLeast(0),
            newTenureMonths = newTenure,
            originalTotalInterest = originalTotalInterest.coerceAtLeast(0.0),
            newTotalInterest = newTotalInterest.coerceAtLeast(0.0)
        )
    }

    /** Compares two EMI results side by side. */
    fun compare(a: EmiResult, b: EmiResult): LoanComparison = LoanComparison(a, b)
}

