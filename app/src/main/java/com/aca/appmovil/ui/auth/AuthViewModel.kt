package com.aca.appmovil.ui.auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aca.appmovil.BuildConfig
import com.aca.appmovil.data.ApiException
import com.aca.appmovil.data.AuthRepositoryFactory
import com.aca.appmovil.data.SubscriptionRegistrationException
import com.aca.appmovil.data.UserAlreadyRegisteredException
import com.aca.appmovil.domain.AuthRepository
import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.domain.model.Farm
import com.aca.appmovil.domain.model.FarmDetails
import com.aca.appmovil.domain.model.RegisterUserRequest
import com.aca.appmovil.domain.model.RegistrationResult
import com.aca.appmovil.domain.model.ResetPasswordRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val CONNECTION_ERROR_MESSAGE =
    "No se pudo conectar con GuestCafé. Revisa la conexión y vuelve a intentar."

data class AuthUiState(
    val session: AppSession? = null,
    val pendingOwnerSession: AppSession? = null,
    val registeredFarmsCount: Int = 0,
    val farmSavedEvent: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val infoMessage: String? = null,
    val registrationCompletedRole: String? = null,
    val resetPasswordCompleted: Boolean = false,
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(AuthUiState())
    val state = mutableState.asStateFlow()

    fun login(identification: String, password: String) {
        if (state.value.isLoading) return
        logDebug("Inicio de sesión solicitado")
        viewModelScope.launch {
            mutableState.update {
                it.copy(
                    isLoading = true,
                    error = null,
                    infoMessage = null,
                    registrationCompletedRole = null,
                    resetPasswordCompleted = false,
                )
            }
            try {
                val session = repository.login(identification, password)
                logDebug("Sesión iniciada; fincas vinculadas: ${session.farms.size}")
                mutableState.update { it.copy(session = session, isLoading = false) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: ApiException) {
                logDebug("Inicio de sesión rechazado: HTTP ${error.statusCode}")
                val message = when (error.statusCode) {
                    401 -> "Identificación o contraseña incorrecta."
                    403 -> "La cuenta todavía no está habilitada para ingresar."
                    else -> "No se pudo iniciar sesión. Intenta nuevamente."
                }
                mutableState.update { it.copy(isLoading = false, error = message) }
            } catch (error: Exception) {
                logDebug("Error de conexión en login: ${error.javaClass.simpleName}")
                mutableState.update {
                    it.copy(
                        isLoading = false,
                        error = CONNECTION_ERROR_MESSAGE,
                    )
                }
            }
        }
    }

    fun registerUser(request: RegisterUserRequest) {
        if (state.value.isLoading) return
        logDebug("Registro de usuario solicitado (${request.role})")
        viewModelScope.launch {
            mutableState.update {
                it.copy(
                    isLoading = true,
                    error = null,
                    infoMessage = null,
                    registrationCompletedRole = null,
                )
            }
            try {
                val result = repository.registerUser(request)
                handleRegistrationResult(role = request.role, result = result)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                handleRegistrationError(error)
            }
        }
    }

    private fun handleRegistrationResult(role: String, result: RegistrationResult) {
        when (result) {
            is RegistrationResult.Authenticated -> handleAuthenticatedRegistration(role, result.session)
            is RegistrationResult.PendingActivation -> {
                mutableState.update {
                    it.copy(
                        isLoading = false,
                        registrationCompletedRole = role,
                        infoMessage = result.message,
                    )
                }
            }
        }
    }

    private fun handleAuthenticatedRegistration(role: String, session: AppSession) {
        if (role == "PROPIETARIO") {
            mutableState.update {
                it.copy(
                    pendingOwnerSession = session,
                    registeredFarmsCount = session.farms.size,
                    farmSavedEvent = 0,
                    isLoading = false,
                )
            }
        } else {
            mutableState.update {
                it.copy(
                    isLoading = false,
                    registrationCompletedRole = role,
                    infoMessage = "Usuario registrado correctamente. Ya puedes iniciar sesión.",
                )
            }
        }
    }

    private fun handleRegistrationError(error: Exception) {
        val message = when (error) {
            is UserAlreadyRegisteredException -> {
                logDebug("Registro rechazado: ${error.javaClass.simpleName}")
                "Ya existe un usuario con ese número de identificación."
            }

            is SubscriptionRegistrationException -> {
                logDebug("Error de suscripción en registro: ${error.javaClass.simpleName}")
                "El usuario se creó, pero no se pudo confirmar su suscripción. No repitas el registro; revisa el estado de la cuenta con el administrador."
            }

            is ApiException -> {
                logDebug("Registro rechazado: HTTP ${error.statusCode}")
                registerApiErrorMessage(error.statusCode)
            }

            else -> {
                logDebug("Error de conexión en registro: ${error.javaClass.simpleName}")
                CONNECTION_ERROR_MESSAGE
            }
        }
        mutableState.update { it.copy(isLoading = false, error = message) }
    }

    private fun registerApiErrorMessage(statusCode: Int): String = when (statusCode) {
        400 -> "Revisa los datos ingresados e intenta nuevamente."
        403 -> "No tienes permiso para completar este registro."
        409 -> "Ya existe un usuario con ese número de identificación o correo."
        else -> "No se pudo registrar el usuario (HTTP $statusCode)."
    }

    fun registerFarm(details: FarmDetails) {
        if (state.value.isLoading) return
        val ownerSession = state.value.pendingOwnerSession ?: run {
            mutableState.update {
                it.copy(error = "No hay una sesión de propietario activa. Inicia sesión nuevamente.")
            }
            return
        }
        logDebug("Registro de finca solicitado")
        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true, error = null) }
            try {
                val updatedSession = repository.registerFarm(ownerSession, details)
                logDebug("Finca registrada; total sincronizadas: ${updatedSession.farms.size}")
                mutableState.update {
                    it.copy(
                        pendingOwnerSession = updatedSession,
                        registeredFarmsCount = updatedSession.farms.size,
                        farmSavedEvent = it.farmSavedEvent + 1,
                        isLoading = false,
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: ApiException) {
                logDebug("Registro de finca rechazado: HTTP ${error.statusCode}")
                val message = when (error.statusCode) {
                    400 -> "Revisa los datos de la finca e intenta nuevamente."
                    401, 403 -> "No autorizado para registrar la finca. Inicia sesión e inténtalo de nuevo."
                    409 -> "Ya existe una finca con datos duplicados."
                    else -> "No se pudo registrar la finca (HTTP ${error.statusCode})."
                }
                mutableState.update { it.copy(isLoading = false, error = message) }
            } catch (error: Exception) {
                logDebug("Error de conexión al registrar finca: ${error.javaClass.simpleName}")
                mutableState.update {
                    it.copy(
                        isLoading = false,
                        error = CONNECTION_ERROR_MESSAGE,
                    )
                }
            }
        }
    }

    fun finishOwnerRegistration() {
        mutableState.update { current ->
            val pending = current.pendingOwnerSession ?: return@update current
            current.copy(
                session = pending,
                pendingOwnerSession = null,
                registeredFarmsCount = 0,
                farmSavedEvent = 0,
                error = null,
                infoMessage = null,
            )
        }
    }

    fun cancelPendingRegistration() {
        mutableState.update {
            it.copy(
                pendingOwnerSession = null,
                registeredFarmsCount = 0,
                farmSavedEvent = 0,
                error = null,
            )
        }
    }

    fun resetPassword(request: ResetPasswordRequest) {
        if (state.value.isLoading) return
        logDebug("Restablecimiento de contraseña solicitado")
        viewModelScope.launch {
            mutableState.update {
                it.copy(
                    isLoading = true,
                    error = null,
                    infoMessage = null,
                    resetPasswordCompleted = false,
                )
            }
            try {
                repository.resetPassword(request)
                mutableState.update {
                    it.copy(
                        isLoading = false,
                        resetPasswordCompleted = true,
                        infoMessage = "Contraseña actualizada correctamente. Ya puedes iniciar sesión.",
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: ApiException) {
                logDebug("Restablecimiento rechazado: HTTP ${error.statusCode}")
                val message = when (error.statusCode) {
                    400 -> "Revisa la identificación y la nueva contraseña."
                    401, 403 -> "El servidor exige verificación adicional para cambiar la contraseña."
                    404 -> "No se encontró un usuario con ese número de identificación."
                    else -> "No se pudo actualizar la contraseña (HTTP ${error.statusCode})."
                }
                mutableState.update { it.copy(isLoading = false, error = message) }
            } catch (error: Exception) {
                logDebug("Error de conexión en restablecimiento: ${error.javaClass.simpleName}")
                mutableState.update {
                    it.copy(
                        isLoading = false,
                        error = CONNECTION_ERROR_MESSAGE,
                    )
                }
            }
        }
    }

    fun syncSessionFarms(farms: List<Farm>) {
        mutableState.update { current ->
            val active = current.session ?: return@update current
            if (farms.isEmpty() || active.farms == farms) return@update current
            current.copy(session = active.withFarms(farms))
        }
    }

    fun clearError() {
        mutableState.update { it.copy(error = null) }
    }

    fun consumeCompletionEvents() {
        mutableState.update {
            it.copy(
                infoMessage = null,
                registrationCompletedRole = null,
                resetPasswordCompleted = false,
            )
        }
    }

    fun logout() {
        logDebug("Sesión cerrada")
        mutableState.value = AuthUiState()
    }

    private fun logDebug(message: String) {
        if (BuildConfig.DEBUG) Log.d("GuestCafeAuth", message)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(AuthViewModel::class.java))
                return AuthViewModel(AuthRepositoryFactory.create()) as T
            }
        }
    }
}