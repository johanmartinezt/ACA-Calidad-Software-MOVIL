package com.aca.appmovil.ui.management

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aca.appmovil.data.DailyManagementRepositoryFactory
import com.aca.appmovil.data.ApiException
import com.aca.appmovil.domain.ArrobaPayment
import com.aca.appmovil.domain.DailyManagementRepository
import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.domain.model.AssignedWorker
import com.aca.appmovil.domain.model.EmployeeOption
import com.aca.appmovil.domain.model.DailyMovement
import com.aca.appmovil.domain.model.Farm
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

data class DailyManagementState(
    val farm: Farm? = null,
    val weekId: Int? = null,
    val assignments: List<AssignedWorker> = emptyList(),
    val employeeOptions: List<EmployeeOption> = emptyList(),
    val pricePerArrobaCop: Long = 10_000,
    val loading: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val historyAssignmentId: Int? = null,
    val historyType: MovementType? = null,
    val history: List<DailyMovement> = emptyList(),
    val historyLoading: Boolean = false,
    val historyError: String? = null,
)

enum class MovementType { KILOGRAMS, ADVANCES }

class DailyManagementViewModel : ViewModel() {
    private val mutableState = MutableStateFlow(DailyManagementState())
    val state = mutableState.asStateFlow()
    private var session: AppSession? = null
    private var repository: DailyManagementRepository? = null
    private var loadJob: Job? = null
    private var searchJob: Job? = null
    private var writeJob: Job? = null
    private var historyJob: Job? = null

    fun startSession(session: AppSession) {
        val newAccount = this.session?.userId != session.userId || this.session?.token != session.token
        if (newAccount) {
            loadJob?.cancel()
            searchJob?.cancel()
            writeJob?.cancel()
            historyJob?.cancel()
            mutableState.value = DailyManagementState()
        }
        this.session = session
        repository = DailyManagementRepositoryFactory.create(session)
        val selectedId = state.value.farm?.id
        val farm = session.farms.firstOrNull { it.id == selectedId } ?: session.farms.firstOrNull()
        if (farm?.id != selectedId) {
            mutableState.update { it.copy(farm = farm, weekId = null, assignments = emptyList()) }
            refresh()
        } else if (farm != state.value.farm) {
            mutableState.update { it.copy(farm = farm) }
        }
    }

    fun selectFarm(farm: Farm) {
        if (state.value.saving) return
        val session = session ?: return
        require(session.farms.any { it.id == farm.id })
        loadJob?.cancel()
        searchJob?.cancel()
        historyJob?.cancel()
        mutableState.update { it.copy(farm = farm, weekId = null, assignments = emptyList(), employeeOptions = emptyList()) }
        refresh()
    }

    fun changePrice(pricePerArrobaCop: Long) {
        require(pricePerArrobaCop in 5_000L..20_000L && pricePerArrobaCop % 500 == 0L)
        mutableState.update { it.copy(pricePerArrobaCop = pricePerArrobaCop) }
    }

    fun refresh() {
        val repository = repository ?: return
        val farmId = state.value.farm?.id ?: return
        if (state.value.saving) return
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            mutableState.update { it.copy(loading = true, error = null, message = null) }
            try {
                val weekId = repository.activeWeek(farmId)
                val assignments = if (weekId == null) emptyList() else repository.assignments(farmId)
                mutableState.update { it.copy(weekId = weekId, assignments = assignments, loading = false) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.update { it.copy(loading = false, error = "No se pudo actualizar la gestión de esta finca.") }
            }
        }
    }

    fun searchEmployees(name: String) {
        val repository = repository ?: return
        if (name.isBlank()) {
            mutableState.update { it.copy(employeeOptions = emptyList()) }
            return
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            try {
                val options = repository.searchEmployees(name)
                mutableState.update { it.copy(employeeOptions = options, error = null) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.update { it.copy(error = "No se pudo buscar trabajadores.") }
            }
        }
    }

    fun createEmployee(name: String) = write("Trabajador registrado") {
        require(name.trim().matches(Regex("^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ ]+$")))
        this.createEmployee(name.trim())
    }

    fun createWeek(startDate: String, endDate: String) = write("Semana registrada") {
        val farmId = state.value.farm?.id ?: error("Selecciona una finca.")
        require(state.value.weekId == null) { "La finca ya tiene una semana activa." }
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }
        val start = runCatching { dateFormat.parse(startDate) }.getOrNull()
        val end = runCatching { dateFormat.parse(endDate) }.getOrNull()
        require(start != null && end != null && !end.before(start)) { "Revisa las fechas de la semana." }
        this.createWeek(farmId, startDate, endDate)
    }

