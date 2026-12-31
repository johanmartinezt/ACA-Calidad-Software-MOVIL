package com.aca.appmovil.data

import com.aca.appmovil.domain.model.RegisterUserRequest
import com.aca.appmovil.domain.model.RegistrationResult
import com.aca.appmovil.domain.model.ResetPasswordRequest
import com.google.gson.JsonParser
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CoffeeAuthApiTest {
    @Test
    fun ownerRegistrationCreatesUserAndSubscription() = runBlocking {
        val calls = mutableListOf<Triple<String, String, String>>()
        val api = CoffeeAuthApi { _ ->
            object : ApiTransport {
                override fun request(method: String, path: String, body: String?): String {
                    calls += Triple(method, path, body.orEmpty())
                    return if (method == "GET") """{"existe":false}""" else """{"message":"Registrado"}"""
                }
            }
        }
        val request = RegisterUserRequest(
            role = "PROPIETARIO",
            documentType = "CÉDULA DE CIUDADANIA",
            identification = "123",
            names = "Ana",
            lastNames = "Pérez",
            phone = "3001234567",
            email = "ana@example.com",
            password = "clave-segura",
        )

        val result = api.registerUser(request)

        assertTrue(result is RegistrationResult.PendingActivation)
        assertEquals(
            listOf("/api/usuarios/verificarUsuario/123", "/api/usuarios", "/api/suscripciones"),
            calls.map { it.second },
        )
        assertEquals(listOf("GET", "POST", "POST"), calls.map { it.first })
        val user = JsonParser.parseString(calls[1].third).asJsonObject
        assertEquals(
            setOf("rol", "tipo_documento", "no_identificacion", "nombres", "apellidos", "celular", "correo", "password"),
            user.keySet(),
        )
        assertEquals("123", user.get("no_identificacion").asString)
        assertEquals("PROPIETARIO", user.get("rol").asString)
        assertEquals("clave-segura", user.get("password").asString)
        assertEquals("ana@example.com", user.get("correo").asString)
        val subscription = JsonParser.parseString(calls[2].third).asJsonObject
        assertEquals(setOf("id_usuario"), subscription.keySet())
        assertEquals("123", subscription.get("id_usuario").asString)
    }

    @Test
    fun administratorRegistrationDoesNotCreateSubscription() = runBlocking {
        val calls = mutableListOf<Triple<String, String, String>>()
        val api = CoffeeAuthApi { _ ->
            object : ApiTransport {
                override fun request(method: String, path: String, body: String?): String {
                    calls += Triple(method, path, body.orEmpty())
                    return if (method == "GET") """{"existe":false}""" else """{"message":"Registrado"}"""
                }
            }
        }
        val request = RegisterUserRequest(
            role = "ADMINISTRADOR",
            documentType = "CÉDULA DE CIUDADANIA",
            identification = "456",
            names = "Luis",
            lastNames = "Gómez",
            phone = "3001234567",
            email = null,
            password = "clave-segura",
        )

        api.registerUser(request)

        assertEquals(listOf("/api/usuarios/verificarUsuario/456", "/api/usuarios"), calls.map { it.second })
        val user = JsonParser.parseString(calls[1].third).asJsonObject
        assertEquals("", user.get("correo").asString)
    }

    @Test
    fun existingUserIsNotRegisteredAgain() {
        val paths = mutableListOf<String>()
        val api = CoffeeAuthApi { _ ->
            object : ApiTransport {
                override fun request(method: String, path: String, body: String?): String {
                    paths += path
                    return """{"existe":true}"""
                }
            }
        }
        val request = RegisterUserRequest(
            role = "PROPIETARIO",
            documentType = "CÉDULA DE CIUDADANIA",
            identification = "123",
            names = "Ana",
            lastNames = "Pérez",
            phone = "3001234567",
            email = "ana@example.com",
            password = "clave-segura",
        )

        assertThrows(UserAlreadyRegisteredException::class.java) {
            runBlocking { api.registerUser(request) }
        }

        assertEquals(listOf("/api/usuarios/verificarUsuario/123"), paths)
    }

    @Test
    fun duplicateReportedByRegistrationEndpointHasClearError() {
        val api = CoffeeAuthApi { _ ->
            object : ApiTransport {
                override fun request(method: String, path: String, body: String?): String {
                    if (method == "GET") return """{"existe":false}"""
                    throw ApiException(500, """{"error":"El usuario ya existe"}""")
                }
            }
        }
        val request = RegisterUserRequest(
            role = "PROPIETARIO",
            documentType = "CÉDULA DE CIUDADANIA",
            identification = "123",
            names = "Ana",
            lastNames = "Pérez",
            phone = "3001234567",
            email = "ana@example.com",
            password = "clave-segura",
        )

        assertThrows(UserAlreadyRegisteredException::class.java) {
            runBlocking { api.registerUser(request) }
        }
    }

    @Test
    fun failedSubscriptionReportsPartialRegistration() {
        val api = CoffeeAuthApi { _ ->
            object : ApiTransport {
                override fun request(method: String, path: String, body: String?): String {
                    if (path == "/api/suscripciones") throw ApiException(500, "Error de prueba")
                    return """{"message":"Usuario registrado"}"""
                }
            }
        }
        val request = RegisterUserRequest(
            role = "PROPIETARIO",
            documentType = "CÉDULA DE CIUDADANIA",
            identification = "123",
            names = "Ana",
            lastNames = "Pérez",
            phone = "3001234567",
            email = null,
            password = "clave-segura",
        )

        val error = assertThrows(SubscriptionRegistrationException::class.java) {
            runBlocking { api.registerUser(request) }
        }

        assertTrue(error.message.orEmpty().contains("suscripción"))
    }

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
