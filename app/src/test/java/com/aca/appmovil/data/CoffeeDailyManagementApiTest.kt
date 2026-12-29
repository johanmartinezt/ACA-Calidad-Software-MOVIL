package com.aca.appmovil.data

import com.google.gson.JsonParser
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CoffeeDailyManagementApiTest {
    @Test
    fun readsActiveWeekAndAssignmentsUsingWebFields() = runBlocking {
        val api = CoffeeDailyManagementApi(object : ApiTransport {
            override fun request(method: String, path: String, body: String?): String = when (path) {
                "/api/semanas/9" -> """{"data":14}"""
                "/api/asignaciones/9" -> """{"data":[{"id_asignacion":3,"id_empleado":5,"nombre":"Luz","id_semana":14,"kilos":20,"adelantos":1000}]}"""
                else -> error("Ruta inesperada: $path")
            }
        })

        assertEquals(14, api.activeWeek(9))
        val worker = api.assignments(9).single()
        assertEquals(3, worker.assignmentId)
        assertEquals(20, worker.kilograms)
        assertEquals(1000L, worker.advancesCop)
    }

    @Test
    fun noActiveWeekIsRepresentedAsNull() = runBlocking {
        val api = CoffeeDailyManagementApi(object : ApiTransport {
            override fun request(method: String, path: String, body: String?): String = """{"data":null}"""
        })

        assertNull(api.activeWeek(9))
    }

    @Test
    fun sendsPaymentWithAssignmentAndWebFieldNames() = runBlocking {
        var pathCalled = ""
        var payload = ""
        val api = CoffeeDailyManagementApi(object : ApiTransport {
            override fun request(method: String, path: String, body: String?): String {
                assertEquals("POST", method)
                pathCalled = path
                payload = body.orEmpty()
                return """{"message":"Pago Realizado"}"""
            }
        })

        api.recordPayment(3, 4_000, "Recolectó 5 kilos")

        val body = JsonParser.parseString(payload).asJsonObject
        assertEquals("/api/pagos", pathCalled)
        assertEquals(3, body.get("id_asignacion").asInt)
        assertEquals(4_000L, body.get("valor").asLong)
        assertEquals("Recolectó 5 kilos", body.get("observacion").asString)
    }

    @Test
    fun readsKilogramAndAdvanceHistoriesByAssignment() = runBlocking {
        val api = CoffeeDailyManagementApi(object : ApiTransport {
            override fun request(method: String, path: String, body: String?): String = when (path) {
                "/api/jornales/historial-kilos/3" ->
                    """{"data":[{"fecha":"2026-12-26T00:00:00.000Z","hora":"08:30 AM","kilos":12}]}"""
                "/api/adelantos/historial-adelantos/3" ->
                    """{"data":[{"fecha":"2026-12-26T00:00:00.000Z","hora":"09:00 AM","valor":2000}]}"""
                else -> error("Ruta inesperada: $path")
            }
        })

        assertEquals(12L, api.kilogramHistory(3).single().value)
        assertEquals(2_000L, api.advanceHistory(3).single().value)
    }
}
