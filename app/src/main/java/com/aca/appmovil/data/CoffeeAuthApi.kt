package com.aca.appmovil.data

import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.domain.model.Farm
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CoffeeAuthApi(private val transportForToken: (String?) -> ApiTransport) {
    suspend fun login(identification: String, password: String): AppSession =
        withContext(Dispatchers.IO) {
            val credentials = JsonObject().apply {
                addProperty("no_identificacion", identification)
                addProperty("password", password)
            }
            val response = JsonParser.parseString(
                transportForToken(null).request("POST", "/api/usuarios/login", credentials.toString())
            ).asJsonObject
            val user = response.getAsJsonObject("usuario")
            val userId = user.get("no_identificacion").asString
            require(userId == identification) { "La identidad recibida no coincide con la solicitada." }
            val role = user.get("rol").asString
            val token = response.get("token").asString
            require(token.isNotBlank()) { "El servidor no entregó un token de sesión." }

            val farmRoute = when (role) {
                "PROPIETARIO" -> "/api/fincas/$userId"
                "ADMINISTRADOR" -> "/api/fincas/admin/$userId"
                else -> throw IllegalArgumentException("Rol no compatible con la gestión de fincas.")
            }
            val farmResponse = JsonParser.parseString(
                transportForToken(token).request("GET", farmRoute)
            ).asJsonObject.getAsJsonArray("data")
            val farms = farmResponse.map { item ->
                val farm = item.asJsonObject
                val relationshipField = if (role == "PROPIETARIO") "id_propietario" else "id_administrador"
                require(farm.get(relationshipField).asString == userId) {
                    "El servidor devolvió una finca no vinculada con este usuario."
                }
                Farm(id = farm.get("id_finca").asInt, name = farm.get("nombre").asString)
            }
            AppSession(
                userId = userId,
                displayName = listOfNotNull(
                    user.get("nombres")?.asString,
                    user.get("apellidos")?.asString,
                ).joinToString(" "),
                role = role,
                token = token,
                farms = farms,
            )
        }
}
