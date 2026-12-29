package com.aca.appmovil.ui.farms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aca.appmovil.data.FarmsRepositoryFactory
import com.aca.appmovil.domain.FarmsRepository
import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.domain.model.Farm
import com.aca.appmovil.domain.model.FarmDetails
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FarmsUiState(
    val farms: List<Farm> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
)

class FarmsViewModel : ViewModel() {
    private val mutableState = MutableStateFlow(FarmsUiState())
    val state = mutableState.asStateFlow()
    private var session: AppSession? = null
    private var repository: FarmsRepository? = null
    private var requestJob: Job? = null

    fun startSession(session: AppSession) {
        if (this.session?.userId == session.userId && this.session?.token == session.token) return
        requestJob?.cancel()
        this.session = session
        repository = FarmsRepositoryFactory.create(session)
        mutableState.value = FarmsUiState(farms = session.farms)
        refresh()
    }

    fun refresh() {
        val session = session ?: return
        val repository = repository ?: return
        if (state.value.loading) return
        requestJob = viewModelScope.launch {
            mutableState.update { it.copy(loading = true, error = null, saved = false) }
            try {
                val farms = repository.list(session)
                mutableState.update { it.copy(farms = farms, loading = false) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.update { it.copy(loading = false, error = "No se pudieron actualizar las fincas.") }
            }
        }
    }

    fun save(farmId: Int?, details: FarmDetails) {
        val session = session ?: return
        val repository = repository ?: return
        if (state.value.loading) return
        requestJob = viewModelScope.launch {
            mutableState.update { it.copy(loading = true, error = null, saved = false) }
            var writeSucceeded = false
            try {
                val currentSession = session.withFarms(state.value.farms)
                repository.save(currentSession, farmId, details)
                writeSucceeded = true
                val farms = repository.list(session)
                mutableState.update { it.copy(farms = farms, loading = false, saved = true) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                val message = if (writeSucceeded) {
                    "La finca se guardó, pero no se pudo actualizar la lista. Pulsa Actualizar."
                } else {
                    "No se pudo guardar la finca. Revisa los datos y vuelve a intentar."
                }
                mutableState.update { it.copy(loading = false, saved = writeSucceeded, error = message) }
            }
        }
    }

    fun clearSession() {
        requestJob?.cancel()
        session = null
        repository = null
        mutableState.value = FarmsUiState()
    }
}
