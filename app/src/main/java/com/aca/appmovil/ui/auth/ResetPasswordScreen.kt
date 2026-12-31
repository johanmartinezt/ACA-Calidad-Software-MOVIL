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
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.aca.appmovil.domain.model.ResetPasswordRequest
import com.aca.appmovil.ui.components.GestCafeWordmark
@Composable
fun ResetPasswordScreen(
    onSave: (ResetPasswordRequest) -> Unit,
    onBackToLogin: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
) {
    var identification by rememberSaveable { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var showValidationError by rememberSaveable { mutableStateOf(false) }

    val validIdentification = isValidIdentification(identification)
    val validPassword = newPassword.length >= 6
    val canSave = validIdentification && validPassword

    val handleSave = {
        if (canSave) {
            onSave(
                ResetPasswordRequest(
                    identification = identification.trim(),
                    newPassword = newPassword,
                ),
            )
        } else {
            showValidationError = true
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ResetPasswordHeader()

                IdentificationField(
                    value = identification,
                    onValueChange = {
                        identification = it
                        showValidationError = false
                    },
                    enabled = !isLoading,
                    showError = showValidationError && !validIdentification,
                )

                NewPasswordField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        showValidationError = false
                    },
                    enabled = !isLoading,
                    showError = showValidationError && !validPassword,
                    passwordVisible = passwordVisible,
                    onToggleVisibility = { passwordVisible = !passwordVisible },
                )

                ErrorMessageText(message = errorMessage)

                SavePasswordButton(
                    isLoading = isLoading,
                    onClick = handleSave,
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

@Composable
private fun ResetPasswordHeader() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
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
            text = "Restablecer Contraseña",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun IdentificationField(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    showError: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Ingrese su número de identificación.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Número de identificación") },
            singleLine = true,
            isError = showError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next,
            ),
        )
        if (showError) {
            Text(
                text = "Ingresa un número de identificación válido (solo números).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun NewPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    showError: Boolean,
    passwordVisible: Boolean,
    onToggleVisibility: () -> Unit,
) {
    val visualTransformation = if (passwordVisible) {
        VisualTransformation.None
    } else {
        PasswordVisualTransformation()
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Ingresa una nueva contraseña segura para recuperar el acceso a tu cuenta.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nueva contraseña") },
            singleLine = true,
            isError = showError,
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
        if (showError) {
            Text(
                text = "La contraseña debe tener al menos 6 caracteres.",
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
private fun SavePasswordButton(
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
                text = "Guardar",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}