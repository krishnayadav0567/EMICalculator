package com.emicalculator.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Single-row settings table (id always 1). */
@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val themeMode: String = "SYSTEM",
    val currency: String = "INR",
    val notificationsEnabled: Boolean = true,
    val adsEnabled: Boolean = true,
    val premiumUnlocked: Boolean = false
)
