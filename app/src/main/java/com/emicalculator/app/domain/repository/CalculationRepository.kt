package com.emicalculator.app.domain.repository

import com.emicalculator.app.domain.model.Calculation
import kotlinx.coroutines.flow.Flow

interface CalculationRepository {
    fun observeCalculations(): Flow<List<Calculation>>
    suspend fun saveCalculation(calculation: Calculation)
    suspend fun deleteCalculation(calculation: Calculation)
    suspend fun clearAll()
}
