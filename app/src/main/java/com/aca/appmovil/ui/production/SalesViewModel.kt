package com.aca.appmovil.ui.production

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aca.appmovil.domain.CoffeeTypeChartData
import com.aca.appmovil.domain.ProductionAnalytics
import com.aca.appmovil.domain.ProductionCalendar
import com.aca.appmovil.domain.SalesRepository
import com.aca.appmovil.domain.model.CoffeeSale
import com.aca.appmovil.domain.model.CoffeeSaleDetails
import com.aca.appmovil.domain.model.Farm
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SalesUiState(
    val farms: List<Farm> = emptyList(),
    val selectedFarm: Farm? = null,
    val sales: List<CoffeeSale> = emptyList(),
    val salesLoading: Boolean = false,
    val salesSaving: Boolean = false,
    val salesError: String? = null,
    val selectedYear: Int = ProductionCalendar.currentYearMonthAndDay().first,
    val charts: List<CoffeeTypeChartData> = emptyList(),
    val analyticsLoading: Boolean = false,
    val analyticsError: String? = null,
)

class SalesViewModel : ViewModel() {
    private var repository: SalesRepository? = null
    private val mutableState = MutableStateFlow(SalesUiState())
    val state = mutableState.asStateFlow()
    private var salesJob: Job? = null
    private var analyticsJob: Job? = null
    private var saveJob: Job? = null

    fun startSession(repository: SalesRepository) {
        val selectedFarmId = state.value.selectedFarm?.id
        clearSession()
        this.repository = repository
        mutableState.value = SalesUiState(
            farms = repository.farms,
            selectedFarm = repository.farms.firstOrNull { it.id == selectedFarmId }
                ?: repository.farms.firstOrNull(),
        )
        loadSales()
    }

    fun selectFarm(farm: Farm) {
        val repository = repository ?: return
        require(repository.farms.any { it.id == farm.id }) { "Finca no disponible." }
        if (farm.id == state.value.selectedFarm?.id) return
        analyticsJob?.cancel()
        mutableState.update { it.copy(selectedFarm = farm, sales = emptyList(), charts = emptyList()) }
        loadSales()
    }

    fun selectYear(year: Int) {
        mutableState.update { it.copy(selectedYear = year) }
        refreshStatistics()
    }

    fun refreshSales() {
        loadSales()
    }

    fun refreshStatistics() {
        val repository = repository ?: return
        analyticsJob?.cancel()
        val farmId = state.value.selectedFarm?.id ?: return
        val year = state.value.selectedYear
        analyticsJob = viewModelScope.launch {
            mutableState.update { it.copy(analyticsLoading = true, analyticsError = null, charts = emptyList()) }
            try {
                val stats = repository.monthlyStats(farmId, year)
                mutableState.update {
                    it.copy(
                        charts = ProductionAnalytics.chartsFromMonthlyStats(year, stats),
                        analyticsLoading = false,
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.update {
                    it.copy(
                        analyticsLoading = false,
                        analyticsError = error.message ?: "No se pudieron cargar las estadísticas.",
                    )
                }
            }
        }
    }

    fun saveSale(saleId: Int?, details: CoffeeSaleDetails) {
        val repository = repository ?: return
        if (state.value.salesSaving) return
        val farmId = state.value.selectedFarm?.id ?: return
        saveJob = viewModelScope.launch {
            mutableState.update { it.copy(salesSaving = true, salesError = null) }
            try {
                require(saleId == null || state.value.sales.any { it.id == saleId && it.farmId == farmId }) {
                    "La venta no pertenece a la finca seleccionada."
                }
                repository.saveSale(farmId, saleId, details)
                val sales = repository.salesForFarm(farmId)
                mutableState.update { it.copy(sales = sales, salesSaving = false) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.update {
                    it.copy(
                        salesSaving = false,
                        salesError = error.message ?: "No se pudo guardar la venta.",
                    )
                }
            }
        }
    }

    fun clearSession() {
        salesJob?.cancel()
        analyticsJob?.cancel()
        saveJob?.cancel()
        repository?.clearSession()
        repository = null
        mutableState.value = SalesUiState()
    }

    private fun loadSales() {
        val repository = repository ?: return
        salesJob?.cancel()
        val farmId = state.value.selectedFarm?.id ?: return
        salesJob = viewModelScope.launch {
            mutableState.update { it.copy(salesLoading = true, salesError = null) }
            try {
                val sales = repository.salesForFarm(farmId)
                mutableState.update { it.copy(sales = sales, salesLoading = false) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.update {
                    it.copy(
                        salesLoading = false,
                        salesError = error.message ?: "No se pudieron cargar las ventas.",
                    )
                }
            }
        }
    }

}
