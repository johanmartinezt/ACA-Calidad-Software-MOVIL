package com.aca.appmovil.data

import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.domain.model.FarmDetails
import com.aca.appmovil.domain.model.RegisterUserRequest
import com.aca.appmovil.domain.model.RegistrationResult
import com.aca.appmovil.domain.model.ResetPasswordRequest
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SubscriptionRegistrationException(cause: Throwable) :
    Exception("No se pudo confirmar la suscripción del usuario registrado.", cause)

class UserAlreadyRegisteredException : Exception("El usuario ya está registrado.")

class CoffeeAuthApi(private val transportForToken: (String?) -> ApiTransport) {
    suspend fun login(identification: String, password: String): AppSession =
        withContext(Dispatchers.IO) {
            val credentials = JsonObject().apply {
                addProperty(FIELD_IDENTIFICATION, identification)
                addProperty("password", password)
            }
            val response = JsonParser.parseString(
                transportForToken(null).request("POST", "/api/usuarios/login", credentials.toString())
            ).asJsonObject
            parseAuthenticatedSession(response, identification)
        }

    suspend fun registerUser(request: RegisterUserRequest): RegistrationResult =
        withContext(Dispatchers.IO) {
            if (userExists(request.identification)) throw UserAlreadyRegisteredException()
            val payload = buildRegisterPayload(request)
            try {
                transportForToken(null).request(
                    method = "POST",
                    path = REGISTER_USER_PATH,
                    body = payload.toString(),
                )
            } catch (error: ApiException) {
                val backendError = runCatching {
                    JsonParser.parseString(error.responseBody).asJsonObject.get("error").asString
                }.getOrNull()
                if (backendError == "El usuario ya existe") throw UserAlreadyRegisteredException()
                throw error
            }
            if (request.role == "PROPIETARIO") {
                val subscription = JsonObject().apply {
                    addProperty("id_usuario", request.identification)
                }
                try {
                    transportForToken(null).request(
                        method = "POST",
                        path = REGISTER_SUBSCRIPTION_PATH,
                        body = subscription.toString(),
                    )
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    throw SubscriptionRegistrationException(error)
                }
            }
            RegistrationResult.PendingActivation(
                "Usuario registrado. La cuenta debe estar habilitada antes de iniciar sesión.",
            )
        }

    private fun userExists(identification: String): Boolean =
        try {
            val response = transportForToken(null).request(
                method = "GET",
                path = "/api/usuarios/verificarUsuario/$identification",
            )
            JsonParser.parseString(response).asJsonObject.get("existe").asBoolean
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            false
        }

    private fun buildRegisterPayload(request: RegisterUserRequest): JsonObject =
        JsonObject().apply {
            addProperty("rol", request.role)
            addProperty("tipo_documento", request.documentType)
            addProperty(FIELD_IDENTIFICATION, request.identification)
            addProperty("nombres", request.names)
            addProperty("apellidos", request.lastNames)
            addProperty("celular", request.phone)
            addProperty("correo", request.email?.trim().orEmpty())
            addProperty("password", request.password)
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
                addProperty("password", request.newPassword)
            }
            transportForToken(null).request(
                method = "PUT",
                path = "/api/usuarios/reset-password/${request.identification}",
                body = payload.toString(),
            )
        }

    private suspend fun parseAuthenticatedSession(response: JsonObject, expectedId: String): AppSession {
        val user = response.getAsJsonObject("usuario")
        val userId = user.get(FIELD_IDENTIFICATION).asString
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
        private const val REGISTER_USER_PATH = "/api/usuarios"
        private const val REGISTER_SUBSCRIPTION_PATH = "/api/suscripciones"
        private const val FIELD_IDENTIFICATION = "no_identificación"
    }
}