package com.aca.appmovil.data

import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.domain.model.FarmDetails
import com.aca.appmovil.domain.model.RegisterUserRequest
import com.aca.appmovil.domain.model.RegistrationResult
import com.aca.appmovil.domain.model.ResetPasswordRequest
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
            parseAuthenticatedSession(response, identification)
        }

    suspend fun registerUser(request: RegisterUserRequest): RegistrationResult =
        withContext(Dispatchers.IO) {
            val payload = buildRegisterPayload(request)
            val rawResponse = transportForToken(null).request(
                method = "POST",
                path = REGISTER_USER_PATH,
                body = payload.toString(),
            )
            // Si el backend devuelve usuario + token en el registro, reutilizamos esa sesión directamente
            val sessionJson = extractSessionJson(rawResponse)
            if (sessionJson != null) {
                return@withContext RegistrationResult.Authenticated(
                    parseAuthenticatedSession(sessionJson, request.identification),
                )
            }

            // Si no devuelve token, intentamos iniciar sesión automáticamente
            authenticateAfterRegister(request)
        }

    private fun buildRegisterPayload(request: RegisterUserRequest): JsonObject =
        JsonObject().apply {
            addProperty("rol", request.role)
            // Ajusta estas 3 llaves si tu backend usa otros nombres (ej. telefono, email)
            addProperty("tipo_documento", request.documentType)
            addProperty("no_identificacion", request.identification)
            addProperty("nombres", request.names)
            addProperty("apellidos", request.lastNames)
            addProperty("celular", request.phone)
            if (!request.email.isNullOrBlank()) {
                addProperty("correo", request.email)
            }
            addProperty("password", request.password)
        }

    private fun extractSessionJson(rawResponse: String): JsonObject? {
        if (rawResponse.isBlank()) return null
        val parsed = runCatching {
            JsonParser.parseString(rawResponse).takeIf { it.isJsonObject }?.asJsonObject
        }.getOrNull() ?: return null
        val hasSession = parsed.has("token") &&
                !parsed.get("token").isJsonNull &&
                parsed.has("usuario") &&
                parsed.get("usuario").isJsonObject
        return parsed.takeIf { hasSession }
    }

    private suspend fun authenticateAfterRegister(
        request: RegisterUserRequest,
    ): RegistrationResult =
        try {
            RegistrationResult.Authenticated(login(request.identification, request.password))
        } catch (error: ApiException) {
            if (error.statusCode != 403) throw error
            val message = if (request.role == "PROPIETARIO") {
                "Usuario creado, pero tu cuenta aún no está habilitada para registrar fincas."
            } else {
                "Usuario registrado. Tu cuenta está pendiente de habilitación para iniciar sesión."
            }
            RegistrationResult.PendingActivation(message)
        }

    suspend fun registerFarm(session: AppSession, details: FarmDetails): AppSession =
        withContext(Dispatchers.IO) {
            val farmsApi = CoffeeFarmsApi(transportForToken(session.token))
            farmsApi.save(session, farmId = null, details = details)
            session.withFarms(farmsApi.list(session))
        }

    suspend fun resetPassword(request: ResetPasswordRequest) =
        withContext(Dispatchers.IO) {
            val payload = JsonObject().apply {
                addProperty("no_identificacion", request.identification)
                // Ajusta esta llave si tu backend espera "password"
                addProperty("nueva_password", request.newPassword)
            }
            transportForToken(null).request(
                method = RESET_PASSWORD_METHOD,
                path = RESET_PASSWORD_PATH,
                body = payload.toString(),
            )
        }

    private suspend fun parseAuthenticatedSession(response: JsonObject, expectedId: String): AppSession {        val user = response.getAsJsonObject("usuario")
        val userId = user.get("no_identificacion").asString
        require(userId == expectedId) { "La identidad recibida no coincide con la solicitada." }
        val role = user.get("rol").asString
        val token = response.get("token").asString
        require(token.isNotBlank()) { "El servidor no entregó un token de sesión." }

        val session = AppSession(
            userId = userId,
            displayName = listOfNotNull(
                user.get("nombres")?.takeUnless { it.isJsonNull }?.asString,
                user.get("apellidos")?.takeUnless { it.isJsonNull }?.asString,
            ).joinToString(" "),
            role = role,
            token = token,
            farms = emptyList(),
        )
        return session.withFarms(CoffeeFarmsApi(transportForToken(token)).list(session))
    }

    companion object {
        // Confirma estas rutas y método HTTP contra los endpoints reales de tu servidor
        private const val REGISTER_USER_PATH = "/api/usuarios/registro"
        private const val RESET_PASSWORD_PATH = "/api/usuarios/restablecer-password"
        private const val RESET_PASSWORD_METHOD = "POST"
    }
}