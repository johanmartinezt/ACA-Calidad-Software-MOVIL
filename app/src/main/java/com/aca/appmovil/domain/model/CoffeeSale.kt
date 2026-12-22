package com.aca.appmovil.domain.model

import java.math.BigDecimal

enum class CoffeeType(val apiValue: String) {
    CAFE_VERDE("CAFÉ VERDE"),
    CAFE_SECO("CAFÉ SECO"),
    PASILLA("PASILLA"),
}

data class CoffeeSaleDetails(
    val soldOnDate: String,
    val quantityKg: Double,
    val totalValueCop: BigDecimal,
    val coffeeType: CoffeeType,
) {
    val year: Int get() = soldOnDate.substring(0, 4).toInt()
    val month: Int get() = soldOnDate.substring(5, 7).toInt()
}

data class CoffeeSale(
    val id: Int,
    val farmId: Int,
    val details: CoffeeSaleDetails,
)

data class ProductionWeek(
    val number: Int,
    val firstDayOfMonth: Int,
    val lastDayOfMonth: Int,
)
