package com.aca.appmovil.ui.production

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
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

    AlertDialog(
        modifier = productionDialogModifier,
        properties = productionDialogProperties,
        onDismissRequest = onDismiss,
        title = {
            val title = if (sale == null) R.string.production_new_sale_title else R.string.production_edit_sale
            Text(stringResource(title))
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SaleDateField(date = date, onDateChange = { date = it })
                Text(stringResource(R.string.coffee_type_label), style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    CoffeeType.entries.forEach { type ->
                        FilterChip(
                            selected = coffeeType == type,
                            onClick = { coffeeType = type },
                            label = { Text(stringResource(type.labelRes())) },
                        )
                    }
                }
                if (attempted && coffeeType == null) {
                    FormError(R.string.production_coffee_type_required)
                }
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.production_quantity_label)) },
                    isError = attempted && SaleNumbers.quantity(quantity) == null,
                    supportingText = {
                        if (attempted && SaleNumbers.quantity(quantity) == null) {
                            FormError(R.string.production_invalid_quantity)
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                TextButton(onClick = { showCalculator = true }) {
                    Text(stringResource(R.string.production_week_calculator))
                }
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.production_value_label)) },
                    isError = attempted && SaleNumbers.value(value) == null,
                    supportingText = {
                        if (attempted && SaleNumbers.value(value) == null) {
                            FormError(R.string.production_invalid_sale_value)
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val selectedType = coffeeType
                val parsedQuantity = SaleNumbers.quantity(quantity)
                val parsedValue = SaleNumbers.value(value)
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
            }) {
                Text(stringResource(R.string.production_save_sale))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.payroll_cancel)) }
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
private fun SaleDateField(date: String, onDateChange: (String) -> Unit) {
    val context = LocalContext.current
    TextButton(onClick = {
        val year = date.substring(0, 4).toInt()
        val month = date.substring(5, 7).toInt()
        val day = date.substring(8, 10).toInt()
        DatePickerDialog(context, { _, selectedYear, selectedMonth, selectedDay ->
            onDateChange(String.format(Locale.ROOT, "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay))
        }, year, month - 1, day).show()
    }) {
        val formattedDate = stringResource(R.string.production_sale_date, ProductionCalendar.displayDate(date))
        val action = stringResource(R.string.production_change_date)
        Text("$formattedDate · $action")
    }
}

@Composable
private fun FormError(message: Int) {
    Text(stringResource(message), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
}
