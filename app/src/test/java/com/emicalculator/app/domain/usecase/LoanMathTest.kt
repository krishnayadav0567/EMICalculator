package com.emicalculator.app.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoanMathTest {

    @Test
    fun `emi formula matches known value`() {
        // P = 1,000,000, 8.5% annual, 240 months
        val result = LoanMath.calculateEmi(1_000_000.0, 8.5, 240)
        // Expected EMI ≈ 8,678.23
        assertEquals(8678.23, result.emi, 1.0)
    }

    @Test
    fun `amortization schedule clears the principal`() {
        val result = LoanMath.calculateEmi(500_000.0, 10.0, 120)
        val schedule = LoanMath.amortization(result)
        assertEquals(120, schedule.size)
        // Final balance should be zero
        assertEquals(0.0, schedule.last().balance, 0.01)
    }

    @Test
    fun `amortization principal sums to loan amount`() {
        val result = LoanMath.calculateEmi(750_000.0, 9.5, 180)
        val schedule = LoanMath.amortization(result)
        val totalPrincipal = schedule.sumOf { it.principal }
        assertEquals(result.principal, totalPrincipal, 1.0)
    }

    @Test
    fun `calculate amount is inverse of calculate emi`() {
        val emi = LoanMath.calculateEmi(1_200_000.0, 8.0, 240)
        val amount = LoanMath.calculateAmount(emi.emi, 8.0, 240)
        assertEquals(1_200_000.0, amount.principal, 1.0)
    }

    @Test
    fun `calculate tenure recovers original months`() {
        val emi = LoanMath.calculateEmi(800_000.0, 7.5, 180)
        val tenure = LoanMath.calculateTenure(800_000.0, 7.5, emi.emi)!!
        assertEquals(180, tenure.tenureMonths)
    }

    @Test
    fun `calculate rate recovers original rate`() {
        val tenure = LoanMath.calculateTenure(600_000.0, 9.0, 12_000.0)!!
        val rate = LoanMath.calculateRate(600_000.0, 12_000.0, tenure.tenureMonths)!!
        assertEquals(9.0, rate.annualRate, 0.1)
    }

    @Test
    fun `part payment saves interest`() {
        val result = LoanMath.partPayment(1_000_000.0, 8.5, 10_000.0, 200_000.0)
        assertTrue(result.interestSaved > 0)
        assertTrue(result.monthsReduced > 0)
    }

    @Test
    fun `zero interest rate yields simple division`() {
        val result = LoanMath.calculateEmi(120_000.0, 0.0, 12)
        assertEquals(10_000.0, result.emi, 0.01)
        assertEquals(0.0, result.totalInterest, 0.01)
    }
}
