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
import androidx.compose.runtime.mutableIntStateOf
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
private const val FARM_TEXT_ERROR = "Solo letras y espacios (mínimo 2 caracteres)."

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
    var lastHandledEvent by rememberSaveable { mutableIntStateOf(farmSavedEvent) }

    LaunchedEffect(farmSavedEvent) {
        if (farmSavedEvent > lastHandledEvent) {
            lastHandledEvent = farmSavedEvent
            showAddAnotherDialog = true
        }
    }

    val trimmedName = name.trim()
    val validName = isValidFarmText(trimmedName)
    val trimmedLocation = location.trim()
    val validLocation = isValidFarmText(trimmedLocation)
    val trimmedCrop = crop.trim()
    val validCrop = isValidFarmText(trimmedCrop)
    val validHectares = isValidHectares(hectares)

    val allValid = validName && validLocation && validCrop && validHectares

    val handleRegister = {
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
    }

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
                RegisterFarmHeader()

                RegisteredFarmsBanner(registeredCount = registeredCount)

                FarmTextField(
                    value = name,
                    onValueChange = {
                        name = it.uppercase()
                        showValidationError = false
                    },
                    label = "Nombre de la finca",
                    enabled = !isLoading,
                    errorMessage = validationError(
                        showError = showValidationError,
                        isValid = validName,
                        message = FARM_TEXT_ERROR,
                    ),
                )

                FarmTextField(
                    value = location,
                    onValueChange = {
                        location = it.uppercase()
                        showValidationError = false
                    },
                    label = "Ubicación de la finca",
                    enabled = !isLoading,
                    errorMessage = validationError(
                        showError = showValidationError,
                        isValid = validLocation,
                        message = FARM_TEXT_ERROR,
                    ),
                )

                FarmTextField(
                    value = crop,
                    onValueChange = {
                        crop = it.uppercase()
                        showValidationError = false
                    },
                    label = "Cultivo principal",
                    enabled = !isLoading,
                    errorMessage = validationError(
                        showError = showValidationError,
                        isValid = validCrop,
                        message = FARM_TEXT_ERROR,
                    ),
                )

                FarmTextField(
                    value = hectares,
                    onValueChange = {
                        hectares = it
                        showValidationError = false
                    },
                    label = "Hectáreas",
                    enabled = !isLoading,
                    errorMessage = validationError(
                        showError = showValidationError,
                        isValid = validHectares,
                        message = "Debe contener solo números.",
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                )

                ErrorMessageText(message = errorMessage)

                Spacer(modifier = Modifier.height(4.dp))

                RegisterFarmButton(
                    isLoading = isLoading,
                    onClick = handleRegister,
                )

                GoToFarmsButton(
                    registeredCount = registeredCount,
                    enabled = !isLoading,
                    onClick = onFinish,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )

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

    AddAnotherFarmDialog(
        visible = showAddAnotherDialog,
        onDismiss = { showAddAnotherDialog = false },
        onAddAnother = {
            name = ""
            location = ""
            crop = ""
            hectares = ""
            showValidationError = false
            showAddAnotherDialog = false
        },
        onFinish = {
            showAddAnotherDialog = false
            onFinish()
        },
    )
}

private fun isValidFarmText(trimmedValue: String): Boolean =
    trimmedValue.length >= 2 && FARM_LETTERS_AND_SPACES.matches(trimmedValue)

private fun isValidHectares(value: String): Boolean =
    value.isNotBlank() && value.all { it in '0'..'9' }

private fun validationError(
    showError: Boolean,
    isValid: Boolean,
    message: String,
): String? = if (showError && !isValid) message else null

@Composable
private fun RegisterFarmHeader() {
    Column(
        modifier = Modifier.fillMaxWidth(),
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
            GestCafeWordmark(style = MaterialTheme.typography.headlineMedium)           }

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
    }
}

@Composable
private fun RegisteredFarmsBanner(registeredCount: Int) {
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
}

@Composable
private fun FarmTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean,
    errorMessage: String?,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(label) },
            singleLine = true,
            isError = errorMessage != null,
            keyboardOptions = keyboardOptions,
        )
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun ErrorMessageText(message: String?) {
    if (!message.isNullOrBlank()) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
private fun RegisterFarmButton(
    isLoading: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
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
}

@Composable
private fun GoToFarmsButton(
    registeredCount: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (registeredCount > 0) {
        TextButton(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier,
        ) {
            Text("Ir a mis fincas")
        }
    }
}

@Composable
private fun AddAnotherFarmDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    onAddAnother: () -> Unit,
    onFinish: () -> Unit,
) {
    if (visible) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Finca registrada") },
            text = {
                Text("La finca ya quedó guardada en tu cuenta. ¿Deseas agregar otra?")
            },
            confirmButton = {
                Button(onClick = onAddAnother) {
                    Text("Sí, agregar otra")
                }
            },
            dismissButton = {
                TextButton(onClick = onFinish) {
                    Text("Finalizar")
                }
            },
        )
    }
}