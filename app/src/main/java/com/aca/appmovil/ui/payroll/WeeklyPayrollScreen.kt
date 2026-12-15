package com.aca.appmovil.ui.payroll

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aca.appmovil.R
import com.aca.appmovil.domain.PayrollCalculator
import com.aca.appmovil.domain.model.WorkDay
import com.aca.appmovil.domain.model.Worker
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val orderedWorkDays = listOf(
    WorkDay.MONDAY,
    WorkDay.TUESDAY,
    WorkDay.WEDNESDAY,
    WorkDay.THURSDAY,
    WorkDay.FRIDAY,
    WorkDay.SATURDAY,
    WorkDay.SUNDAY,
)

@Composable
fun WeeklyPayrollScreen(
    workers: List<Worker>,
    copPerPoundByFarm: Map<String, String>,
    onAddWorker: (name: String, farmName: String) -> Unit,
    onRateChange: (farmName: String, value: String) -> Unit,
    onRecordKilograms: (workerId: Int, day: WorkDay, kilograms: Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddWorkerDialog by rememberSaveable { mutableStateOf(false) }
    var selectedEntry by remember { mutableStateOf<DailyEntrySelection?>(null) }

    val farmNames = workers
        .map { it.farmName }
        .distinctBy { it.lowercase(Locale.ROOT) }
    val totalKilograms = workers.sumOf { it.weeklyKilograms }
    val parsedRates = copPerPoundByFarm.mapNotNull { (farmName, value) ->
        value.toCopPerPound()?.let { farmName to it }
    }.toMap()
    val allRatesConfigured = farmNames.isNotEmpty() && farmNames.all(parsedRates::containsKey)
    val totalEstimatedPayment = PayrollCalculator.estimateTotalPaymentInCop(workers, parsedRates)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.payroll_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.payroll_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        SummaryCard(
            workerCount = workers.size,
            totalKilograms = totalKilograms,
            estimatedPayment = totalEstimatedPayment,
            hasWorkers = workers.isNotEmpty(),
            hasMissingRates = workers.isNotEmpty() && !allRatesConfigured,
        )

        Button(
            onClick = { showAddWorkerDialog = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(vertical = 14.dp),
        ) {
            Icon(imageVector = Icons.Filled.PersonAdd, contentDescription = null)
            Text(
                text = stringResource(R.string.payroll_add_worker),
                modifier = Modifier.padding(start = 8.dp),
            )
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                text = stringResource(R.string.payroll_session_notice),
                modifier = Modifier.padding(14.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }

        if (farmNames.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.payroll_rates_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.payroll_rate_rule),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                farmNames.forEach { farmName ->
                    FarmRateCard(
                        farmName = farmName,
                        value = copPerPoundByFarm[farmName].orEmpty(),
                        onValueChange = { onRateChange(farmName, it) },
                    )
                }
            }
        }

        if (workers.isEmpty()) {
            EmptyWorkersCard()
        } else {
            Text(
                text = stringResource(R.string.payroll_workers_heading),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            workers.forEach { worker ->
                WorkerCard(
                    worker = worker,
                    copPerPound = copPerPoundByFarm[worker.farmName].toCopPerPound(),
                    onDayClick = { day ->
                        selectedEntry = DailyEntrySelection(
                            workerId = worker.id,
                            workerName = worker.name,
                            day = day,
                            currentKilograms = worker.kilogramsByDay[day],
                        )
                    },
                )
            }
        }
    }

    if (showAddWorkerDialog) {
        AddWorkerDialog(
            onDismiss = { showAddWorkerDialog = false },
            onConfirm = { name, farmName ->
                onAddWorker(name.trim(), farmName.trim())
                showAddWorkerDialog = false
            },
        )
    }

    selectedEntry?.let { entry ->
        RecordKilogramsDialog(
            workerName = entry.workerName,
            day = entry.day,
            currentKilograms = entry.currentKilograms,
            onDismiss = { selectedEntry = null },
            onConfirm = { kilograms ->
                onRecordKilograms(entry.workerId, entry.day, kilograms)
                selectedEntry = null
            },
        )
    }
}

@Composable
private fun SummaryCard(
    workerCount: Int,
    totalKilograms: Double,
    estimatedPayment: BigDecimal?,
    hasWorkers: Boolean,
    hasMissingRates: Boolean,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.payroll_workers_count),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f),
                    )
                    Text(
                        text = workerCount.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.payroll_total_kilograms),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f),
                    )
                    Text(
                        text = stringResource(
                            R.string.payroll_kilograms_value,
                            formatKilograms(totalKilograms),
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }

            Text(
                text = when {
                    !hasWorkers -> stringResource(R.string.payroll_payment_empty)
                    hasMissingRates -> stringResource(R.string.payroll_payment_missing_rate)
                    else -> stringResource(
                        R.string.payroll_payment_total,
                        formatCop(estimatedPayment ?: BigDecimal.ZERO),
                    )
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
private fun FarmRateCard(
    farmName: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = farmName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            OutlinedTextField(
                value = value,
                onValueChange = { entered ->
                    onValueChange(entered.filter(Char::isDigit).take(10))
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.payroll_price_per_pound)) },
                leadingIcon = {
                    Text(
                        text = stringResource(R.string.payroll_cop_prefix),
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
            )
            Text(
                text = stringResource(R.string.payroll_rate_shared_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WorkerCard(
    worker: Worker,
    copPerPound: Long?,
    onDayClick: (WorkDay) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = worker.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = worker.farmName,
                            modifier = Modifier.padding(start = 4.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.payroll_worker_total_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(
                            R.string.payroll_kilograms_value,
                            formatKilograms(worker.weeklyKilograms),
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            if (copPerPound != null) {
                Text(
                    text = stringResource(
                        R.string.payroll_worker_payment,
                        formatCop(
                            PayrollCalculator.estimatePaymentInCop(
                                kilograms = worker.weeklyKilograms,
                                copPerPound = copPerPound,
                            ),
                        ),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary,
                )
            } else {
                Text(
                    text = stringResource(R.string.payroll_worker_missing_rate),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = stringResource(R.string.payroll_day_prompt),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            orderedWorkDays.chunked(3).forEach { daysInRow ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    daysInRow.forEach { day ->
                        DayEntryButton(
                            day = day,
                            kilograms = worker.kilogramsByDay[day],
                            modifier = Modifier.weight(1f),
                            onClick = { onDayClick(day) },
                        )
                    }
                    repeat(3 - daysInRow.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DayEntryButton(
    day: WorkDay,
    kilograms: Double?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 62.dp),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (kilograms == null) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.primaryContainer
            },
        ),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(day.shortLabelResource()),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Text(
                text = kilograms?.let {
                    formatKilograms(it)
                } ?: stringResource(R.string.payroll_add_kilograms_short),
                style = MaterialTheme.typography.labelSmall,
                color = if (kilograms == null) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.primary
                },
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun EmptyWorkersCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Groups,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
            )
            Text(
                text = stringResource(R.string.payroll_empty_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.payroll_empty_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AddWorkerDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, farmName: String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var farmName by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.payroll_add_worker_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.payroll_worker_name)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
                OutlinedTextField(
                    value = farmName,
                    onValueChange = { farmName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.payroll_farm_name)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, farmName) },
                enabled = name.isNotBlank() && farmName.isNotBlank(),
            ) {
                Text(stringResource(R.string.payroll_save_worker))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.payroll_cancel))
            }
        },
    )
}

@Composable
private fun RecordKilogramsDialog(
    workerName: String,
    day: WorkDay,
    currentKilograms: Double?,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit,
) {
    var input by rememberSaveable {
        mutableStateOf(currentKilograms?.let(::formatKilograms).orEmpty())
    }
    var showValidationError by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    R.string.payroll_record_dialog_title,
                    stringResource(day.longLabelResource()),
                ),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = workerName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it
                        showValidationError = false
                    },
                    label = { Text(stringResource(R.string.payroll_kilograms_label)) },
                    suffix = { Text(stringResource(R.string.payroll_kg_unit)) },
                    singleLine = true,
                    isError = showValidationError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done,
                    ),
                )
                if (showValidationError) {
                    Text(
                        text = stringResource(R.string.payroll_invalid_kilograms),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val kilograms = input.trim().replace(',', '.').toDoubleOrNull()
                    if (kilograms == null || !kilograms.isFinite() || kilograms <= 0.0) {
                        showValidationError = true
                    } else {
                        onConfirm(kilograms)
                    }
                },
            ) {
                Text(stringResource(R.string.payroll_save_record))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.payroll_cancel))
            }
        },
    )
}

