package com.emicalculator.app.data.repository

import com.emicalculator.app.data.local.AppDatabase
import com.emicalculator.app.data.local.toDomain
import com.emicalculator.app.data.local.toEntity
import com.emicalculator.app.domain.model.Calculation
import com.emicalculator.app.domain.repository.CalculationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalculationRepositoryImpl @Inject constructor(
    private val db: AppDatabase
) : CalculationRepository {

    private val dao = db.calculationDao()

    override fun observeCalculations(): Flow<List<Calculation>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun saveCalculation(calculation: Calculation) {
        dao.insert(calculation.toEntity())
    }

    override suspend fun deleteCalculation(calculation: Calculation) {
        dao.delete(calculation.toEntity())
    }

    override suspend fun clearAll() = dao.clearAll()
}
