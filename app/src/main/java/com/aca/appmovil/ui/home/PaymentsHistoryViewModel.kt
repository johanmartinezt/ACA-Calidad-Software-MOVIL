package com.aca.appmovil.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aca.appmovil.data.PaymentsRepositoryFactory
import com.aca.appmovil.domain.PaymentsRepository
import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.domain.model.Farm
import com.aca.appmovil.domain.model.PaymentRecord
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PaymentsHistoryState(
    val farm: Farm? = null,
    val page: Int = 1,
    val totalPages: Int = 0,
    val records: List<PaymentRecord> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

class PaymentsHistoryViewModel : ViewModel() {
    private val mutableState = MutableStateFlow(PaymentsHistoryState())
    val state = mutableState.asStateFlow()
    private var session: AppSession? = null
    private var repository: PaymentsRepository? = null
    private var loadJob: Job? = null

    fun startSession(session: AppSession) {
        if (this.session?.userId != session.userId || this.session?.token != session.token) {
            loadJob?.cancel()
            mutableState.value = PaymentsHistoryState()
        }
        this.session = session
        repository = PaymentsRepositoryFactory.create(session)
        val currentFarmId = state.value.farm?.id
        val farm = session.farms.firstOrNull { it.id == currentFarmId } ?: session.farms.firstOrNull()
        if (farm?.id != currentFarmId) mutableState.value = PaymentsHistoryState(farm = farm)
        else if (farm != state.value.farm) mutableState.update { it.copy(farm = farm) }
    }

    fun selectFarm(farm: Farm) {
        val session = session ?: return
        require(session.farms.any { it.id == farm.id })
        loadJob?.cancel()
        mutableState.value = PaymentsHistoryState(farm = farm)
        refresh()
    }

    fun selectPage(page: Int) {
        if (page < 1 || page > state.value.totalPages) return
        mutableState.update { it.copy(page = page) }
        refresh()
    }

    fun refresh() {
        val repository = repository ?: return
        val farm = state.value.farm ?: return
        val page = state.value.page
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            mutableState.update { it.copy(loading = true, error = null) }
            try {
                val result = repository.history(farm.id, page)
                mutableState.update { it.copy(records = result.records, totalPages = result.totalPages, loading = false) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.update { it.copy(loading = false, error = "No se pudo consultar el historial de pagos.") }
            }
        }
    }

    fun clearSession() {
        loadJob?.cancel()
        session = null
        repository = null
        mutableState.value = PaymentsHistoryState()
    }
}
