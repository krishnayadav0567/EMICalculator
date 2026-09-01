package com.emicalculator.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.emicalculator.app.data.local.dao.CalculationDao
import com.emicalculator.app.data.local.dao.LoanDao
import com.emicalculator.app.data.local.dao.PaymentDao
import com.emicalculator.app.data.local.dao.ReminderDao
import com.emicalculator.app.data.local.dao.SettingsDao
import com.emicalculator.app.data.local.entity.CalculationEntity
import com.emicalculator.app.data.local.entity.LoanEntity
import com.emicalculator.app.data.local.entity.PaymentHistoryEntity
import com.emicalculator.app.data.local.entity.ReminderEntity
import com.emicalculator.app.data.local.entity.SettingsEntity

@Database(
    entities = [
        LoanEntity::class,
        CalculationEntity::class,
        ReminderEntity::class,
        SettingsEntity::class,
        PaymentHistoryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun loanDao(): LoanDao
    abstract fun calculationDao(): CalculationDao
    abstract fun reminderDao(): ReminderDao
    abstract fun settingsDao(): SettingsDao
    abstract fun paymentDao(): PaymentDao

    companion object {
        const val NAME = "emi_calculator.db"
    }
}
