package com.aca.appmovil.data

import com.aca.appmovil.BuildConfig
import com.aca.appmovil.domain.AuthRepository
import com.aca.appmovil.domain.model.AppSession

object AuthRepositoryFactory {
    fun create(): AuthRepository {
        val apiUrl = BuildConfig.GESTCAFE_API_URL
        require(apiUrl.startsWith("https://")) { "La API de autenticación debe usar HTTPS." }
        return RemoteAuthRepository(
            CoffeeAuthApi { token -> HttpApiTransport(apiUrl) { token } }
        )
    }
}

private class RemoteAuthRepository(private val api: CoffeeAuthApi) : AuthRepository {
    override suspend fun login(identification: String, password: String): AppSession =
        api.login(identification, password)
}
