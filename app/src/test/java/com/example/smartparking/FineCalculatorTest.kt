package com.example.smartparking

import com.example.smartparking.core.util.FineCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class FineCalculatorTest {

    @Test
    fun calculateFine_multipliesViolationsBy50k() {
        assertEquals(0L, FineCalculator.calculateFine(0))
        assertEquals(50_000L, FineCalculator.calculateFine(1))
        assertEquals(150_000L, FineCalculator.calculateFine(3))
    }

    @Test
    fun calculateFine_negativeViolationsClampedToZero() {
        assertEquals(0L, FineCalculator.calculateFine(-2))
    }

    @Test
    fun formatCurrencyVnd_formatsWithDotSeparators() {
        assertEquals("0đ", FineCalculator.formatCurrencyVnd(0L))
        assertEquals("50.000đ", FineCalculator.formatCurrencyVnd(50_000L))
        assertEquals("150.000đ", FineCalculator.formatCurrencyVnd(150_000L))
    }
}
