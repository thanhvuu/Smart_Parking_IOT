package com.example.smartparking.core.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Calculates and formats wrong-slot parking fines (50.000đ per violation).
 */
object FineCalculator {
    const val FINE_PER_VIOLATION_VND: Long = 50_000L

    private val symbols = DecimalFormatSymbols(Locale.forLanguageTag("vi-VN")).apply {
        groupingSeparator = '.'
    }

    fun calculateFine(violations: Int): Long {
        return violations.coerceAtLeast(0).toLong() * FINE_PER_VIOLATION_VND
    }

    fun formatCurrencyVnd(amount: Long): String {
        val formatter = DecimalFormat("#,###", symbols)
        return "${formatter.format(amount.coerceAtLeast(0L))}đ"
    }

    fun formatFineFromViolations(violations: Int): String {
        return formatCurrencyVnd(calculateFine(violations))
    }
}
