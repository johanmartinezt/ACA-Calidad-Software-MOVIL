package com.aca.appmovil.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ArrobaPaymentTest {
    @Test
    fun usesWebFormulaForPricePerArroba() {
        assertEquals(4_000L, ArrobaPayment.amountCop(5, 10_000))
    }

    @Test
    fun refusesPaymentWithoutKilograms() {
        assertThrows(IllegalArgumentException::class.java) {
            ArrobaPayment.amountCop(0, 10_000)
        }
    }
}
