package com.aca.appmovil.domain

import com.aca.appmovil.domain.model.AppSession

interface AuthRepository {
    suspend fun login(identification: String, password: String): AppSession
}
