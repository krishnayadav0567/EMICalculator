package com.emicalculator.app.domain.model

/**
 * Slider ranges + sensible defaults for a loan category.
 * Users can still type values outside the slider range (up to the hard limits
 * enforced by the calculator).
 */
data class LoanLimits(
    val amountRange: ClosedFloatingPointRange<Double>,
    val rateRange: ClosedFloatingPointRange<Double>,
    val maxTenureYears: Int,
    val emiRange: ClosedFloatingPointRange<Double>,
    val defaultAmount: Double,
    val defaultRate: Double,
    val defaultTenureMonths: Int
)

/** Loan categories supported by the app. */
enum class LoanType(val displayName: String, val limits: LoanLimits) {
    HOME("Home", LoanLimits(1e5..5e7, 5.0..15.0, 30, 1_000.0..5e5, 30_00_000.0, 8.5, 240)),
    PROPERTY("Property", LoanLimits(1e5..5e7, 6.0..16.0, 20, 1_000.0..5e5, 25_00_000.0, 9.5, 180)),
    CAR("Car", LoanLimits(50_000.0..50_00_000.0, 6.0..18.0, 8, 1_000.0..1e5, 8_00_000.0, 9.0, 60)),
    PERSONAL("Personal", LoanLimits(10_000.0..40_00_000.0, 8.0..30.0, 7, 500.0..1e5, 3_00_000.0, 12.0, 36)),
    EDUCATION("Education", LoanLimits(50_000.0..1e7, 6.0..16.0, 15, 1_000.0..2e5, 10_00_000.0, 9.5, 84)),
    BUSINESS("Business", LoanLimits(1e5..5e7, 8.0..24.0, 15, 1_000.0..5e5, 20_00_000.0, 12.0, 60))
}

/** The four calculation modes available in the calculator. */
enum class CalculatorMode(val displayName: String, val shortName: String) {
    EMI("Monthly EMI", "EMI"),
    AMOUNT("Loan Amount", "Amount"),
    RATE("Interest Rate", "Rate"),
    TENURE("Loan Tenure", "Tenure")
}

/** Reminder recurrence types. */
enum class ReminderType { MONTHLY, WEEKLY, CUSTOM }

/** Supported display currencies. */
enum class Currency(
    val code: String,
    val symbol: String,
    val displayName: String,
    val flag: String
) {
    USD("USD", "$", "US Dollar", "🇺🇸"),
    INR("INR", "₹", "Indian Rupee", "🇮🇳"),
    EUR("EUR", "€", "Euro", "🇪🇺"),
    GBP("GBP", "£", "British Pound", "🇬🇧"),
    JPY("JPY", "¥", "Japanese Yen", "🇯🇵"),
    AUD("AUD", "A$", "Australian Dollar", "🇦🇺"),
    AED("AED", "د.إ", "UAE Dirham", "🇦🇪"),
    SAR("SAR", "﷼", "Saudi Riyal", "🇸🇦")
}

/** Type of a payment recorded against a loan. */
enum class PaymentType { EMI, PART_PAYMENT }
