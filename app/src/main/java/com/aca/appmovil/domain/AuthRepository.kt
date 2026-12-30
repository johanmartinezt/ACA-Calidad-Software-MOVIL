package com.aca.appmovil.domain

import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.domain.model.FarmDetails
import com.aca.appmovil.domain.model.RegisterUserRequest
import com.aca.appmovil.domain.model.RegistrationResult
import com.aca.appmovil.domain.model.ResetPasswordRequest

interface AuthRepository {
    suspend fun login(identification: String, password: String): AppSession
    suspend fun registerUser(request: RegisterUserRequest): RegistrationResult
    suspend fun registerFarm(session: AppSession, details: FarmDetails): AppSession
    suspend fun resetPassword(request: ResetPasswordRequest)
}