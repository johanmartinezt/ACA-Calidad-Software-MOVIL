package com.aca.appmovil.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aca.appmovil.domain.model.FarmDetails
import com.aca.appmovil.ui.components.GestCafeWordmark

private val FARM_LETTERS_AND_SPACES = Regex("^[a-zA-ZñÑáéíóúÁÉÍÓÚüÜ\\s]+$")

@Composable
fun RegisterFarmScreen(
    onRegisterFarm: (FarmDetails) -> Unit,
    onFinish: () -> Unit,
    onBackToLogin: () -> Unit,
    registeredCount: Int = 0,
    farmSavedEvent: Int = 0,
    isLoading: Boolean = false,
    errorMessage: String? = null,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var crop by rememberSaveable { mutableStateOf("") }
    var hectares by rememberSaveable { mutableStateOf("") }
    var showValidationError by rememberSaveable { mutableStateOf(false) }
    var showAddAnotherDialog by rememberSaveable { mutableStateOf(false) }
    var lastHandledEvent by rememberSaveable { mutableStateOf(farmSavedEvent) }

    LaunchedEffect(farmSavedEvent) {
        if (farmSavedEvent > lastHandledEvent) {
            lastHandledEvent = farmSavedEvent
            showAddAnotherDialog = true
        }
    }

    val trimmedName = name.trim()
    val validName = trimmedName.length >= 2 && FARM_LETTERS_AND_SPACES.matches(trimmedName)
    val trimmedLocation = location.trim()
    val validLocation = trimmedLocation.length >= 2 && FARM_LETTERS_AND_SPACES.matches(trimmedLocation)
    val trimmedCrop = crop.trim()
    val validCrop = trimmedCrop.length >= 2 && FARM_LETTERS_AND_SPACES.matches(trimmedCrop)
    val validHectares = hectares.isNotBlank() && hectares.all { it in '0'..'9' }

    val allValid = validName && validLocation && validCrop && validHectares

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalCafe,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(40.dp),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    GestCafeWordmark(style = MaterialTheme.typography.headlineMedium)
                }

                Text(
                    text = "Registrar finca",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = "Completa los datos iniciales de tu finca cafetera.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (registeredCount > 0) {
                    Text(
                        text = if (registeredCount == 1) {
                            "1 finca guardada en tu cuenta."
                        } else {
                            "$registeredCount fincas guardadas en tu cuenta."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it.uppercase()
                        showValidationError = false
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nombre de la finca") },
                    singleLine = true,
                    isError = showValidationError && !validName,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
                if (showValidationError && !validName) {
                    Text(
                        text = "Solo letras y espacios (mínimo 2 caracteres).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                OutlinedTextField(
                    value = location,
                    onValueChange = {
                        location = it.uppercase()
                        showValidationError = false
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Ubicación de la finca") },
                    singleLine = true,
                    isError = showValidationError && !validLocation,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
                if (showValidationError && !validLocation) {
                    Text(
                        text = "Solo letras y espacios (mínimo 2 caracteres).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                OutlinedTextField(
                    value = crop,
                    onValueChange = {
                        crop = it.uppercase()
                        showValidationError = false
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Cultivo principal") },
                    singleLine = true,
                    isError = showValidationError && !validCrop,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
                if (showValidationError && !validCrop) {
                    Text(
                        text = "Solo letras y espacios (mínimo 2 caracteres).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                OutlinedTextField(
                    value = hectares,
                    onValueChange = {
                        hectares = it
                        showValidationError = false
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Hectáreas") },
                    singleLine = true,
                    isError = showValidationError && !validHectares,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                )
                if (showValidationError && !validHectares) {
                    Text(
                        text = "Debe contener solo números.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        if (!allValid) {
                            showValidationError = true
                        } else {
                            onRegisterFarm(
                                FarmDetails(
                                    name = trimmedName,
                                    location = trimmedLocation,
                                    crop = trimmedCrop,
                                    hectares = hectares.trim(),
                                ),
                            )
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Text(
                            text = "Registrar",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }

                if (registeredCount > 0) {
                    TextButton(
                        onClick = onFinish,
                        enabled = !isLoading,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    ) {
                        Text("Ir a mis fincas")
                    }
                }

                TextButton(
                    onClick = onBackToLogin,
                    enabled = !isLoading,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text("Volver a iniciar sesión")
                }
            }
        }
    }

    if (showAddAnotherDialog) {
        AlertDialog(
            onDismissRequest = { showAddAnotherDialog = false },
            title = { Text("Finca registrada") },
            text = {
                Text("La finca ya quedó guardada en tu cuenta. ¿Deseas agregar otra?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        name = ""
                        location = ""
                        crop = ""
                        hectares = ""
                        showValidationError = false
                        showAddAnotherDialog = false
                    },
                ) {
                    Text("Sí, agregar otra")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddAnotherDialog = false
                        onFinish()
                    },
                ) {
                    Text("Finalizar")
                }
            },
        )
    }
}