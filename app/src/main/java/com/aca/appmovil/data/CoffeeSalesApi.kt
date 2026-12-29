package com.aca.appmovil.data

import com.aca.appmovil.domain.MonthlyCoffeeStat
import com.aca.appmovil.domain.model.CoffeeSale
import com.aca.appmovil.domain.model.CoffeeSaleDetails
import com.aca.appmovil.domain.model.CoffeeType
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
class CoffeeSalesApi(private val transport: ApiTransport) {
    suspend fun salesForFarm(farmId: Int): List<CoffeeSale> = withContext(Dispatchers.IO) {
        val data = JsonParser.parseString(transport.request("GET", "/api/ventas/$farmId"))
            .asJsonObject.getAsJsonArray("data")
        data.map { item ->
            val sale = item.asJsonObject
            CoffeeSale(
                id = sale.get("id_venta").asInt,
                farmId = sale.get("id_finca").asInt,
                details = CoffeeSaleDetails(
                    soldOnDate = sale.get("fecha").asString.take(10),
                    quantityKg = sale.get("cantidad").asDouble,
                    totalValueCop = sale.get("valor").asBigDecimal,
                    coffeeType = coffeeType(sale.get("tipo_cafe").asString),
                ),
            )
        }
    }

    suspend fun saveSale(farmId: Int, saleId: Int?, details: CoffeeSaleDetails) =
        withContext(Dispatchers.IO) {
            val body = JsonObject().apply {
                addProperty("fecha", details.soldOnDate)
                addProperty("cantidad", details.quantityKg)
                addProperty("valor", details.totalValueCop)
                addProperty("tipo_cafe", details.coffeeType.apiValue)
                addProperty("id_finca", farmId)
            }.toString()
            val path = if (saleId == null) "/api/ventas" else "/api/ventas/editar/$saleId"
            transport.request(if (saleId == null) "POST" else "PUT", path, body)
        }

    suspend fun monthlyStats(farmId: Int, year: Int): Map<CoffeeType, List<MonthlyCoffeeStat>> =
        withContext(Dispatchers.IO) {
            val routes = mapOf(
                CoffeeType.CAFE_VERDE to "cafe-verde",
                CoffeeType.CAFE_SECO to "cafe-seco",
                CoffeeType.PASILLA to "pasilla",
            )
            routes.mapValues { (_, route) ->
                val data = JsonParser.parseString(
                    transport.request("GET", "/api/ventas/$route/$farmId/$year")
                ).asJsonObject.getAsJsonArray("data")
                data.map { item ->
                    val stat = item.asJsonObject
                    MonthlyCoffeeStat(
                        year = year,
                        month = stat.get("num_mes").asInt,
                        totalKilograms = stat.get("total_cantidad").asDouble,
                        totalCop = stat.get("total_valor").asBigDecimal,
                    )
                }
            }
        }

    private fun coffeeType(value: String): CoffeeType = CoffeeType.entries.firstOrNull {
        it.apiValue == value
    } ?: throw IllegalArgumentException("Tipo de café no reconocido: $value")
}
