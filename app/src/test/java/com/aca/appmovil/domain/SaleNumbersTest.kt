package com.aca.appmovil.domain

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SaleNumbersTest {
    @Test
    fun acceptsDecimalCommaAndPoint() {
        assertEquals(1.25, SaleNumbers.quantity("1,25")!!, 0.00001)
        assertEquals(BigDecimal("12.50"), SaleNumbers.value("12.50"))
    }

    @Test
    fun rejectsMissingNegativeAndMalformedValues() {
        listOf("", "-1", "1.2.3", "NaN", "1e3").forEach { input ->
            assertNull(SaleNumbers.quantity(input))
            assertNull(SaleNumbers.value(input))
        }
        assertNull(SaleNumbers.quantity("0"))
        assertNull(SaleNumbers.value("0"))
        assertNull(SaleNumbers.quantity("0,5"))
        assertNull(SaleNumbers.value("0,5"))
    }

    @Test
    fun formatsValuesWithoutScientificNotation() {
        assertEquals("1200", SaleNumbers.forInput(BigDecimal("1200.00")))
    }
}
