package com.aca.appmovil.data

import com.aca.appmovil.BuildConfig
import com.aca.appmovil.domain.AuthRepository
import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.domain.model.FarmDetails
import com.aca.appmovil.domain.model.RegisterUserRequest
import com.aca.appmovil.domain.model.RegistrationResult
import com.aca.appmovil.domain.model.ResetPasswordRequest

object AuthRepositoryFactory {
    fun create(): AuthRepository {
        val apiUrl = BuildConfig.GESTCAFE_API_URL
        require(apiUrl.startsWith("https://")) { "La API de autenticación debe usar HTTPS." }
        return RemoteAuthRepository(
            CoffeeAuthApi { token -> HttpApiTransport(apiUrl) { token } },
        )
    }
}

private class RemoteAuthRepository(private val api: CoffeeAuthApi) : AuthRepository {
    override suspend fun login(identification: String, password: String): AppSession =
        api.login(identification, password)

    override suspend fun registerUser(request: RegisterUserRequest): RegistrationResult =
        api.registerUser(request)

    override suspend fun registerFarm(session: AppSession, details: FarmDetails): AppSession =
        api.registerFarm(session, details)

    override suspend fun resetPassword(request: ResetPasswordRequest) {
        api.resetPassword(request)
    }
}