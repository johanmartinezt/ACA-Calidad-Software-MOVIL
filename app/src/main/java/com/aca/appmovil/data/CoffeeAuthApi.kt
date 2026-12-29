package com.aca.appmovil.data

import com.aca.appmovil.domain.model.AppSession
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

            val session = AppSession(
                userId = userId,
                displayName = listOfNotNull(
                    user.get("nombres")?.asString,
                    user.get("apellidos")?.asString,
                ).joinToString(" "),
                role = role,
                token = token,
                farms = emptyList(),
            )
            session.withFarms(CoffeeFarmsApi(transportForToken(token)).list(session))
        }
}
