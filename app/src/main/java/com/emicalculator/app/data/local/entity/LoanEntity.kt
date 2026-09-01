package com.emicalculator.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "loans", indices = [Index("createdAt")])
data class LoanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val principal: Double,
    val annualRate: Double,
    val tenureMonths: Int,
    val emi: Double,
    val startDate: Long,
    val paidEmiCount: Int = 0,
    val nextDueDate: Long = 0,
    val createdAt: Long = System.currentTimeMillis()
)
