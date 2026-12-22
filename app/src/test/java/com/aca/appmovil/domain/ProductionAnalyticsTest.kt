package com.aca.appmovil.domain

import com.aca.appmovil.domain.model.CoffeeSale
import com.aca.appmovil.domain.model.CoffeeSaleDetails
import com.aca.appmovil.domain.model.CoffeeType
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Test

class ProductionAnalyticsTest {
    @Test
    fun groupsSalesByDateAndCoffeeType() {
        val sales = listOf(
            sale(1, "2026-02-03", 10.0, "100", CoffeeType.CAFE_SECO),
            sale(2, "2026-02-20", 15.5, "200", CoffeeType.CAFE_SECO),
            sale(3, "2026-03-01", 3.0, "40", CoffeeType.PASILLA),
            sale(4, "2025-02-01", 8.0, "80", CoffeeType.CAFE_SECO),
        )

        val charts = ProductionAnalytics.chartsForYear(sales, 2026)
        val dryFebruary = charts.first { it.coffeeType == CoffeeType.CAFE_SECO }.monthlyStats.single()

        assertEquals(2, charts.size)
        assertEquals(2, dryFebruary.month)
        assertEquals(25.5, dryFebruary.totalKilograms, 0.00001)
        assertEquals(BigDecimal("300"), dryFebruary.totalCop)
    }

    private fun sale(id: Int, date: String, quantity: Double, value: String, type: CoffeeType) = CoffeeSale(
        id = id,
        farmId = 1,
        details = CoffeeSaleDetails(date, quantity, BigDecimal(value), type),
    )
}
