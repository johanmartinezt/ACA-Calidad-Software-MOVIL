package com.aca.appmovil.ui.farms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aca.appmovil.domain.model.Farm
import com.aca.appmovil.domain.model.FarmDetails

// Paleta GuestCafé (versión web)
private val CoffeeGreen = Color(0xFF1A4D2E)
private val CoffeeCream = Color(0xFFF4E3C0)
private val InkPrimary = Color(0xFF1B1B1B)
private val InkSecondary = Color(0xFF4B5563)
private val InkMuted = Color(0xFF6B7280)
private val MutedIconGray = Color(0xFF9CA3AF)
private val CardWhite = Color.White.copy(alpha = 0.96f)
private val PureWhite = Color.White
private val BorderGray = Color(0xFFD1D5DB)
private val DialogBorderGray = Color(0xFFC4C7C5)
private val DividerGray = Color(0xFFE5E7EB)
private val DisabledBg = Color(0xFFD4D6D8)
private val DialogDisabledBg = Color(0xFFD6D4D8)
private val DialogDisabledText = Color(0xFF9E9CA0)
private val SoftGreenTint = Color(0xFFEEF3F0)

private val CardShape = RoundedCornerShape(12.dp)
private val ControlShape = RoundedCornerShape(8.dp)
private val HeaderTopShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
private val FieldShape = RoundedCornerShape(6.dp)
private val PillShape = RoundedCornerShape(50)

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

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Mis fincas",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                OutlinedButton(
                    onClick = onRefresh,
                    enabled = !loading,
                    modifier = Modifier.height(40.dp),
                    shape = ControlShape,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (!loading) BorderGray else DividerGray,
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (!loading) PureWhite else DisabledBg,
                        contentColor = InkPrimary,
                        disabledContainerColor = DisabledBg,
                        disabledContentColor = InkMuted,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (loading) MutedIconGray else CoffeeGreen,
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Actualizar",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            if (loading || error != null) {
                StatusFeedbackCard(
                    loading = loading,
                    error = error,
                )
            }

            if (farms.isEmpty() && !loading) {
                EmptyFarmsCard()
            }

            farms.forEach { farm ->
                FarmCard(
                    farm = farm,
                    canEdit = canEdit,
                    onEdit = {
                        editingFarm = farm
                        showForm = true
                    },
                )
            }

            Spacer(modifier = Modifier.height(if (canEdit) 78.dp else 12.dp))
        }

        if (canEdit) {
            AddFarmBottomBar(
                onClick = {
                    editingFarm = null
                    showForm = true
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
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
private fun StatusFeedbackCard(
    loading: Boolean,
    error: String?,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = ControlShape,
        color = CardWhite,
        border = BorderStroke(1.dp, BorderGray),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (loading) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = CoffeeGreen,
                    )
                    Text(
                        text = "Actualizando fincas...",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary,
                    )
                }
            }
            if (error != null) {
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun FarmCard(
    farm: Farm,
    canEdit: Boolean,
    onEdit: () -> Unit,
) {
    val details = buildList {
        if (farm.location.isNotBlank()) add("Ubicación" to farm.location)
        if (farm.crop.isNotBlank()) add("Cultivo" to farm.crop)
        if (farm.hectares.isNotBlank()) add("Hectáreas" to farm.hectares)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        color = CardWhite,
        border = BorderStroke(1.dp, BorderGray),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Franja superior verde: identifica claramente cada finca
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(HeaderTopShape)
                    .background(CoffeeGreen)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Text(
                    text = farm.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                    ),
                    fontWeight = FontWeight.Bold,
                    color = CoffeeCream,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (details.isNotEmpty() || canEdit) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (details.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = ControlShape,
                            color = SoftGreenTint,
                            border = BorderStroke(1.dp, DividerGray),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                details.forEachIndexed { index, (label, value) ->
                                    if (index > 0) {
                                        HorizontalDivider(color = DividerGray)
                                    }
                                    FarmInfoRow(label = label, value = value)
                                }
                            }
                        }
                    }

                    if (canEdit) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = onEdit,
                                modifier = Modifier.heightIn(min = 36.dp),
                                colors = ButtonDefaults.textButtonColors(contentColor = CoffeeGreen),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Editar",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FarmInfoRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
            fontWeight = FontWeight.Medium,
            color = InkSecondary,
            maxLines = 1,
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.5.sp,
                lineHeight = 19.sp,
            ),
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun EmptyFarmsCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        color = CardWhite,
        border = BorderStroke(1.dp, BorderGray),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(SoftGreenTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalCafe,
                    contentDescription = null,
                    tint = CoffeeGreen,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = "No hay fincas vinculadas a esta cuenta.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun AddFarmBottomBar(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, BorderGray),
        shadowElevation = 8.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = ControlShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoffeeGreen,
                    contentColor = CoffeeCream,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Agregar finca",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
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
    val isNameValid = lettersAndSpaces.matches(name.trim())
    val isLocationValid = lettersAndSpaces.matches(location.trim())
    val isCropValid = lettersAndSpaces.matches(crop.trim())
    val isHectaresValid = hectares.isNotBlank() && hectares.all { it in '0'..'9' }
    val valid = isNameValid && isLocationValid && isCropValid && isHectaresValid

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CoffeeGreen,
        unfocusedBorderColor = DialogBorderGray,
        errorBorderColor = MaterialTheme.colorScheme.error,
        focusedLabelColor = CoffeeGreen,
        unfocusedLabelColor = InkSecondary,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        errorContainerColor = Color.Transparent,
        cursorColor = CoffeeGreen,
        focusedTextColor = InkPrimary,
        unfocusedTextColor = InkPrimary,
    )

    AlertDialog(
        containerColor = AlertDialogDefaults.containerColor,
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (farm == null) "Registrar finca" else "Editar finca",
                color = InkPrimary,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nombre") },
                    isError = name.isNotBlank() && !isNameValid,
                    shape = FieldShape,
                    colors = fieldColors,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Ubicación") },
                    isError = location.isNotBlank() && !isLocationValid,
                    shape = FieldShape,
                    colors = fieldColors,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                )
                OutlinedTextField(
                    value = crop,
                    onValueChange = { crop = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Cultivo principal") },
                    isError = crop.isNotBlank() && !isCropValid,
                    shape = FieldShape,
                    colors = fieldColors,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                )
                OutlinedTextField(
                    value = hectares,
                    onValueChange = { hectares = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Hectáreas") },
                    isError = hectares.isNotBlank() && !isHectaresValid,
                    shape = FieldShape,
                    colors = fieldColors,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                )
                if (!valid) {
                    Text(
                        text = "Nombre, ubicación y cultivo: solo letras y mínimo 2 caracteres. Hectáreas: solo números.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                        ),
                        color = InkSecondary,
                    )
                }
                if (error != null) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(farm?.id, FarmDetails(name.trim(), location.trim(), crop.trim(), hectares))
                },
                enabled = valid && !loading,
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoffeeGreen,
                    contentColor = CoffeeCream,
                    disabledContainerColor = DialogDisabledBg,
                    disabledContentColor = DialogDisabledText,
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "Guardar",
                    fontWeight = FontWeight.Medium,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = CoffeeGreen),
            ) {
                Text(
                    text = "Cancelar",
                    fontWeight = FontWeight.Medium,
                )
            }
        },
    )
}