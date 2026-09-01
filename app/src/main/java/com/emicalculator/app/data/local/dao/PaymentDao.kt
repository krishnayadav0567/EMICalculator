package com.emicalculator.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.emicalculator.app.data.local.entity.PaymentHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payment_history WHERE loanId = :loanId ORDER BY date DESC")
    fun observeByLoan(loanId: Long): Flow<List<PaymentHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: PaymentHistoryEntity): Long

    @Delete
    suspend fun delete(payment: PaymentHistoryEntity)
}
