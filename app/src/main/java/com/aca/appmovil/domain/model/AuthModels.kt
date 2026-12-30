package com.aca.appmovil.domain.model

data class RegisterUserRequest(
    val role: String,
    val documentType: String,
    val identification: String,
    val names: String,
    val lastNames: String,
    val phone: String,
    val email: String?,
    val password: String,
)

data class ResetPasswordRequest(
    val identification: String,
    val newPassword: String,
)

sealed interface RegistrationResult {
    data class Authenticated(val session: AppSession) : RegistrationResult
    data class PendingActivation(val message: String) : RegistrationResult
}