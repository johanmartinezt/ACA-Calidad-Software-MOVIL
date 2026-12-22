package com.aca.appmovil.ui.production

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aca.appmovil.R
import com.aca.appmovil.domain.ProductionCalendar
import com.aca.appmovil.domain.model.CoffeeSale
import com.aca.appmovil.domain.model.ProductionWeek
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.material3.FilterChip
import com.aca.appmovil.domain.model.CoffeeType


@Composable
fun ProductionScreen(
    sales: List<CoffeeSale>,
    onAddSale: (
        buyerName: String,
        coffeeType: CoffeeType,
        soldOnDate: String,
        year: Int,
        month: Int,
        kilogramsByWeek: Map<Int, Double>,
        totalReceivedCop: BigDecimal,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    val (year, month, dayOfMonth) = remember { ProductionCalendar.currentYearMonthAndDay() }
    val elapsedWeekCount = remember(year, month, dayOfMonth) {
        ProductionCalendar.weeksElapsedInMonth(year, month, dayOfMonth).lastOrNull()?.number ?: 0
    }
    val monthWeeks = remember(year, month, elapsedWeekCount) {
        ProductionCalendar.weeksOfMonth(year, month).map { week ->
            week.copy(isAvailableForEntry = week.number <= elapsedWeekCount)
        }
    }
    var showNewSaleDialog by rememberSaveable { mutableStateOf(false) }
    val totalKilograms = sales.sumOf { it.totalKilograms }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.production_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.production_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }


        ProductionSummaryCard(totalKilograms = totalKilograms, saleCount = sales.size)

        Button(
            onClick = { showNewSaleDialog = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(vertical = 14.dp),
        ) {
            Icon(imageVector = Icons.Filled.PointOfSale, contentDescription = null)
            Text(
                text = stringResource(R.string.production_add_sale),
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
                text = stringResource(R.string.production_session_notice),
                modifier = Modifier.padding(14.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }

        if (sales.isEmpty()) {
            EmptySalesCard()
        } else {
            Text(
                text = stringResource(R.string.production_sales_heading),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            sales.sortedByDescending { it.id }.forEach { sale -> SaleCard(sale) }
        }
    }
    if (showNewSaleDialog) {
        NewSaleDialog(
            year = year,
            month = month,
            weeks = monthWeeks,
            knownBuyers = sales.map { it.buyerName }.distinct().sortedBy { it.lowercase() },
            onDismiss = { showNewSaleDialog = false },
            onConfirm = { buyerName, coffeeType, kilogramsByWeek, totalReceivedCop ->
                // La fecha se obtiene del reloj del dispositivo al guardar la venta.
                onAddSale(
                    buyerName,
                    coffeeType,
                    ProductionCalendar.currentDateKey(),
                    year,
                    month,
                    kilogramsByWeek,
                    totalReceivedCop,
                )
                showNewSaleDialog = false
            },
        )
    }
}

@Composable
private fun ProductionSummaryCard(totalKilograms: Double, saleCount: Int) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.production_total_kilograms),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f),
                )
                Text(
                    text = stringResource(
                        R.string.production_kilograms_value,
                        formatKilograms(totalKilograms),
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
            Column(
                modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.production_sales_count),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f),
                )
                Text(
                    text = saleCount.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun SaleCard(sale: CoffeeSale) {
    val weeks = remember(sale.year, sale.month) {
        ProductionCalendar.weeksOfMonth(sale.year, sale.month)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(
                        R.string.production_sale_title,
                        sale.id,
                        ProductionCalendar.monthLabel(sale.year, sale.month),
                    ),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                CoffeeTypeBadge(coffeeType = sale.coffeeType)
            }
            Text(
                text = stringResource(
                    R.string.production_sale_kilograms,
                    formatKilograms(sale.totalKilograms),
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(
                    R.string.production_sale_value,
                    formatCop(sale.totalReceivedCop),
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(R.string.production_sale_buyer, sale.buyerName),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(
                    R.string.production_sale_date,
                    ProductionCalendar.displayDate(sale.soldOnDate),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            weeks.filter { (sale.kilogramsByWeek[it.number] ?: 0.0) > 0.0 }.forEach { week ->
                Text(
                    text = stringResource(
                        R.string.production_week_amount,
                        week.number,
                        week.firstDayOfMonth,
                        week.lastDayOfMonth,
                        formatKilograms(sale.kilogramsByWeek[week.number] ?: 0.0),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EmptySalesCard() {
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
                imageVector = Icons.Filled.LocalCafe,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
            )
            Text(
                text = stringResource(R.string.production_empty_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.production_empty_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NewSaleDialog(
    year: Int,
    month: Int,
    weeks: List<ProductionWeek>,
    knownBuyers: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (
        buyerName: String,
        coffeeType: CoffeeType,
        kilogramsByWeek: Map<Int, Double>,
        totalReceivedCop: BigDecimal,
    ) -> Unit,
) {
    var buyerName by rememberSaveable { mutableStateOf("") }
    var selectedCoffeeType by remember { mutableStateOf<CoffeeType?>(null) }
    var buyerMenuExpanded by remember { mutableStateOf(false) }
    var kilogramsInputs by remember { mutableStateOf(weeks.associate { it.number to "" }) }
    var totalReceivedInput by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<Int?>(null) }
    val totalEnteredKilograms = kilogramsInputs.values.sumOf { input ->
        input.toDecimalOrNull()?.toDouble() ?: 0.0
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.production_new_sale_title)) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(
                        R.string.production_month_label,
                        ProductionCalendar.monthLabel(year, month),
                        CoffeeTypeSelector(
                            selectedCoffeeType = selectedCoffeeType,
                            onSelect = { type ->
                                selectedCoffeeType = type
                                validationError = null
                            },
                        )
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                CoffeeTypeSelector(
                    selectedCoffeeType = selectedCoffeeType,
                    onSelect = { type ->
                        selectedCoffeeType = type
                        validationError = null
                    },
                )
                OutlinedTextField(
                    value = buyerName,
                    onValueChange = {
                        buyerName = it
                        validationError = null
                    },

                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.production_buyer_label)) },
                    supportingText = {
                        Text(stringResource(R.string.production_buyer_helper))
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                    ),
                )
                if (knownBuyers.isNotEmpty()) {
                    Column {
                        TextButton(onClick = { buyerMenuExpanded = true }) {
                            Text(stringResource(R.string.production_choose_existing_buyer))
                        }
                        DropdownMenu(
                            expanded = buyerMenuExpanded,
                            onDismissRequest = { buyerMenuExpanded = false },
                        ) {
                            knownBuyers.forEach { knownBuyer ->
                                DropdownMenuItem(
                                    text = { Text(knownBuyer) },
                                    onClick = {
                                        buyerName = knownBuyer
                                        buyerMenuExpanded = false
                                        validationError = null
                                    },
                                )
                            }
                        }
                    }
                }
                Text(
                    text = stringResource(
                        R.string.production_sale_date_automatic,
                        ProductionCalendar.displayDate(ProductionCalendar.currentDateKey()),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                weeks.forEach { week ->
                    OutlinedTextField(
                        value = kilogramsInputs[week.number].orEmpty(),
                        onValueChange = { input ->
                            kilogramsInputs = kilogramsInputs + (week.number to input)
                            validationError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = week.isAvailableForEntry,
                        label = {
                            Text(
                                stringResource(
                                    if (week.isAvailableForEntry) {
                                        R.string.production_week_label
                                    } else {
                                        R.string.production_week_future_label
                                    },
                                    week.number,
                                    week.firstDayOfMonth,
                                    week.lastDayOfMonth,
                                ),
                            )
                        },
                        suffix = { Text(stringResource(R.string.payroll_kg_unit)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next,
                        ),
                    )
                }
                Text(
                    text = stringResource(
                        R.string.production_form_total,
                        formatKilograms(totalEnteredKilograms),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                OutlinedTextField(
                    value = totalReceivedInput,
                    onValueChange = {
                        totalReceivedInput = it
                        validationError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.production_value_label)) },
                    supportingText = { Text(stringResource(R.string.production_value_helper)) },
                    singleLine = true,
                    isError = validationError == R.string.production_invalid_sale_value,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done,
                    ),
                )
                validationError?.let { errorResource ->
                    Text(
                        text = stringResource(errorResource),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val coffeeType = selectedCoffeeType

                    val parsedKilograms = kilogramsInputs.mapValues { (_, input) ->
                        input.toDecimalOrNull()
                    }
                    val hasInvalidKilograms = parsedKilograms.values.any { value ->
                        value != null && (value < BigDecimal.ZERO || !value.toDouble()
                            .isFinite())
                    } || kilogramsInputs.any { (weekNumber, input) ->
                        input.isNotBlank() && parsedKilograms[weekNumber] == null
                    }
                    val kilogramsByWeek = parsedKilograms.mapValues { (_, value) ->
                        value?.toDouble() ?: 0.0
                    }
                    val totalReceived = totalReceivedInput.toDecimalOrNull()

                    when {
                        coffeeType == null -> {
                            validationError = R.string.production_coffee_type_required
                        }

                        buyerName.isBlank() -> {
                            validationError = R.string.production_buyer_required
                        }

                        hasInvalidKilograms -> {
                            validationError = R.string.production_invalid_week_kilograms
                        }

                        kilogramsByWeek.values.none { it > 0.0 } -> {
                            validationError = R.string.production_requires_kilograms
                        }

                        totalReceived == null || totalReceived <= BigDecimal.ZERO -> {
                            validationError = R.string.production_invalid_sale_value
                        }

                        else -> onConfirm(
                            buyerName.trim(), coffeeType, kilogramsByWeek, totalReceived,
                        )
                    }
                },
            ) {
                Text(stringResource(R.string.production_save_sale))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.payroll_cancel))
            }
        },
    )
}

private fun String.toDecimalOrNull(): BigDecimal? =
    trim().takeIf { it.isNotEmpty() }?.replace(',', '.')?.toBigDecimalOrNull()

internal fun formatKilograms(value: Double): String =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CO")).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }.format(value)

internal fun formatCop(value: BigDecimal): String =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CO")).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 0
    }.format(value)


@Composable
private fun CoffeeTypeSelector(
    selectedCoffeeType: CoffeeType?,
    onSelect: (CoffeeType) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.coffee_type_label),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedCoffeeType == CoffeeType.CAFE_VERDE,
                onClick = { onSelect(CoffeeType.CAFE_VERDE) },
                label = { Text(stringResource(R.string.coffee_type_green)) },
            )
            FilterChip(
                selected = selectedCoffeeType == CoffeeType.CAFE_SECO,
                onClick = { onSelect(CoffeeType.CAFE_SECO) },
                label = { Text(stringResource(R.string.coffee_type_dry)) },
            )
        }
        FilterChip(
            selected = selectedCoffeeType == CoffeeType.PASILLA,
            onClick = { onSelect(CoffeeType.PASILLA) },
            label = { Text(stringResource(R.string.coffee_type_pasilla)) },
        )
    }
}