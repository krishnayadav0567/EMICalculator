package com.emicalculator.app.domain.repository

import com.emicalculator.app.domain.model.Loan
import com.emicalculator.app.domain.model.PaymentRecord
import kotlinx.coroutines.flow.Flow

interface LoanRepository {
    fun observeLoans(): Flow<List<Loan>>
    fun observeLoan(id: Long): Flow<Loan?>
    suspend fun getLoan(id: Long): Loan?
    suspend fun saveLoan(loan: Loan): Long
    suspend fun deleteLoan(loan: Loan)
    suspend fun markEmiPaid(loan: Loan)

    fun observePayments(loanId: Long): Flow<List<PaymentRecord>>
    suspend fun addPayment(record: PaymentRecord)
    suspend fun deletePayment(record: PaymentRecord)
}
