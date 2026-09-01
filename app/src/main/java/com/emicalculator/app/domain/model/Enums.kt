package com.emicalculator.app.domain.model

/** Loan categories supported by the app. */
enum class LoanType(val displayName: String) {
    HOME("Home"),
    PROPERTY("Property"),
    CAR("Car"),
    PERSONAL("Personal"),
    EDUCATION("Education"),
    BUSINESS("Business")
}

/** The four calculation modes available in the calculator. */
enum class CalculatorMode(val displayName: String) {
    EMI("Monthly EMI"),
    TENURE("Loan Tenure"),
    AMOUNT("Loan Amount"),
    RATE("Interest Rate")
}

/** Reminder recurrence types. */
enum class ReminderType { MONTHLY, WEEKLY, CUSTOM }

/** Supported display currencies. */
enum class Currency(val code: String, val symbol: String) {
    INR("INR", "₹"),
    USD("USD", "$"),
    EUR("EUR", "€"),
    GBP("GBP", "£"),
    AED("AED", "د.إ"),
    SAR("SAR", "﷼")
}

/** Type of a payment recorded against a loan. */
enum class PaymentType { EMI, PART_PAYMENT }
