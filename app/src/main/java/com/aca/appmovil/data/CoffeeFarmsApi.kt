package com.aca.appmovil.data

import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.domain.model.Farm
import com.aca.appmovil.domain.model.FarmDetails
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CoffeeFarmsApi(private val transport: ApiTransport) {
    suspend fun list(session: AppSession): List<Farm> = withContext(Dispatchers.IO) {
        val path = when (session.role) {
            "PROPIETARIO" -> "/api/fincas/${session.userId}"
            "ADMINISTRADOR" -> "/api/fincas/admin/${session.userId}"
            else -> throw IllegalArgumentException("Rol no compatible con fincas.")
        }
        JsonParser.parseString(transport.request("GET", path))
            .asJsonObject.getAsJsonArray("data").map { item ->
                val farm = item.asJsonObject
                val relation = if (session.role == "PROPIETARIO") "id_propietario" else "id_administrador"
                require(farm.get(relation).asString == session.userId) {
                    "El servidor devolvió una finca no vinculada con este usuario."
                }
                Farm(
                    id = farm.get("id_finca").asInt,
                    name = farm.get("nombre").asString,
                    location = farm.get("ubicacion")?.takeUnless { it.isJsonNull }?.asString.orEmpty(),
                    crop = farm.get("cultivo")?.takeUnless { it.isJsonNull }?.asString.orEmpty(),
                    hectares = farm.get("hectareas")?.takeUnless { it.isJsonNull }?.asString.orEmpty(),
                )
            }
    }

    suspend fun save(session: AppSession, farmId: Int?, details: FarmDetails) =
        withContext(Dispatchers.IO) {
            require(session.role == "PROPIETARIO") { "Solo el propietario puede modificar fincas desde esta pantalla." }
            require(farmId == null || session.farms.any { it.id == farmId }) {
                "La finca no pertenece a esta sesión."
            }
            val body = JsonObject().apply {
                addProperty("nombre", details.name.trim())
                addProperty("ubicacion", details.location.trim())
                addProperty("cultivo", details.crop.trim())
                addProperty("hectareas", details.hectares.trim())
                addProperty("id_propietario", session.userId)
            }
            val path = if (farmId == null) "/api/fincas" else "/api/fincas/editar/$farmId"
            transport.request(if (farmId == null) "POST" else "PUT", path, body.toString())
        }
}
