package com.emicalculator.app.core.util

import com.emicalculator.app.domain.model.Currency
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Formatting helpers used across the app. */
object Formatters {

    private val plain = ThreadLocal.withInitial { DecimalFormat("#,##,##0") }
    private val precise = ThreadLocal.withInitial { DecimalFormat("#,##,##0.00") }
    private val dateFmt = ThreadLocal.withInitial { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    private val dateTimeFmt = ThreadLocal.withInitial { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    private val twoDecimals = ThreadLocal.withInitial { DecimalFormat("0.00") }
    private val oneDecimal = ThreadLocal.withInitial { DecimalFormat("0.0") }

    /** Formats an amount with the given currency symbol (Indian grouping for INR). */
    fun currency(amount: Double, currency: Currency): String {
        val rounded = kotlin.math.round(amount).toLong()
        return "${currency.symbol}${plain.get()!!.format(rounded)}"
    }

    /** Formats with 2 decimals (e.g. EMI display). */
    fun currencyPrecise(amount: Double, currency: Currency): String =
        "${currency.symbol}${precise.get()!!.format(amount)}"

    /** Compact Indian-style notation: 1.2L, 3.4Cr (or K/M for other currencies). */
    fun compact(amount: Double, currency: Currency): String {
        val abs = kotlin.math.abs(amount)
        return when {
            currency == Currency.INR && abs >= 1_00_00_000 ->
                "${currency.symbol}${twoDecimals.get()!!.format(amount / 1_00_00_000)}Cr"
            currency == Currency.INR && abs >= 1_00_000 ->
                "${currency.symbol}${twoDecimals.get()!!.format(amount / 1_00_000)}L"
            abs >= 1_000_000 -> "${currency.symbol}${twoDecimals.get()!!.format(amount / 1_000_000)}M"
            abs >= 1_000 -> "${currency.symbol}${oneDecimal.get()!!.format(amount / 1_000)}K"
            else -> currency(amount, currency)
        }
    }

    fun percent(rate: Double): String = "${twoDecimals.get()!!.format(rate)}%"

    fun date(timestamp: Long): String = dateFmt.get()!!.format(Date(timestamp))

    fun dateTime(timestamp: Long): String = dateTimeFmt.get()!!.format(Date(timestamp))

    /** Formats months into a friendly "Xy Ym" string. */
    fun tenure(months: Int): String {
        val years = months / 12
        val rem = months % 12
        return when {
            years > 0 && rem > 0 -> "${years}y ${rem}m"
            years > 0 -> "${years}y"
            else -> "${rem}m"
        }
    }
}
