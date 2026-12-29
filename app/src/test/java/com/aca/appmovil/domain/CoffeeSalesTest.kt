package com.aca.appmovil.domain

import com.aca.appmovil.domain.model.CoffeeSaleDetails
import com.aca.appmovil.domain.model.CoffeeType
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CoffeeSalesTest {
    private val details = CoffeeSaleDetails("2026-12-21", 20.0, BigDecimal("100000"), CoffeeType.CAFE_SECO)

    @Test
    fun keepsSalesSeparatedByFarm() {
        val first = CoffeeSales.save(emptyList(), 1, null, details)
        val both = CoffeeSales.save(first, 2, null, details)

        assertEquals(listOf(1), CoffeeSales.forFarm(both, 1).map { it.id })
        assertEquals(listOf(2), CoffeeSales.forFarm(both, 2).map { it.id })
    }

    @Test
    fun updatesOnlyTheSelectedFarmsSale() {
        val sales = CoffeeSales.save(emptyList(), 1, null, details)
        val updated = details.copy(quantityKg = 30.0)

        val result = CoffeeSales.save(sales, 1, 1, updated)

        assertEquals(updated, result.single().details)
        assertThrows(IllegalArgumentException::class.java) { CoffeeSales.save(sales, 2, 1, updated) }
    }
}
