package com.emicalculator.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.emicalculator.app.data.local.entity.CalculationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculationDao {
    @Query("SELECT * FROM calculations ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<CalculationEntity>>

    @Query("SELECT * FROM calculations")
    suspend fun getAll(): List<CalculationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(calculation: CalculationEntity): Long

    @Delete
    suspend fun delete(calculation: CalculationEntity)

    @Query("DELETE FROM calculations")
    suspend fun clearAll()
}
