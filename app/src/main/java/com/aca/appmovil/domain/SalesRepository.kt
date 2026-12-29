package com.aca.appmovil.domain

import com.aca.appmovil.domain.model.CoffeeSale
import com.aca.appmovil.domain.model.CoffeeSaleDetails
import com.aca.appmovil.domain.model.CoffeeType
import com.aca.appmovil.domain.model.Farm

interface SalesRepository {
    val farms: List<Farm>

    suspend fun salesForFarm(farmId: Int): List<CoffeeSale>

    suspend fun saveSale(farmId: Int, saleId: Int?, details: CoffeeSaleDetails)

    suspend fun monthlyStats(farmId: Int, year: Int): Map<CoffeeType, List<MonthlyCoffeeStat>>

    fun clearSession()
}
