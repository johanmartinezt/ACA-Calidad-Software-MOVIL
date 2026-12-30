package com.aca.appmovil.ui.production

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.aca.appmovil.R
import com.aca.appmovil.domain.ProductionCalendar
import com.aca.appmovil.domain.SaleNumbers
import com.aca.appmovil.domain.model.CoffeeSale
import com.aca.appmovil.domain.model.CoffeeSaleDetails
import com.aca.appmovil.domain.model.CoffeeType
import java.math.BigDecimal
import java.util.Locale

internal val productionDialogModifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(0.94f)
internal val productionDialogProperties = DialogProperties(usePlatformDefaultWidth = false)

// Paleta GestCafé alineada con el estilo limpio de "Registrar finca"
private val CoffeeGreen = Color(0xFF1A4D2E)
private val CoffeeCream = Color(0xFFF4E3C0)
private val InkPrimary = Color(0xFF1B1B1B)
private val InkSecondary = Color(0xFF4B5563)
private val BorderGray = Color(0xFFC4C7C5)
private val DisabledBg = Color(0xFFD6D4D8)
private val DisabledText = Color(0xFF9E9CA0)

private val FieldShape = RoundedCornerShape(6.dp)
private val PillShape = RoundedCornerShape(50)

// Quita espacios normales, indivisibles (\u00A0) o finos (\u202F) después del signo $
private const val Ws = "[\\s\u00A0\u202F]"
private val CurrencySpaceRegex = Regex("\\$" + Ws + "+")

private fun cleanCurrencySpacing(text: String): String =
    CurrencySpaceRegex.replace(text) { "$" }

@Composable
internal fun CoffeeSaleDialog(
    sale: CoffeeSale?,
    onDismiss: () -> Unit,
    onConfirm: (CoffeeSaleDetails) -> Unit,
) {
    val details = sale?.details
    var date by rememberSaveable(sale?.id) {
        mutableStateOf(details?.soldOnDate ?: ProductionCalendar.currentDateKey())
    }
    var quantity by rememberSaveable(sale?.id) {
        mutableStateOf(details?.quantityKg?.let { SaleNumbers.forInput(BigDecimal.valueOf(it)) }.orEmpty())
    }
    var value by rememberSaveable(sale?.id) {
        mutableStateOf(details?.totalValueCop?.let(SaleNumbers::forInput).orEmpty())
    }
    var coffeeType by rememberSaveable(sale?.id) { mutableStateOf(details?.coffeeType) }
    var attempted by rememberSaveable(sale?.id) { mutableStateOf(false) }
    var showCalculator by rememberSaveable(sale?.id) { mutableStateOf(false) }

    val parsedQuantity = SaleNumbers.quantity(quantity)
    val parsedValue = SaleNumbers.value(value)
    val quantityError = (attempted || quantity.isNotBlank()) && parsedQuantity == null
    val valueError = (attempted || value.isNotBlank()) && parsedValue == null
    val isFormValid = coffeeType != null && parsedQuantity != null && parsedValue != null

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CoffeeGreen,
        unfocusedBorderColor = BorderGray,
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
        modifier = productionDialogModifier,
        properties = productionDialogProperties,
        containerColor = AlertDialogDefaults.containerColor,
        onDismissRequest = onDismiss,
        title = {
            val title = if (sale == null) R.string.production_new_sale_title else R.string.production_edit_sale
            Text(
                text = stringResource(title),
                color = InkPrimary,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SaleDateField(
                    date = date,
                    onDateChange = { date = it },
                    fieldColors = fieldColors,
                )

                CoffeeTypeDropdownField(
                    selectedType = coffeeType,
                    onTypeSelected = { coffeeType = it },
                    isError = attempted && coffeeType == null,
                    fieldColors = fieldColors,
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.production_quantity_label)) },
                        suffix = {
                            Text(
                                text = "kg",
                                color = InkSecondary,
                                fontWeight = FontWeight.Medium,
                            )
                        },
                        shape = FieldShape,
                        colors = fieldColors,
                        isError = quantityError,
                        supportingText = if (quantityError) {
                            { FormError(R.string.production_invalid_quantity) }
                        } else {
                            null
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next,
                        ),
                    )

                    TextButton(
                        onClick = { showCalculator = true },
                        modifier = Modifier.heightIn(min = 32.dp),
                        colors = ButtonDefaults.textButtonColors(contentColor = CoffeeGreen),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Calculate,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.production_week_calculator),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.production_value_label)) },
                    prefix = {
                        Text(
                            text = "$",
                            color = CoffeeGreen,
                            fontWeight = FontWeight.SemiBold,
                        )
                    },
                    shape = FieldShape,
                    colors = fieldColors,
                    isError = valueError,
                    supportingText = when {
                        valueError -> {
                            { FormError(R.string.production_invalid_sale_value) }
                        }
                        parsedValue != null -> {
                            {
                                Text(
                                    text = "Total: ${cleanCurrencySpacing(formatCop(parsedValue))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CoffeeGreen,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                        else -> null
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done,
                    ),
                )

                Text(
                    text = "Fecha y tipo de café son obligatorios. Cantidad y dinero recibido: solo números mayores a 0.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                    ),
                    color = InkSecondary,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val selectedType = coffeeType
                    if (selectedType == null || parsedQuantity == null || parsedValue == null) {
                        attempted = true
                    } else {
                        onConfirm(
                            CoffeeSaleDetails(
                                soldOnDate = date,
                                quantityKg = parsedQuantity,
                                totalValueCop = parsedValue,
                                coffeeType = selectedType,
                            ),
                        )
                    }
                },
                enabled = isFormValid,
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoffeeGreen,
                    contentColor = CoffeeCream,
                    disabledContainerColor = DisabledBg,
                    disabledContentColor = DisabledText,
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
            ) {
                Text(
                    text = stringResource(R.string.production_save_sale),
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
                    text = stringResource(R.string.action_cancel),
                    fontWeight = FontWeight.Medium,
                )
            }
        },
    )

    if (showCalculator) {
        WeeklyQuantityDialog(
            date = date,
            onDismiss = { showCalculator = false },
            onApply = {
                quantity = SaleNumbers.forInput(it)
                showCalculator = false
            },
        )
    }
}