private data class DailyEntrySelection(
    val workerId: Int,
    val workerName: String,
    val day: WorkDay,
    val currentKilograms: Double?,
)

private fun WorkDay.shortLabelResource(): Int = when (this) {
    WorkDay.MONDAY -> R.string.weekday_monday_short
    WorkDay.TUESDAY -> R.string.weekday_tuesday_short
    WorkDay.WEDNESDAY -> R.string.weekday_wednesday_short
    WorkDay.THURSDAY -> R.string.weekday_thursday_short
    WorkDay.FRIDAY -> R.string.weekday_friday_short
    WorkDay.SATURDAY -> R.string.weekday_saturday_short
    WorkDay.SUNDAY -> R.string.weekday_sunday_short
}

private fun WorkDay.longLabelResource(): Int = when (this) {
    WorkDay.MONDAY -> R.string.weekday_monday
    WorkDay.TUESDAY -> R.string.weekday_tuesday
    WorkDay.WEDNESDAY -> R.string.weekday_wednesday
    WorkDay.THURSDAY -> R.string.weekday_thursday
    WorkDay.FRIDAY -> R.string.weekday_friday
    WorkDay.SATURDAY -> R.string.weekday_saturday
    WorkDay.SUNDAY -> R.string.weekday_sunday
}

private fun String?.toCopPerPound(): Long? = this
    ?.takeIf { it.isNotBlank() }
    ?.toLongOrNull()

private fun formatKilograms(value: Double): String = NumberFormat
    .getNumberInstance(Locale.forLanguageTag("es-CO"))
    .apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }
    .format(value)

private fun formatCop(value: BigDecimal): String = NumberFormat
    .getNumberInstance(Locale.forLanguageTag("es-CO"))
    .apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 0
    }
    .format(value)
