package com.aca.appmovil.ui.production

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.aca.appmovil.R
import com.aca.appmovil.domain.model.Farm

@Composable
internal fun FarmSelector(farms: List<Farm>, selected: Farm, onSelect: (Farm) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(stringResource(R.string.production_farm_label), style = MaterialTheme.typography.labelLarge)
        Box {
            TextButton(onClick = { expanded = true }) {
                Text(selected.name)
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                farms.forEach { farm ->
                    DropdownMenuItem(
                        text = { Text(farm.name) },
                        onClick = {
                            onSelect(farm)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}
