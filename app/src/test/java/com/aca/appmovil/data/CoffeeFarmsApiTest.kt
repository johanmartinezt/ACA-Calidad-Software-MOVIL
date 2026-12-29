package com.aca.appmovil.data

import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.domain.model.Farm
import com.aca.appmovil.domain.model.FarmDetails
import com.google.gson.JsonParser
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CoffeeFarmsApiTest {
    private val session = AppSession("123", "Ana", "PROPIETARIO", "token", listOf(Farm(9, "La Esperanza")))

    @Test
    fun readsFarmFieldsFromOwnerResponse() = runBlocking {
        val api = CoffeeFarmsApi(object : ApiTransport {
            override fun request(method: String, path: String, body: String?): String {
                assertEquals("GET", method)
                assertEquals("/api/fincas/123", path)
                return """{"data":[{"id_finca":9,"nombre":"La Esperanza","ubicacion":"Pitalito","cultivo":"Café","hectareas":4,"id_propietario":"123"}]}"""
            }
        })

        val farm = api.list(session).single()
        assertEquals("Pitalito", farm.location)
        assertEquals("4", farm.hectares)
    }

    @Test
    fun sendsOwnerAndFarmFieldsWhenCreating() = runBlocking {
        var payload = ""
        val api = CoffeeFarmsApi(object : ApiTransport {
            override fun request(method: String, path: String, body: String?): String {
                assertEquals("POST", method)
                assertEquals("/api/fincas", path)
                payload = body.orEmpty()
                return """{"message":"Finca registrada"}"""
            }
        })

        api.save(session, null, FarmDetails("Nueva", "Huila", "Café", "3"))

        val body = JsonParser.parseString(payload).asJsonObject
        assertEquals("123", body.get("id_propietario").asString)
        assertEquals("Nueva", body.get("nombre").asString)
        assertEquals("3", body.get("hectareas").asString)
    }

    @Test
    fun rejectsEditingFarmOutsideTheSession() {
        val api = CoffeeFarmsApi(object : ApiTransport {
            override fun request(method: String, path: String, body: String?): String = error("No debe invocarse")
        })

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { api.save(session, 88, FarmDetails("Nueva", "Huila", "Café", "3")) }
        }
    }
}
