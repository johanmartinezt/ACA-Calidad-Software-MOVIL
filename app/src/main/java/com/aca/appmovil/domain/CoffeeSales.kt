package com.aca.appmovil.domain

import com.aca.appmovil.domain.model.CoffeeSale
import com.aca.appmovil.domain.model.CoffeeSaleDetails

object CoffeeSales {
    fun forFarm(sales: List<CoffeeSale>, farmId: Int): List<CoffeeSale> =
        sales.filter { it.farmId == farmId }

    fun save(
        sales: List<CoffeeSale>,
        farmId: Int,
        saleId: Int?,
        details: CoffeeSaleDetails,
    ): List<CoffeeSale> {
        if (saleId == null) {
            val nextId = (sales.maxOfOrNull { it.id } ?: 0) + 1
            return sales + CoffeeSale(id = nextId, farmId = farmId, details = details)
        }

        require(sales.any { it.id == saleId && it.farmId == farmId }) {
            "La venta no pertenece a la finca seleccionada."
        }
        return sales.map { sale ->
            if (sale.id == saleId) sale.copy(details = details) else sale
        }
    }
}
