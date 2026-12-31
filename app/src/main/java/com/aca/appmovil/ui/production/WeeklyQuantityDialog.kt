package com.aca.appmovil.ui.production

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aca.appmovil.R
import com.aca.appmovil.domain.ProductionCalendar
import com.aca.appmovil.domain.SaleNumbers
import java.math.BigDecimal

// Paleta GuestCafé alineada con CoffeeSaleDialog y "Registrar finca"
private val CoffeeGreen = Color(0xFF1A4D2E)
private val CoffeeCream = Color(0xFFF4E3C0)
private val InkPrimary = Color(0xFF1B1B1B)
private val InkSecondary = Color(0xFF4B5563)
private val BorderGray = Color(0xFFC4C7C5)
private val DisabledBg = Color(0xFFD6D4D8)
private val DisabledText = Color(0xFF9E9CA0)

private val FieldShape = RoundedCornerShape(6.dp)
private val PillShape = RoundedCornerShape(50)

@Composable
internal fun WeeklyQuantityDialog(date: String, onDismiss: () -> Unit, onApply: (BigDecimal) -> Unit) {
    val year = date.substring(0, 4).toInt()
    val month = date.substring(5, 7).toInt()
    val day = date.substring(8, 10).toInt()
    val weeks = remember(date) { ProductionCalendar.weeksElapsedInMonth(year, month, day) }
    var inputs by remember(date) { mutableStateOf(weeks.associate { it.number to "" }) }
    var showError by remember(date) { mutableStateOf(false) }

    val nonBlankAmounts = inputs.values
        .filter { it.isNotBlank() }
        .map(SaleNumbers::nonNegative)
    val hasInvalidInput = nonBlankAmounts.any { it == null }
    val total = nonBlankAmounts.filterNotNull().fold(BigDecimal.ZERO, BigDecimal::add)
    val isTotalFinite = total.toDouble().isFinite()
    val isValid = !hasInvalidInput && total >= BigDecimal.ONE && isTotalFinite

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
            Text(
                text = stringResource(R.string.production_week_calculator),
                color = InkPrimary,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.production_week_calculator_hint),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                    ),
                    color = InkSecondary,
                )

                weeks.forEachIndexed { index, week ->
                    val rawValue = inputs[week.number].orEmpty()
                    val isFieldInvalid = rawValue.isNotBlank() && SaleNumbers.nonNegative(rawValue) == null

                    OutlinedTextField(
                        value = rawValue,
                        onValueChange = {
                            inputs = inputs + (week.number to it)
                            showError = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text(
                                stringResource(
                                    R.string.production_week_label,
                                    week.number,
                                    week.firstDayOfMonth,
                                    minOf(week.lastDayOfMonth, day),
                                ),
                            )
                        },
                        suffix = {
                            Text(
                                text = "kg",
                                color = InkSecondary,
                                fontWeight = FontWeight.Medium,
                            )
                        },
                        shape = FieldShape,
                        colors = fieldColors,
                        isError = isFieldInvalid,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = if (index == weeks.lastIndex) ImeAction.Done else ImeAction.Next,
                        ),
                    )
                }

                HorizontalDivider(color = BorderGray.copy(alpha = 0.7f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Total acumulado",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = InkSecondary,
                    )
                    Text(
                        text = if (isTotalFinite) formatKilograms(total.toDouble()) else "—",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                        fontWeight = FontWeight.Bold,
                        color = if (isValid) CoffeeGreen else InkSecondary,
                        maxLines = 1,
                    )
                }

                if (showError || hasInvalidInput) {
                    Text(
                        text = stringResource(R.string.production_invalid_week_kilograms),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    )
                } else if (nonBlankAmounts.isNotEmpty() && !isValid) {
                    Text(
                        text = stringResource(R.string.production_invalid_week_kilograms),
                        color = InkSecondary,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!isValid) {
                        showError = true
                    } else {
                        onApply(total)
                    }
                },
                enabled = isValid,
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
                    text = stringResource(R.string.production_apply_week_total),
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
}