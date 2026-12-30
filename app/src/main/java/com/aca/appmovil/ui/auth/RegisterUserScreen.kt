package com.aca.appmovil.ui.auth

import android.util.Patterns
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.aca.appmovil.domain.model.RegisterUserRequest
import com.aca.appmovil.ui.components.GestCafeWordmark

private val LETTERS_AND_SPACES = Regex("^[a-zA-ZñÑáéíóúÁÉÍÓÚüÜ\\s]+$")

private val ROLE_OPTIONS = listOf(
    "PROPIETARIO" to "CAFICULTOR / PROPIETARIO",
    "ADMINISTRADOR" to "ADMINISTRADOR",
)

private val DOCUMENT_TYPE_OPTIONS = listOf(
    "CÉDULA DE CIUDADANIA",
    "CÉDULA DE EXTRANJERIA",
    "NIT",
)

@Composable
fun RegisterUserScreen(
    onRegister: (RegisterUserRequest) -> Unit,
    onBackToLogin: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
) {
    var role by rememberSaveable { mutableStateOf("") }
    var documentType by rememberSaveable { mutableStateOf("") }
    var identification by rememberSaveable { mutableStateOf("") }
    var names by rememberSaveable { mutableStateOf("") }
    var lastNames by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var showValidationError by rememberSaveable { mutableStateOf(false) }

    val validRole = role.isNotBlank()
    val validDocumentType = documentType.isNotBlank()
    val validIdentification = identification.isNotBlank() && identification.all { it in '0'..'9' }
    val trimmedNames = names.trim()
    val validNames = trimmedNames.length >= 2 && LETTERS_AND_SPACES.matches(trimmedNames)
    val trimmedLastNames = lastNames.trim()
    val validLastNames = trimmedLastNames.length >= 2 && LETTERS_AND_SPACES.matches(trimmedLastNames)
    val validPhone = phone.length == 10 && phone.all { it in '0'..'9' }
    val validEmail = email.isBlank() || Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val validPassword = password.length >= 8

    val allValid = validRole &&
            validDocumentType &&
            validIdentification &&
            validNames &&
            validLastNames &&
            validPhone &&
            validEmail &&
            validPassword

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
                    text = "Registro de usuario",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                DropdownField(
                    label = "Tipo de usuario",
                    selectedText = ROLE_OPTIONS.firstOrNull { it.first == role }?.second.orEmpty(),
                    options = ROLE_OPTIONS.map { it.second },
                    enabled = !isLoading,
                    isError = showValidationError && !validRole,
                    errorText = "El tipo de rol es obligatorio.",
                    onOptionSelected = { label ->
                        role = ROLE_OPTIONS.first { it.second == label }.first
                        showValidationError = false
                    },
                )

                DropdownField(
                    label = "Tipo de documento",
                    selectedText = documentType,
                    options = DOCUMENT_TYPE_OPTIONS,
                    enabled = !isLoading,
                    isError = showValidationError && !validDocumentType,
                    errorText = "El tipo de documento es obligatorio.",
                    onOptionSelected = {
                        documentType = it
                        showValidationError = false
                    },
                )

                OutlinedTextField(
                    value = identification,
                    onValueChange = {
                        identification = it
                        showValidationError = false
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Número de identificación") },
                    singleLine = true,
                    isError = showValidationError && !validIdentification,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next,
                    ),
                )
                if (showValidationError && !validIdentification) {
                    Text(
                        text = "Solo se permiten números.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                OutlinedTextField(
                    value = names,
                    onValueChange = {
                        names = it.uppercase()
                        showValidationError = false
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nombres") },
                    singleLine = true,
                    isError = showValidationError && !validNames,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
                if (showValidationError && !validNames) {
                    Text(
                        text = "Solo letras y espacios (mínimo 2 caracteres).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                OutlinedTextField(
                    value = lastNames,
                    onValueChange = {
                        lastNames = it.uppercase()
                        showValidationError = false
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Apellidos") },
                    singleLine = true,
                    isError = showValidationError && !validLastNames,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
                if (showValidationError && !validLastNames) {
                    Text(
                        text = "Solo letras y espacios (mínimo 2 caracteres).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        if (it.length <= 10) phone = it
                        showValidationError = false
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Número celular") },
                    singleLine = true,
                    isError = showValidationError && !validPhone,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next,
                    ),
                )
                if (showValidationError && !validPhone) {
                    Text(
                        text = "Debe contener exactamente 10 dígitos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        showValidationError = false
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Correo electrónico (Opcional)") },
                    singleLine = true,
                    isError = showValidationError && !validEmail,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                )
                if (showValidationError && !validEmail) {
                    Text(
                        text = "Ingresa un correo electrónico válido.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        showValidationError = false
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Contraseña") },
                    singleLine = true,
                    isError = showValidationError && !validPassword,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = if (passwordVisible) {
                                    "Ocultar contraseña"
                                } else {
                                    "Ver contraseña"
                                },
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                )
                if (showValidationError && !validPassword) {
                    Text(
                        text = "La contraseña debe tener al menos 8 caracteres.",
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
                            onRegister(
                                RegisterUserRequest(
                                    role = role,
                                    documentType = documentType,
                                    identification = identification.trim(),
                                    names = trimmedNames,
                                    lastNames = trimmedLastNames,
                                    phone = phone.trim(),
                                    email = email.trim().ifBlank { null },
                                    password = password,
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
}

@Composable
private fun DropdownField(
    label: String,
    selectedText: String,
    options: List<String>,
    enabled: Boolean,
    isError: Boolean,
    errorText: String,
    onOptionSelected: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedText,
                onValueChange = {},
                enabled = enabled,
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(label) },
                isError = isError,
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = null,
                    )
                },
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(enabled = enabled) { expanded = true },
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        },
                    )
                }
            }
        }
        if (isError) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}