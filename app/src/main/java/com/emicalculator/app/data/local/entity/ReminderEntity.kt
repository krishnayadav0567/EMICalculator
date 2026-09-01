package com.emicalculator.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val loanId: Long,
    val type: String,
    val dayOfMonth: Int = 1,
    val hour: Int = 9,
    val minute: Int = 0,
    val enabled: Boolean = true
)
