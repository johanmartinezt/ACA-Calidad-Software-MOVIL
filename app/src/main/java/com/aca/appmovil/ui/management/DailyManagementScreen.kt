package com.aca.appmovil.ui.management

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aca.appmovil.domain.ArrobaPayment
import com.aca.appmovil.domain.model.Farm
import com.aca.appmovil.ui.components.EmptyStateCard
import com.aca.appmovil.ui.components.FeedbackBanner
import com.aca.appmovil.ui.components.ScreenHeader
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DailyManagementScreen(
    farms: List<Farm>,
    state: DailyManagementState,
    onSelectFarm: (Farm) -> Unit,
    onChangePrice: (Long) -> Unit,
    onRefresh: () -> Unit,
    onCreateWeek: (String, String) -> Unit,
    onFinishWeek: () -> Unit,
    onCreateEmployee: (String) -> Unit,
    onSearchEmployees: (String) -> Unit,
    onAssignEmployee: (Int) -> Unit,
    onRecordKilograms: (Int, Int) -> Unit,
    onRecordAdvance: (Int, Long) -> Unit,
    onRecordPayment: (Int) -> Unit,
    onShowHistory: (Int, MovementType) -> Unit,
    onCloseHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var farmMenuOpen by remember { mutableStateOf(false) }
    var priceMenuOpen by remember { mutableStateOf(false) }
    var action by remember { mutableStateOf<ManagementAction?>(null) }
    var searchName by remember { mutableStateOf("") }
    val money = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO")) }
    val busy = state.loading || state.saving
    LaunchedEffect(state.message) { if (state.message != null) action = null }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenHeader(
            title = "Gestión diaria",
            description = "Organiza la semana, registra la recolección y consulta los pagos.",
        )
        if (farms.isEmpty()) {
            EmptyStateCard(
                title = "Aún no hay fincas",
                description = "Registra o vincula una finca para comenzar la gestión diaria.",
                icon = Icons.Filled.DateRange,
            )
            return@Column
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column {
                OutlinedButton(onClick = { farmMenuOpen = true }, enabled = !busy) {
                    Text(state.farm?.name ?: "Elegir finca")
                }
                DropdownMenu(expanded = farmMenuOpen, onDismissRequest = { farmMenuOpen = false }) {
                    farms.forEach { farm ->
                        DropdownMenuItem(text = { Text(farm.name) }, onClick = {
                            farmMenuOpen = false
                            onSelectFarm(farm)
                        })
                    }
                }
            }
            OutlinedButton(onClick = onRefresh, enabled = !busy) { Text("Actualizar") }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Tarifa de recolección", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Column {
                    OutlinedButton(onClick = { priceMenuOpen = true }) {
                        Text("Precio por arroba: ${money.format(state.pricePerArrobaCop)}")
                    }
                    DropdownMenu(expanded = priceMenuOpen, onDismissRequest = { priceMenuOpen = false }) {
                        (5_000L..20_000L step 500).forEach { price ->
                            DropdownMenuItem(text = { Text(money.format(price)) }, onClick = {
                                priceMenuOpen = false
                                onChangePrice(price)
                            })
                        }
                    }
                }
                Text(
                    "Esta tarifa se mantiene durante la sesión y no se guarda en el servidor.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (state.loading) Text("Cargando semana y trabajadores...")
        if (state.saving) Text("Guardando en GestCafé...")
        if (state.error != null) FeedbackBanner(state.error, isError = true)
        if (state.message != null) FeedbackBanner(state.message, isError = false)

        if (state.weekId == null) {
            EmptyStateCard(
                title = "Sin semana activa",
                description = "Crea una semana para asignar trabajadores y registrar kilos.",
                icon = Icons.Filled.DateRange,
            )
            Button(
                onClick = { action = ManagementAction.NewWeek },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Crear semana") }
        } else {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Semana activa #${state.weekId}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${state.assignments.sumOf { it.kilograms }} kg registrados · ${state.assignments.size} trabajadores",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { action = ManagementAction.NewEmployee }, enabled = !busy) {
                    Text("Registrar trabajador")
                }
                OutlinedButton(onClick = { action = ManagementAction.FinishWeek }, enabled = !busy) {
                    Text("Finalizar semana")
                }
            }
            OutlinedTextField(
                value = searchName,
                onValueChange = { searchName = it },
                label = { Text("Buscar trabajador para asignar") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedButton(onClick = { onSearchEmployees(searchName) }, enabled = searchName.isNotBlank() && !busy) {
                Text("Buscar")
            }
            state.employeeOptions.forEach { employee ->
                val assigned = state.assignments.any { it.employeeId == employee.id }
                OutlinedButton(onClick = { onAssignEmployee(employee.id) }, enabled = !assigned && !busy) {
                    Text(if (assigned) "${employee.name} · ya asignado" else "Asignar a ${employee.name}")
                }
            }
            Text("Trabajadores asignados", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (state.assignments.isEmpty() && !state.loading) {
                EmptyStateCard(
                    title = "Sin trabajadores asignados",
                    description = "Busca un trabajador o registra uno nuevo para esta semana.",
                    icon = Icons.Filled.DateRange,
                )
            }
            state.assignments.forEach { worker ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(worker.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("${worker.kilograms} kg recolectados · adelantos: ${money.format(worker.advancesCop)}")
                        if (worker.kilograms > 0) {
                            Text(
                                "Pago calculado: ${money.format(ArrobaPayment.amountCop(worker.kilograms, state.pricePerArrobaCop))}",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { action = ManagementAction.Kilograms(worker.assignmentId) }, enabled = !busy) {
                                Text("Kilos")
                            }
                            OutlinedButton(onClick = { action = ManagementAction.Advance(worker.assignmentId) }, enabled = !busy) {
                                Text("Adelanto")
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { onShowHistory(worker.assignmentId, MovementType.KILOGRAMS) }) {
                                Text("Historial kg")
                            }
                            TextButton(onClick = { onShowHistory(worker.assignmentId, MovementType.ADVANCES) }) {
                                Text("Historial adelantos")
                            }
                        }
                        if (worker.kilograms > 0) {
                            Button(onClick = { action = ManagementAction.Payment(worker.assignmentId) }, enabled = !busy) {
                                Text("Registrar pago")
                            }
                        }
                    }
                }
            }
        }
    }

    when (val selected = action) {
        ManagementAction.NewWeek -> WeekDialog(
            busy = busy,
            error = state.error,
            onDismiss = { action = null },
            onSave = onCreateWeek,
        )
        ManagementAction.NewEmployee -> TextEntryDialog(
            title = "Registrar trabajador",
            label = "Nombre",
            busy = busy,
            error = state.error,
            validValue = { it.trim().matches(Regex("^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ ]+$")) },
            onDismiss = { action = null },
            onSave = onCreateEmployee,
        )
        is ManagementAction.Kilograms -> TextEntryDialog(
            title = "Registrar kilos",
            label = "Kilos recolectados",
            busy = busy,
            error = state.error,
            validValue = { (it.toIntOrNull() ?: 0) > 0 },
            onDismiss = { action = null },
            onSave = { value -> onRecordKilograms(selected.assignmentId, value.toInt()) },
        )
        is ManagementAction.Advance -> TextEntryDialog(
            title = "Registrar adelanto",
            label = "Valor en COP",
            busy = busy,
            error = state.error,
            validValue = { (it.toLongOrNull() ?: 0L) > 0L },
            onDismiss = { action = null },
            onSave = { value -> onRecordAdvance(selected.assignmentId, value.toLong()) },
        )
        is ManagementAction.Payment -> {
            val worker = state.assignments.firstOrNull { it.assignmentId == selected.assignmentId }
            if (worker != null) AlertDialog(
                onDismissRequest = { action = null },
                title = { Text("Confirmar pago") },
                text = {
                    Text("${worker.name}: ${money.format(ArrobaPayment.amountCop(worker.kilograms, state.pricePerArrobaCop))}. Los adelantos se registran por separado y no se descuentan automáticamente de este pago.")
                },
                confirmButton = {
                    Button(onClick = { onRecordPayment(worker.assignmentId) }, enabled = !busy) { Text("Pagar") }
                },
                dismissButton = { TextButton(onClick = { action = null }) { Text("Cancelar") } },
            )
        }
        ManagementAction.FinishWeek -> AlertDialog(
            onDismissRequest = { action = null },
            title = { Text("Finalizar semana") },
            text = {
                Text("La semana dejará de aparecer como activa. Trabajadores aún sin pago: ${state.assignments.size}.")
            },
            confirmButton = { Button(onClick = onFinishWeek, enabled = !busy) { Text("Finalizar") } },
            dismissButton = { TextButton(onClick = { action = null }) { Text("Cancelar") } },
        )
        null -> Unit
    }
    if (state.historyAssignmentId != null && state.historyType != null) {
        AlertDialog(
            onDismissRequest = onCloseHistory,
            title = { Text(if (state.historyType == MovementType.KILOGRAMS) "Historial de kilos" else "Historial de adelantos") },
            text = {
                Column(modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                    if (state.historyLoading) Text("Consultando historial...")
                    else if (state.historyError != null) Text(state.historyError, color = MaterialTheme.colorScheme.error)
                    else if (state.history.isEmpty()) Text("No hay movimientos registrados.")
                    state.history.forEach { movement ->
                        val value = if (state.historyType == MovementType.KILOGRAMS) {
                            "${movement.value} kg"
                        } else money.format(movement.value)
                        Text("${movement.date} ${movement.time} · $value", modifier = Modifier.padding(vertical = 6.dp))
                    }
                }
            },
            confirmButton = { TextButton(onClick = onCloseHistory) { Text("Cerrar") } },
        )
    }
}

private sealed interface ManagementAction {
    data object NewWeek : ManagementAction
    data object NewEmployee : ManagementAction
    data class Kilograms(val assignmentId: Int) : ManagementAction
    data class Advance(val assignmentId: Int) : ManagementAction
    data class Payment(val assignmentId: Int) : ManagementAction
    data object FinishWeek : ManagementAction
}

@Composable
private fun WeekDialog(busy: Boolean, error: String?, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva semana") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(startDate, { startDate = it }, label = { Text("Inicio (AAAA-MM-DD)") })
                OutlinedTextField(endDate, { endDate = it }, label = { Text("Fin (AAAA-MM-DD)") })
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(startDate, endDate) }, enabled = !busy && startDate.length == 10 && endDate.length == 10) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun TextEntryDialog(
    title: String,
    label: String,
    busy: Boolean,
    error: String?,
    validValue: (String) -> Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var value by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(modifier = Modifier.heightIn(max = 300.dp).verticalScroll(rememberScrollState())) {
                OutlinedTextField(value, { value = it }, label = { Text(label) }, singleLine = true)
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = { Button(onClick = { onSave(value) }, enabled = !busy && validValue(value)) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
