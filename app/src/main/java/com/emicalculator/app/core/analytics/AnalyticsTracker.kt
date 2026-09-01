package com.emicalculator.app.core.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import javax.inject.Inject
import javax.inject.Singleton

/** Thin wrapper around Firebase Analytics for consistent event logging. */
@Singleton
class AnalyticsTracker @Inject constructor(
    private val analytics: FirebaseAnalytics
) {

    fun logCalculation(mode: String, loanType: String) {
        analytics.logEvent("calculation_performed", Bundle().apply {
            putString("mode", mode)
            putString("loan_type", loanType)
        })
    }

    fun logLoanSaved(loanType: String) {
        analytics.logEvent("loan_saved", Bundle().apply {
            putString("loan_type", loanType)
        })
    }

    fun logReminderSet() = analytics.logEvent("reminder_set", null)

    fun logExport(format: String) {
        analytics.logEvent("export_performed", Bundle().apply {
            putString("format", format)
        })
    }

    fun logAdClick(placement: String) {
        analytics.logEvent("ad_click", Bundle().apply {
            putString("placement", placement)
        })
    }

    fun logPremiumPurchase() = analytics.logEvent("premium_purchased", null)
}
