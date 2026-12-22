package com.aca.appmovil.ui.production

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aca.appmovil.R
import com.aca.appmovil.domain.ProductionCalendar
import com.aca.appmovil.domain.SaleNumbers
import java.math.BigDecimal

@Composable
internal fun WeeklyQuantityDialog(date: String, onDismiss: () -> Unit, onApply: (BigDecimal) -> Unit) {
    val year = date.substring(0, 4).toInt()
    val month = date.substring(5, 7).toInt()
    val day = date.substring(8, 10).toInt()
    val weeks = remember(date) { ProductionCalendar.weeksElapsedInMonth(year, month, day) }
    var inputs by remember(date) { mutableStateOf(weeks.associate { it.number to "" }) }
    var showError by remember(date) { mutableStateOf(false) }

    AlertDialog(
        modifier = productionDialogModifier,
        properties = productionDialogProperties,
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.production_week_calculator)) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    stringResource(R.string.production_week_calculator_hint),
                    style = MaterialTheme.typography.bodySmall,
                )
                weeks.forEach { week ->
                    OutlinedTextField(
                        value = inputs[week.number].orEmpty(),
                        onValueChange = {
                            inputs = inputs + (week.number to it)
                            showError = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text(stringResource(
                                R.string.production_week_label,
                                week.number,
                                week.firstDayOfMonth,
                                minOf(week.lastDayOfMonth, day),
                            ))
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                }
                if (showError) {
                    Text(
                        stringResource(R.string.production_invalid_week_kilograms),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amounts = inputs.values.filter { it.isNotBlank() }.map(SaleNumbers::nonNegative)
                val total = amounts.filterNotNull().fold(BigDecimal.ZERO, BigDecimal::add)
                if (amounts.any { it == null } || total < BigDecimal.ONE || !total.toDouble().isFinite()) {
                    showError = true
                } else {
                    onApply(total)
                }
            }) {
                Text(stringResource(R.string.production_apply_week_total))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.payroll_cancel)) }
        },
    )
}
