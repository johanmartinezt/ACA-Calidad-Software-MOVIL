package com.aca.appmovil.ui.auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aca.appmovil.data.AuthRepositoryFactory
import com.aca.appmovil.data.ApiException
import com.aca.appmovil.BuildConfig
import com.aca.appmovil.domain.AuthRepository
import com.aca.appmovil.domain.model.AppSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val session: AppSession? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(AuthUiState())
    val state = mutableState.asStateFlow()

    fun login(identification: String, password: String) {
        if (state.value.isLoading) return
        logDebug("Inicio de sesión solicitado")
        viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true, error = null) }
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
                        error = "No se pudo conectar con GestCafé. Revisa la conexión y vuelve a intentar.",
                    )
                }
            }
        }
    }

    fun logout() {
        logDebug("Sesión cerrada")
        mutableState.value = AuthUiState()
    }

    private fun logDebug(message: String) {
        if (BuildConfig.DEBUG) Log.d("GestCafeAuth", message)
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
