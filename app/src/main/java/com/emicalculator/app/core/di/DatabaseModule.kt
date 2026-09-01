package com.emicalculator.app.core.di

import android.content.Context
import androidx.room.Room
import com.emicalculator.app.data.local.AppDatabase
import com.emicalculator.app.data.local.dao.CalculationDao
import com.emicalculator.app.data.local.dao.LoanDao
import com.emicalculator.app.data.local.dao.PaymentDao
import com.emicalculator.app.data.local.dao.ReminderDao
import com.emicalculator.app.data.local.dao.SettingsDao
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideLoanDao(db: AppDatabase): LoanDao = db.loanDao()
    @Provides fun provideCalculationDao(db: AppDatabase): CalculationDao = db.calculationDao()
    @Provides fun provideReminderDao(db: AppDatabase): ReminderDao = db.reminderDao()
    @Provides fun provideSettingsDao(db: AppDatabase): SettingsDao = db.settingsDao()
    @Provides fun providePaymentDao(db: AppDatabase): PaymentDao = db.paymentDao()

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()
}