    fun finishWeek() = write("Semana finalizada") {
        this.finishWeek(state.value.weekId ?: error("No hay semana activa."))
    }

    fun assignEmployee(employeeId: Int) = write("Trabajador asignado") {
        val weekId = state.value.weekId ?: error("Crea una semana antes de asignar trabajadores.")
        require(state.value.assignments.none { it.employeeId == employeeId }) {
            "El trabajador ya está asignado a esta semana."
        }
        this.assignEmployee(employeeId, weekId)
        mutableState.update { it.copy(employeeOptions = emptyList()) }
    }

    fun recordKilograms(assignmentId: Int, kilograms: Int) = write("Kilos registrados") {
        require(kilograms > 0)
        requireAssigned(assignmentId)
        this.recordKilograms(assignmentId, kilograms)
    }

    fun recordAdvance(assignmentId: Int, amountCop: Long) = write("Adelanto registrado") {
        require(amountCop > 0)
        requireAssigned(assignmentId)
        this.recordAdvance(assignmentId, amountCop)
    }

    fun recordPayment(assignmentId: Int) = write("Pago registrado") {
        val worker = requireAssigned(assignmentId)
        require(worker.kilograms > 0) { "Registra kilos antes de pagar." }
        val price = state.value.pricePerArrobaCop
        this.recordPayment(
            assignmentId,
            ArrobaPayment.amountCop(worker.kilograms, price),
            ArrobaPayment.description(worker.kilograms, price),
        )
    }

    fun showHistory(assignmentId: Int, type: MovementType) {
        val repository = repository ?: return
        requireAssigned(assignmentId)
        historyJob?.cancel()
        historyJob = viewModelScope.launch {
            mutableState.update {
                it.copy(
                    historyAssignmentId = assignmentId,
                    historyType = type,
                    history = emptyList(),
                    historyLoading = true,
                    historyError = null,
                )
            }
            try {
                val history = when (type) {
                    MovementType.KILOGRAMS -> repository.kilogramHistory(assignmentId)
                    MovementType.ADVANCES -> repository.advanceHistory(assignmentId)
                }
                mutableState.update { it.copy(history = history, historyLoading = false) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                mutableState.update {
                    it.copy(historyLoading = false, historyError = "No se pudo consultar el historial.")
                }
            }
        }
    }

    fun closeHistory() {
        historyJob?.cancel()
        mutableState.update {
            it.copy(
                historyAssignmentId = null,
                historyType = null,
                history = emptyList(),
                historyLoading = false,
                historyError = null,
            )
        }
    }

    fun clearSession() {
        loadJob?.cancel()
        searchJob?.cancel()
        writeJob?.cancel()
        historyJob?.cancel()
        session = null
        repository = null
        mutableState.value = DailyManagementState()
    }

    private fun requireAssigned(assignmentId: Int): AssignedWorker =
        state.value.assignments.firstOrNull { it.assignmentId == assignmentId }
            ?: error("El trabajador no está asignado a la semana activa.")

    private fun write(successMessage: String, operation: suspend DailyManagementRepository.() -> Unit) {
        val repository = repository ?: return
        if (state.value.saving || state.value.loading) return
        val farmId = state.value.farm?.id ?: return
        loadJob?.cancel()
        writeJob = viewModelScope.launch {
            mutableState.update { it.copy(saving = true, error = null, message = null) }
            var saved = false
            try {
                repository.operation()
                saved = true
                val weekId = repository.activeWeek(farmId)
                val assignments = if (weekId == null) emptyList() else repository.assignments(farmId)
                mutableState.update {
                    it.copy(weekId = weekId, assignments = assignments, saving = false, message = successMessage)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                val message = if (saved) {
                    "La operación se guardó, pero no se pudo actualizar la pantalla. Pulsa Actualizar."
                } else when (error) {
                    is IllegalArgumentException -> error.message ?: "Revisa los datos ingresados."
                    is ApiException -> "El servidor rechazó la operación (HTTP ${error.statusCode})."
                    else -> "No se pudo completar la operación. Revisa la conexión."
                }
                mutableState.update { it.copy(saving = false, error = message) }
            }
        }
    }
}
