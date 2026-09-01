package com.emicalculator.app.core.di

import com.emicalculator.app.data.repository.CalculationRepositoryImpl
import com.emicalculator.app.data.repository.LoanRepositoryImpl
import com.emicalculator.app.data.repository.ReminderRepositoryImpl
import com.emicalculator.app.data.repository.SettingsRepositoryImpl
import com.emicalculator.app.domain.repository.CalculationRepository
import com.emicalculator.app.domain.repository.LoanRepository
import com.emicalculator.app.domain.repository.ReminderRepository
import com.emicalculator.app.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindLoanRepository(impl: LoanRepositoryImpl): LoanRepository

    @Binds
    @Singleton
    abstract fun bindCalculationRepository(impl: CalculationRepositoryImpl): CalculationRepository

    @Binds
    @Singleton
    abstract fun bindReminderRepository(impl: ReminderRepositoryImpl): ReminderRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
