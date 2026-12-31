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
private const val NAME_ERROR_TEXT = "Solo letras y espacios (mínimo 2 caracteres)."

private val ROLE_OPTIONS = listOf(
    "PROPIETARIO" to "CAFICULTOR / PROPIETARIO",
    "ADMINISTRADOR" to "ADMINISTRADOR",
)

private val DOCUMENT_TYPE_OPTIONS = listOf(
    "CÉDULA DE CIUDADANÍA",
    "CÉDULA DE EXTRANJERÍA",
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
    val validIdentification = isValidIdentification(identification)
    val trimmedNames = names.trim()
    val validNames = isValidName(trimmedNames)
    val trimmedLastNames = lastNames.trim()
    val validLastNames = isValidName(trimmedLastNames)
    val validPhone = isValidPhone(phone)
    val validEmail = isValidEmail(email)
    val validPassword = password.length >= 8

    val allValid = validRole &&
            validDocumentType &&
            validIdentification &&
            validNames &&
            validLastNames &&
            validPhone &&
            validEmail &&
            validPassword

    val handleRegister = {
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
                RegisterHeader()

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

                ValidatedTextField(
                    value = identification,
                    onValueChange = {
                        identification = it
                        showValidationError = false
                    },
                    label = "Número de identificación",
                    enabled = !isLoading,
                    errorMessage = validationError(
                        showError = showValidationError,
                        isValid = validIdentification,
                        message = "Solo se permiten números.",
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next,
                    ),
                )

                ValidatedTextField(
                    value = names,
                    onValueChange = {
                        names = it.uppercase()
                        showValidationError = false
                    },
                    label = "Nombres",
                    enabled = !isLoading,
                    errorMessage = validationError(
                        showError = showValidationError,
                        isValid = validNames,
                        message = NAME_ERROR_TEXT,
                    ),
                )

                ValidatedTextField(
                    value = lastNames,
                    onValueChange = {
                        lastNames = it.uppercase()
                        showValidationError = false
                    },
                    label = "Apellidos",
                    enabled = !isLoading,
                    errorMessage = validationError(
                        showError = showValidationError,
                        isValid = validLastNames,
                        message = NAME_ERROR_TEXT,
                    ),
                )

                ValidatedTextField(
                    value = phone,
                    onValueChange = {
                        phone = limitPhoneLength(input = it, current = phone)
                        showValidationError = false
                    },
                    label = "Número celular",
                    enabled = !isLoading,
                    errorMessage = validationError(
                        showError = showValidationError,
                        isValid = validPhone,
                        message = "Debe contener exactamente 10 dígitos.",
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next,
                    ),
                )

                ValidatedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        showValidationError = false
                    },
                    label = "Correo electrónico (Opcional)",
                    enabled = !isLoading,
                    errorMessage = validationError(
                        showError = showValidationError,
                        isValid = validEmail,
                        message = "Ingresa un correo electrónico válido.",
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                )

                PasswordField(
                    value = password,
                    onValueChange = {
                        password = it
                        showValidationError = false
                    },
                    enabled = !isLoading,
                    errorMessage = validationError(
                        showError = showValidationError,
                        isValid = validPassword,
                        message = "La contraseña debe tener al menos 8 caracteres.",
                    ),
                    passwordVisible = passwordVisible,
                    onToggleVisibility = { passwordVisible = !passwordVisible },
                )

                ErrorMessageText(message = errorMessage)

                Spacer(modifier = Modifier.height(4.dp))

                RegisterButton(
                    isLoading = isLoading,
                    onClick = handleRegister,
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
}

private fun isValidIdentification(value: String): Boolean =
    value.isNotBlank() && value.all { it in '0'..'9' }

private fun isValidName(trimmedValue: String): Boolean =
    trimmedValue.length >= 2 && LETTERS_AND_SPACES.matches(trimmedValue)

private fun isValidPhone(value: String): Boolean =
    value.length == 10 && value.all { it in '0'..'9' }

private fun isValidEmail(value: String): Boolean =
    value.isBlank() || Patterns.EMAIL_ADDRESS.matcher(value.trim()).matches()

private fun limitPhoneLength(input: String, current: String): String =
    if (input.length <= 10) input else current

private fun validationError(
    showError: Boolean,
    isValid: Boolean,
    message: String,
): String? = if (showError && !isValid) message else null

@Composable
private fun RegisterHeader() {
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
            GestCafeWordmark(style = MaterialTheme.typography.headlineMedium)        }

        Text(
            text = "Registro de usuario",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ValidatedTextField(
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
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    errorMessage: String?,
    passwordVisible: Boolean,
    onToggleVisibility: () -> Unit,
) {
    val visualTransformation = if (passwordVisible) {
        VisualTransformation.None
    } else {
        PasswordVisualTransformation()
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Contraseña") },
            singleLine = true,
            isError = errorMessage != null,
            visualTransformation = visualTransformation,
            trailingIcon = {
                PasswordVisibilityButton(
                    passwordVisible = passwordVisible,
                    onToggle = onToggleVisibility,
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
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
private fun PasswordVisibilityButton(
    passwordVisible: Boolean,
    onToggle: () -> Unit,
) {
    val icon = if (passwordVisible) {
        Icons.Filled.VisibilityOff
    } else {
        Icons.Filled.Visibility
    }
    val contentDescription = if (passwordVisible) {
        "Ocultar contraseña"
    } else {
        "Ver contraseña"
    }

    IconButton(onClick = onToggle) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
        )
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
private fun RegisterButton(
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