package com.aca.appmovil.data

import com.aca.appmovil.domain.model.ResetPasswordRequest
import com.google.gson.JsonParser
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CoffeeAuthApiTest {
    @Test
    fun resetPasswordUsesBackendContract() = runBlocking {
        var tokenUsed: String? = "unused"
        var methodUsed = ""
        var pathUsed = ""
        var bodyUsed = ""
        val api = CoffeeAuthApi { token ->
            tokenUsed = token
            object : ApiTransport {
                override fun request(method: String, path: String, body: String?): String {
                    methodUsed = method
                    pathUsed = path
                    bodyUsed = body.orEmpty()
                    return """{"message":"Contraseña actualizada!"}"""
                }
            }
        }

        api.resetPassword(ResetPasswordRequest("123", "clave-nueva"))

        assertEquals(null, tokenUsed)
        assertEquals("PUT", methodUsed)
        assertEquals("/api/usuarios/reset-password/123", pathUsed)
        val payload = JsonParser.parseString(bodyUsed).asJsonObject
        assertEquals(setOf("password"), payload.keySet())
        assertEquals("clave-nueva", payload.get("password").asString)
    }

    @Test
    fun loginLoadsOnlyFarmsLinkedToTheReturnedOwner() = runBlocking {
        val calls = mutableListOf<Pair<String?, String>>()
        val api = CoffeeAuthApi { token ->
            object : ApiTransport {
                override fun request(method: String, path: String, body: String?): String {
                    calls += token to path
                    return when (path) {
                        "/api/usuarios/login" -> """{"token":"test-token","usuario":{"no_identificacion":"123","nombres":"Ana","apellidos":"Pérez","rol":"PROPIETARIO"}}"""
                        "/api/fincas/123" -> """{"data":[{"id_finca":9,"nombre":"La Esperanza","id_propietario":"123"}]}"""
                        else -> error("Ruta inesperada")
                    }
                }
            }
        }

        val session = api.login("123", "clave-de-prueba")

        assertEquals("123", session.userId)
        assertEquals(9, session.farms.single().id)
        assertEquals(null, calls.first().first)
        assertEquals("test-token", calls.last().first)
        assertEquals("/api/fincas/123", calls.last().second)
    }

    @Test
    fun rejectsFarmRowsLinkedToAnotherOwner() {
        val api = CoffeeAuthApi { _ ->
            object : ApiTransport {
                override fun request(method: String, path: String, body: String?): String =
                    if (path == "/api/usuarios/login") {
                        """{"token":"test-token","usuario":{"no_identificacion":"123","rol":"PROPIETARIO"}}"""
                    } else {
                        """{"data":[{"id_finca":9,"nombre":"Ajena","id_propietario":"999"}]}"""
                    }
            }
        }

        val error = assertThrows(IllegalArgumentException::class.java) {
            runBlocking { api.login("123", "clave-de-prueba") }
        }
        assertTrue(error.message!!.contains("no vinculada"))
    }

    @Test
    fun administratorCanStartWithNoAssignedFarms() = runBlocking {
        val paths = mutableListOf<String>()
        val api = CoffeeAuthApi { _ ->
            object : ApiTransport {
                override fun request(method: String, path: String, body: String?): String {
                    paths += path
                    return if (path == "/api/usuarios/login") {
                        """{"token":"test-token","usuario":{"no_identificacion":"456","rol":"ADMINISTRADOR"}}"""
                    } else {
                        """{"data":[]}"""
                    }
                }
            }
        }

        val session = api.login("456", "clave-de-prueba")

        assertTrue(session.farms.isEmpty())
        assertEquals("/api/fincas/admin/456", paths.last())
    }
}
