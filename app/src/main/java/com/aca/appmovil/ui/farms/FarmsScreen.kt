package com.aca.appmovil.ui.farms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import com.aca.appmovil.domain.model.Farm
import com.aca.appmovil.domain.model.FarmDetails
import com.aca.appmovil.ui.components.EmptyStateCard
import com.aca.appmovil.ui.components.FeedbackBanner
import com.aca.appmovil.ui.components.ScreenHeader

@Composable
fun FarmsScreen(
    farms: List<Farm>,
    modifier: Modifier = Modifier,
    canEdit: Boolean = false,
    loading: Boolean = false,
    error: String? = null,
    saved: Boolean = false,
    onRefresh: () -> Unit = {},
    onSave: (Int?, FarmDetails) -> Unit = { _, _ -> },
) {
    var editingFarm by remember { mutableStateOf<Farm?>(null) }
    var showForm by remember { mutableStateOf(false) }
    LaunchedEffect(saved) { if (saved) showForm = false }
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenHeader("Mis fincas", "Consulta y administra las fincas asociadas a tu cuenta.")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onRefresh, enabled = !loading) { Text("Actualizar") }
            if (canEdit) Button(onClick = { editingFarm = null; showForm = true }) { Text("Agregar finca") }
        }
        if (loading) Text("Actualizando fincas...")
        if (error != null) FeedbackBanner(error, isError = true)
        if (farms.isEmpty() && !loading) {
            EmptyStateCard(
                title = "No hay fincas vinculadas",
                description = "Cuando tengas una finca asociada, aparecerá aquí.",
                icon = Icons.Filled.LocationOn,
            )
        }
        farms.forEach { farm ->
            FarmCard(farm, canEdit, onEdit = { editingFarm = farm; showForm = true })
        }
    }
    if (showForm) FarmFormDialog(
        farm = editingFarm,
        loading = loading,
        error = error,
        onDismiss = { showForm = false },
        onSave = onSave,
    )
}

@Composable
private fun FarmCard(farm: Farm, canEdit: Boolean, onEdit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    farm.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
            }
            if (farm.location.isNotBlank()) Text(farm.location, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (farm.crop.isNotBlank()) Text("Cultivo: ${farm.crop}")
            if (farm.hectares.isNotBlank()) Text("Área: ${farm.hectares} ha")
            if (canEdit) TextButton(onClick = onEdit, modifier = Modifier.align(Alignment.End)) { Text("Editar finca") }
        }
    }
}

@Composable
private fun FarmFormDialog(
    farm: Farm?,
    loading: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (Int?, FarmDetails) -> Unit,
) {
    var name by remember(farm?.id) { mutableStateOf(farm?.name.orEmpty()) }
    var location by remember(farm?.id) { mutableStateOf(farm?.location.orEmpty()) }
    var crop by remember(farm?.id) { mutableStateOf(farm?.crop.orEmpty()) }
    var hectares by remember(farm?.id) { mutableStateOf(farm?.hectares.orEmpty()) }
    val lettersAndSpaces = Regex("^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ ]{2,}$")
    val valid = listOf(name, location, crop).all { lettersAndSpaces.matches(it.trim()) } &&
        hectares.isNotBlank() && hectares.all { it in '0'..'9' }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (farm == null) "Registrar finca" else "Editar finca") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Ubicación") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = crop, onValueChange = { crop = it }, label = { Text("Cultivo principal") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = hectares, onValueChange = { hectares = it }, label = { Text("Hectáreas") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Nombre, ubicación y cultivo: mínimo 2 letras. Hectáreas: solo números.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(farm?.id, FarmDetails(name.trim(), location.trim(), crop.trim(), hectares)) },
                enabled = valid && !loading,
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
