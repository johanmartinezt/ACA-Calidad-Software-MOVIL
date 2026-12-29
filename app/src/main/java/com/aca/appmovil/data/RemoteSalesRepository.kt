package com.aca.appmovil.data

import com.aca.appmovil.domain.MonthlyCoffeeStat
import com.aca.appmovil.domain.SalesRepository
import com.aca.appmovil.domain.model.CoffeeSale
import com.aca.appmovil.domain.model.CoffeeSaleDetails
import com.aca.appmovil.domain.model.CoffeeType
import com.aca.appmovil.domain.model.Farm

class RemoteSalesRepository(
    override val farms: List<Farm>,
    private val api: CoffeeSalesApi,
) : SalesRepository {

    override suspend fun salesForFarm(farmId: Int): List<CoffeeSale> {
        requireConfiguredFarm(farmId)
        return api.salesForFarm(farmId).also { sales ->
            require(sales.all { it.farmId == farmId }) {
                "La respuesta contiene ventas de otra finca."
            }
        }
    }

    override suspend fun saveSale(farmId: Int, saleId: Int?, details: CoffeeSaleDetails) {
        requireConfiguredFarm(farmId)
        api.saveSale(farmId, saleId, details)
    }

    override suspend fun monthlyStats(
        farmId: Int,
        year: Int,
    ): Map<CoffeeType, List<MonthlyCoffeeStat>> {
        requireConfiguredFarm(farmId)
        return api.monthlyStats(farmId, year)
    }

    override fun clearSession() = Unit

    private fun requireConfiguredFarm(farmId: Int) {
        require(farms.any { it.id == farmId }) { "Finca no vinculada con esta sesión." }
    }
}
