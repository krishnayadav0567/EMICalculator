package com.emicalculator.app.data.repository

import com.emicalculator.app.data.local.AppDatabase
import com.emicalculator.app.data.local.toDomain
import com.emicalculator.app.data.local.toEntity
import com.emicalculator.app.domain.model.Loan
import com.emicalculator.app.domain.model.PaymentRecord
import com.emicalculator.app.domain.model.PaymentType
import com.emicalculator.app.domain.repository.LoanRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LoanRepositoryImpl @Inject constructor(
    private val db: AppDatabase
) : LoanRepository {

    private val loanDao = db.loanDao()
    private val paymentDao = db.paymentDao()

    override fun observeLoans(): Flow<List<Loan>> =
        loanDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeLoan(id: Long): Flow<Loan?> =
        loanDao.observeById(id).map { it?.toDomain() }

    override suspend fun getLoan(id: Long): Loan? = loanDao.getById(id)?.toDomain()

    override suspend fun saveLoan(loan: Loan): Long =
        if (loan.id == 0L) loanDao.insert(loan.toEntity())
        else {
            loanDao.update(loan.toEntity())
            loan.id
        }

    override suspend fun deleteLoan(loan: Loan) = loanDao.delete(loan.toEntity())

    override suspend fun markEmiPaid(loan: Loan) {
        val updated = loan.copy(
            paidEmiCount = loan.paidEmiCount + 1,
            nextDueDate = loan.nextDueDate + 30L * 24 * 60 * 60 * 1000
        )
        loanDao.update(updated.toEntity())
        paymentDao.insert(
            PaymentRecord(
                loanId = loan.id,
                date = System.currentTimeMillis(),
                amount = loan.emi,
                type = PaymentType.EMI
            ).toEntity()
        )
    }

    override fun observePayments(loanId: Long): Flow<List<PaymentRecord>> =
        paymentDao.observeByLoan(loanId).map { list -> list.map { it.toDomain() } }

    override suspend fun addPayment(record: PaymentRecord) {
        paymentDao.insert(record.toEntity())
    }

    override suspend fun deletePayment(record: PaymentRecord) {
        paymentDao.delete(record.toEntity())
    }
}
