package com.emicalculator.app.data.local

import com.emicalculator.app.core.theme.ThemeMode
import com.emicalculator.app.data.local.entity.CalculationEntity
import com.emicalculator.app.data.local.entity.LoanEntity
import com.emicalculator.app.data.local.entity.PaymentHistoryEntity
import com.emicalculator.app.data.local.entity.ReminderEntity
import com.emicalculator.app.data.local.entity.SettingsEntity
import com.emicalculator.app.domain.model.AppSettings
import com.emicalculator.app.domain.model.Calculation
import com.emicalculator.app.domain.model.CalculatorMode
import com.emicalculator.app.domain.model.Currency
import com.emicalculator.app.domain.model.Loan
import com.emicalculator.app.domain.model.LoanType
import com.emicalculator.app.domain.model.PaymentRecord
import com.emicalculator.app.domain.model.PaymentType
import com.emicalculator.app.domain.model.Reminder
import com.emicalculator.app.domain.model.ReminderType

// ── Loan ────────────────────────────────────────────────────────────────────

fun LoanEntity.toDomain(): Loan = Loan(
    id = id,
    name = name,
    type = runCatching { LoanType.valueOf(type) }.getOrDefault(LoanType.HOME),
    principal = principal,
    annualRate = annualRate,
    tenureMonths = tenureMonths,
    emi = emi,
    startDate = startDate,
    paidEmiCount = paidEmiCount,
    nextDueDate = nextDueDate,
    createdAt = createdAt
)

fun Loan.toEntity(): LoanEntity = LoanEntity(
    id = id,
    name = name,
    type = type.name,
    principal = principal,
    annualRate = annualRate,
    tenureMonths = tenureMonths,
    emi = emi,
    startDate = startDate,
    paidEmiCount = paidEmiCount,
    nextDueDate = nextDueDate,
    createdAt = createdAt
)

// ── Calculation ─────────────────────────────────────────────────────────────

fun CalculationEntity.toDomain(): Calculation = Calculation(
    id = id,
    timestamp = timestamp,
    loanType = runCatching { LoanType.valueOf(loanType) }.getOrDefault(LoanType.HOME),
    mode = runCatching { CalculatorMode.valueOf(mode) }.getOrDefault(CalculatorMode.EMI),
    principal = principal,
    annualRate = annualRate,
    tenureMonths = tenureMonths,
    emi = emi,
    totalInterest = totalInterest,
    totalPayment = totalPayment
)

fun Calculation.toEntity(): CalculationEntity = CalculationEntity(
    id = id,
    timestamp = timestamp,
    loanType = loanType.name,
    mode = mode.name,
    principal = principal,
    annualRate = annualRate,
    tenureMonths = tenureMonths,
    emi = emi,
    totalInterest = totalInterest,
    totalPayment = totalPayment
)

// ── Reminder ────────────────────────────────────────────────────────────────

fun ReminderEntity.toDomain(): Reminder = Reminder(
    id = id,
    loanId = loanId,
    type = runCatching { ReminderType.valueOf(type) }.getOrDefault(ReminderType.MONTHLY),
    dayOfMonth = dayOfMonth,
    hour = hour,
    minute = minute,
    enabled = enabled
)

fun Reminder.toEntity(): ReminderEntity = ReminderEntity(
    id = id,
    loanId = loanId,
    type = type.name,
    dayOfMonth = dayOfMonth,
    hour = hour,
    minute = minute,
    enabled = enabled
)

// ── Payment ─────────────────────────────────────────────────────────────────

fun PaymentHistoryEntity.toDomain(): PaymentRecord = PaymentRecord(
    id = id,
    loanId = loanId,
    date = date,
    amount = amount,
    type = runCatching { PaymentType.valueOf(type) }.getOrDefault(PaymentType.EMI)
)

fun PaymentRecord.toEntity(): PaymentHistoryEntity = PaymentHistoryEntity(
    id = id,
    loanId = loanId,
    date = date,
    amount = amount,
    type = type.name
)

// ── Settings ────────────────────────────────────────────────────────────────

fun SettingsEntity.toDomain(): AppSettings = AppSettings(
    themeMode = runCatching { ThemeMode.valueOf(themeMode) }.getOrDefault(ThemeMode.LIGHT),
    colorTheme = runCatching {
        com.emicalculator.app.core.theme.AppColorTheme.valueOf(colorTheme)
    }.getOrDefault(com.emicalculator.app.core.theme.AppColorTheme.EMERALD),
    cardCornerStyle = runCatching {
        com.emicalculator.app.core.theme.CardCornerStyle.valueOf(cardCornerStyle)
    }.getOrDefault(com.emicalculator.app.core.theme.CardCornerStyle.SOFT_ROUNDED),
    currency = runCatching { Currency.valueOf(currency) }.getOrDefault(Currency.INR),
    useIndianNumberFormat = useIndianNumberFormat,
    defaultTenureInYears = defaultTenureInYears,
    notificationsEnabled = notificationsEnabled,
    adsEnabled = adsEnabled,
    premiumUnlocked = premiumUnlocked
)

fun AppSettings.toEntity(): SettingsEntity = SettingsEntity(
    id = 1,
    themeMode = themeMode.name,
    colorTheme = colorTheme.name,
    cardCornerStyle = cardCornerStyle.name,
    currency = currency.name,
    useIndianNumberFormat = useIndianNumberFormat,
    defaultTenureInYears = defaultTenureInYears,
    notificationsEnabled = notificationsEnabled,
    adsEnabled = adsEnabled,
    premiumUnlocked = premiumUnlocked
)
