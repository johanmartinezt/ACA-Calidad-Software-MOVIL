package com.aca.appmovil.ui.farms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aca.appmovil.domain.model.Farm

@Composable
fun FarmsScreen(farms: List<Farm>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Mis fincas", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        if (farms.isEmpty()) {
            Text(
                "No hay fincas vinculadas a esta cuenta.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        farms.forEach { farm ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(farm.name, style = MaterialTheme.typography.titleMedium)
                    Text("Identificador ${farm.id}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
