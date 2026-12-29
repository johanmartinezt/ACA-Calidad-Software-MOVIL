package com.aca.appmovil.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Paid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aca.appmovil.domain.model.Farm
import com.aca.appmovil.ui.components.EmptyStateCard
import com.aca.appmovil.ui.components.FeedbackBanner
import com.aca.appmovil.ui.components.ScreenHeader
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PaymentsHistoryRemoteScreen(
    farms: List<Farm>,
    state: PaymentsHistoryState,
    onSelectFarm: (Farm) -> Unit,
    onSelectPage: (Int) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val currency = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO")) }
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenHeader("Historial de pagos", "Revisa los pagos registrados por finca.")
        if (farms.isEmpty()) {
            EmptyStateCard(
                title = "No hay fincas vinculadas",
                description = "Necesitas una finca para consultar sus pagos.",
                icon = Icons.Filled.Paid,
            )
            return@Column
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column {
                OutlinedButton(onClick = { menuOpen = true }, enabled = !state.loading) {
                    Text(state.farm?.name ?: "Elegir finca")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    farms.forEach { farm ->
                        DropdownMenuItem(
                            text = { Text(farm.name) },
                            onClick = { menuOpen = false; onSelectFarm(farm) },
                        )
                    }
                }
            }
            OutlinedButton(onClick = onRefresh, enabled = !state.loading) { Text("Actualizar") }
        }
        if (state.loading) Text("Consultando pagos...")
        if (state.error != null) FeedbackBanner(state.error, isError = true)
        if (!state.loading && state.error == null && state.records.isEmpty()) {
            EmptyStateCard(
                title = "Sin pagos en esta página",
                description = "Los pagos de la finca seleccionada aparecerán aquí.",
                icon = Icons.Filled.Paid,
            )
        }
        state.records.forEach { payment ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(payment.employee, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(payment.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        currency.format(payment.amountCop),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    if (payment.description.isNotBlank()) Text(payment.description, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (state.totalPages > 1) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onSelectPage(state.page - 1) }, enabled = state.page > 1 && !state.loading) {
                    Text("Anterior")
                }
                Text("${state.page} / ${state.totalPages}", modifier = Modifier.padding(top = 12.dp))
                OutlinedButton(onClick = { onSelectPage(state.page + 1) }, enabled = state.page < state.totalPages && !state.loading) {
                    Text("Siguiente")
                }
            }
        }
    }
}