@Composable
private fun SaleDateField(
    date: String,
    onDateChange: (String) -> Unit,
    fieldColors: androidx.compose.material3.TextFieldColors,
) {
    val context = LocalContext.current
    val displayDate = ProductionCalendar.displayDate(date)
    val formattedDate = stringResource(R.string.production_sale_date, displayDate)
    val dateLabel = formattedDate
        .substringBefore(displayDate)
        .trim()
        .trimEnd(':')
        .ifBlank { "Fecha de venta" }

    val openDatePicker = {
        val year = date.substring(0, 4).toInt()
        val month = date.substring(5, 7).toInt()
        val day = date.substring(8, 10).toInt()
        DatePickerDialog(context, { _, selectedYear, selectedMonth, selectedDay ->
            onDateChange(
                String.format(Locale.ROOT, "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay),
            )
        }, year, month - 1, day).show()
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = displayDate,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(dateLabel) },
            trailingIcon = {
                Row(
                    modifier = Modifier.padding(end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DateRange,
                        contentDescription = stringResource(R.string.production_change_date),
                        tint = CoffeeGreen,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.production_change_date),
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                        color = CoffeeGreen,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            },
            shape = FieldShape,
            colors = fieldColors,
            singleLine = true,
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = openDatePicker,
                ),
        )
    }
}

@Composable
private fun CoffeeTypeDropdownField(
    selectedType: CoffeeType?,
    onTypeSelected: (CoffeeType) -> Unit,
    isError: Boolean,
    fieldColors: androidx.compose.material3.TextFieldColors,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedType?.let { stringResource(it.labelRes()) }.orEmpty(),
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.coffee_type_label)) },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = CoffeeGreen,
                )
            },
            isError = isError,
            supportingText = if (isError) {
                { FormError(R.string.production_coffee_type_required) }
            } else {
                null
            },
            shape = FieldShape,
            colors = fieldColors,
            singleLine = true,
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { expanded = true },
                ),
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            CoffeeType.entries.forEach { type ->
                val isSelected = selectedType == type
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(type.labelRes()),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) CoffeeGreen else InkPrimary,
                        )
                    },
                    onClick = {
                        onTypeSelected(type)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun FormError(message: Int) {
    Text(
        text = stringResource(message),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
    )
}