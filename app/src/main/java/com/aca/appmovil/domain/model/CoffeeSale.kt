package com.aca.appmovil.domain.model

import java.math.BigDecimal

/** Tipos de café comercializados en la finca. */
enum class CoffeeType {
    CAFE_VERDE,
    CAFE_SECO,
    PASILLA,
}
/** Venta de café registrada por las semanas transcurridas de un mes. */
data class CoffeeSale(
    val id: Int,
    val buyerName: String,
    /** Fecha del sistema en formato ISO-8601 (AAAA-MM-DD). */
    val soldOnDate: String,
    val year: Int,
    /** Mes del calendario, entre 1 y 12. */
    val month: Int,
    val kilogramsByWeek: Map<Int, Double>,
    /** Dinero total que el usuario indica que recibió por esta venta. */
    val totalReceivedCop: BigDecimal,
    val coffeeType: CoffeeType,
) {
    val totalKilograms: Double
        get() = kilogramsByWeek.values.sum()
}

/** Semana del calendario que cruza el mes, con límites ajustados a sus días. */
data class ProductionWeek(
    val number: Int,
    val firstDayOfMonth: Int,
    val lastDayOfMonth: Int,
    val isAvailableForEntry: Boolean = true,
)
