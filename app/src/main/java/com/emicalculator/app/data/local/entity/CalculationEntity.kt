package com.emicalculator.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "calculations", indices = [Index("timestamp")])
data class CalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val loanType: String,
    val mode: String,
    val principal: Double,
    val annualRate: Double,
    val tenureMonths: Int,
    val emi: Double,
    val totalInterest: Double,
    val totalPayment: Double
)
