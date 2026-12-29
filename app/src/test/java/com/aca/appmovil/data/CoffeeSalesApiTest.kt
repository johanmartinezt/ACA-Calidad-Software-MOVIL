package com.aca.appmovil.data

import com.aca.appmovil.domain.model.CoffeeSaleDetails
import com.aca.appmovil.domain.model.CoffeeType
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class CoffeeSalesApiTest {
    private class FakeTransport : ApiTransport {
        val calls = mutableListOf<Triple<String, String, String?>>()

        override fun request(method: String, path: String, body: String?): String {
            calls += Triple(method, path, body)
            return when {
                path == "/api/ventas/7" -> """{"data":[{"id_venta":12,"id_finca":7,"fecha":"2026-12-12T00:00:00.000Z","cantidad":18.5,"valor":"125000.00","tipo_cafe":"CAFÉ SECO"}]}"""
                path.contains("cafe-seco") -> """{"data":[{"num_mes":12,"total_cantidad":"18.5","total_valor":"125000.00"}]}"""
                else -> """{"data":[]}"""
            }
        }
    }

    @Test
    fun mapsSalesAndMonthlyStatisticsFromWebContract() = runBlocking {
        val transport = FakeTransport()
        val api = CoffeeSalesApi(transport)

        val sale = api.salesForFarm(7).single()
        assertEquals(12, sale.id)
        assertEquals(7, sale.farmId)
        assertEquals("2026-12-12", sale.details.soldOnDate)
        assertEquals(CoffeeType.CAFE_SECO, sale.details.coffeeType)
        assertEquals(BigDecimal("125000.00"), sale.details.totalValueCop)

        val stats = api.monthlyStats(7, 2026)
        assertEquals(12, stats[CoffeeType.CAFE_SECO]!!.single().month)
        assertEquals(3, transport.calls.count { it.first == "GET" && it.second.contains("/2026") })
    }

    @Test
    fun sendsOnlyFieldsExpectedBySalesApi() = runBlocking {
        val transport = FakeTransport()
        val api = CoffeeSalesApi(transport)
        val details = CoffeeSaleDetails("2026-12-12", 18.5, BigDecimal("125000"), CoffeeType.CAFE_VERDE)

        api.saveSale(7, null, details)
        val create = transport.calls.single()
        assertEquals("POST", create.first)
        assertEquals("/api/ventas", create.second)
        assertTrue(create.third!!.contains("\"tipo_cafe\":\"CAFÉ VERDE\""))
        assertTrue(create.third!!.contains("\"id_finca\":7"))

        api.saveSale(7, 12, details)
        assertEquals("PUT", transport.calls.last().first)
        assertEquals("/api/ventas/editar/12", transport.calls.last().second)
    }
}
