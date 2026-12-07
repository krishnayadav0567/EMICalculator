package com.emicalculator.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Single-row settings table (id always 1). */
@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val themeMode: String = "LIGHT",
    val colorTheme: String = "EMERALD",
    val cardCornerStyle: String = "SOFT_ROUNDED",
    val currency: String = "INR",
    val useIndianNumberFormat: Boolean = true,
    val defaultTenureInYears: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val adsEnabled: Boolean = true,
    val premiumUnlocked: Boolean = false
)
