package com.emicalculator.app.core.util

import com.emicalculator.app.domain.model.Currency
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.round

/** Formatting helpers used across the app. */
object Formatters {

    // Always use '.' as decimal separator and ',' as grouping, regardless of device locale,
    // so numbers look the same everywhere and parse back correctly.
    private val usSymbols = DecimalFormatSymbols(Locale.US)
    private val compactFmt = ThreadLocal.withInitial { DecimalFormat("0.##", usSymbols) }
    private val rateFmt = ThreadLocal.withInitial { DecimalFormat("0.00", usSymbols) }
    private val dateFmt = ThreadLocal.withInitial { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    private val dateTimeFmt = ThreadLocal.withInitial { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    /**
     * Groups the digits of a non-negative integer string.
     * Indian system (INR): 1,23,45,678  — Western: 12,345,678
     */
    fun groupDigits(digits: String, indian: Boolean): String {
        if (digits.length <= 3) return digits
        val last3 = digits.takeLast(3)
        val rest = digits.dropLast(3)
        val size = if (indian) 2 else 3
        val groups = ArrayList<String>()
        var end = rest.length
        while (end > 0) {
            val start = (end - size).coerceAtLeast(0)
            groups.add(0, rest.substring(start, end))
            end = start
        }
        return groups.joinToString(",") + "," + last3
    }

    private fun isIndian(currency: Currency) = currency == Currency.INR

    /** Whole-number grouped amount without a currency symbol. */
    fun number(amount: Double, currency: Currency): String {
        val rounded = round(amount).toLong()
        val sign = if (rounded < 0) "-" else ""
        return sign + groupDigits(abs(rounded).toString(), isIndian(currency))
    }

    /** Formats an amount with the currency symbol, rounded to whole units. */
    fun currency(amount: Double, currency: Currency): String {
        val rounded = round(amount).toLong()
        val sign = if (rounded < 0) "-" else ""
        return "$sign${currency.symbol}${groupDigits(abs(rounded).toString(), isIndian(currency))}"
    }

    /** Formats with 2 decimals (e.g. EMI display). */
    fun currencyPrecise(amount: Double, currency: Currency): String {
        val cents = round(abs(amount) * 100).toLong()
        val sign = if (amount < 0 && cents != 0L) "-" else ""
        val whole = groupDigits((cents / 100).toString(), isIndian(currency))
        val frac = (cents % 100).toString().padStart(2, '0')
        return "$sign${currency.symbol}$whole.$frac"
    }

    /** Compact notation: ₹12.5L, ₹1.2Cr (INR) or $1.2M, $3.4K (others). */
    fun compact(amount: Double, currency: Currency): String {
        val a = abs(amount)
        val sign = if (amount < 0) "-" else ""
        val f = compactFmt.get()!!
        val s = currency.symbol
        return when {
            isIndian(currency) && a >= 1_00_00_000 -> "$sign$s${f.format(a / 1_00_00_000)}Cr"
            isIndian(currency) && a >= 1_00_000 -> "$sign$s${f.format(a / 1_00_000)}L"
            !isIndian(currency) && a >= 1_000_000_000 -> "$sign$s${f.format(a / 1_000_000_000)}B"
            a >= 1_000_000 && !isIndian(currency) -> "$sign$s${f.format(a / 1_000_000)}M"
            a >= 1_000 -> "$sign$s${f.format(a / 1_000)}K"
            else -> currency(amount, currency)
        }
    }

    /** Human-readable amount in words: "30 Lakh", "1.25 Crore", "2.5 Million". */
    fun words(amount: Double, currency: Currency): String {
        val a = abs(amount)
        val f = compactFmt.get()!!
        return if (isIndian(currency)) when {
            a >= 1_00_00_000 -> "${f.format(a / 1_00_00_000)} Crore"
            a >= 1_00_000 -> "${f.format(a / 1_00_000)} Lakh"
            a >= 1_000 -> "${f.format(a / 1_000)} Thousand"
            else -> f.format(a)
        } else when {
            a >= 1_000_000_000 -> "${f.format(a / 1_000_000_000)} Billion"
            a >= 1_000_000 -> "${f.format(a / 1_000_000)} Million"
            a >= 1_000 -> "${f.format(a / 1_000)} Thousand"
            else -> f.format(a)
        }
    }

    fun percent(rate: Double): String = "${rateFmt.get()!!.format(rate)}%"

    fun date(timestamp: Long): String = dateFmt.get()!!.format(Date(timestamp))

    fun dateTime(timestamp: Long): String = dateTimeFmt.get()!!.format(Date(timestamp))

    /** Formats months into a friendly "20 yrs 4 mo" string. */
    fun tenure(months: Int): String {
        val years = months / 12
        val rem = months % 12
        val y = if (years == 1) "1 yr" else "$years yrs"
        return when {
            years > 0 && rem > 0 -> "$y $rem mo"
            years > 0 -> y
            else -> "$rem mo"
        }
    }

    /** Plain 2-decimal number for CSV export (no grouping, no symbol). */
    fun plain2(value: Double): String = rateFmt.get()!!.format(value)
}
