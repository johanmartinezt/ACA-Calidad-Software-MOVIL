package com.aca.appmovil.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class CoffeePaymentsApiTest {
    @Test
    fun readsPaginatedPaymentsForTheSelectedFarm() = runBlocking {
        val api = CoffeePaymentsApi(object : ApiTransport {
            override fun request(method: String, path: String, body: String?): String {
                assertEquals("GET", method)
                assertEquals("/api/pagos/9?pagina=2", path)
                return """{"data":[{"finca":"La Esperanza","empleado":"Luz","fecha":"2026-12-20T12:00:00.000Z","valor":45000,"observacion":"Cosecha semanal"}],"totalPaginas":3}"""
            }
        })

        val page = api.history(9, 2)

        assertEquals(3, page.totalPages)
        assertEquals("Luz", page.records.single().employee)
        assertEquals("2026-12-20", page.records.single().date)
        assertEquals(BigDecimal("45000"), page.records.single().amountCop)
    }
}
