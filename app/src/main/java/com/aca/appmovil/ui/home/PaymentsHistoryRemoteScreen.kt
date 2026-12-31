package com.aca.appmovil.ui.home

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aca.appmovil.domain.model.Farm
import java.text.NumberFormat
import java.util.Locale

//Paleta GuestCafé (versión web)
private val CoffeeGreen = Color(0xFF1A4D2E)
private val CoffeeCream = Color(0xFFF4E3C0)
private val CoffeeCreamMuted = Color(0xFFE0D2B8)
private val InkPrimary = Color(0xFF1B1B1B)
private val InkSecondary = Color(0xFF4B5563)
private val InkMuted = Color(0xFF6B7280)
private val MutedIconGray = Color(0xFF9CA3AF)
private val CardWhite = Color.White.copy(alpha = 0.96f)
private val PureWhite = Color.White
private val BorderGray = Color(0xFFD1D5DB)
private val DividerGray = Color(0xFFE5E7EB)
private val DisabledBg = Color(0xFFD4D6D8)
private val SoftGreenTint = Color(0xFFEEF3F0)

private val CardShape = RoundedCornerShape(12.dp)
private val ControlShape = RoundedCornerShape(8.dp)
private val HeaderTopShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)

// Quito espacio normal, indivisibles (\u00A0) o finos (\u202F) después del signo $
private const val Ws = "[\\s\u00A0\u202F]"
private val CurrencySpaceRegex = Regex("\\$$Ws+")
private val SpacesRegex = Regex(pattern = "$Ws+")
private val KilosRegex = Regex(
    pattern = "recolect[óo] (\\d+(?:[.,]\\d+)?) kilos?",
    option = RegexOption.IGNORE_CASE,
)
private val ArrobaPriceRegex = Regex(
    pattern = "se pag[óo] la arroba a \\$(\\d+(?:[.,]\\d+)*)",
    option = RegexOption.IGNORE_CASE,
)
private val KiloPriceRegex = Regex(
    pattern = "y el kilo a \\$(\\d+(?:[.,]\\d+)*)",
    option = RegexOption.IGNORE_CASE,
)

private data class PaymentBreakdown(
    val kilos: String,
    val arrobaPrice: String,
    val kiloPrice: String,
)

private fun cleanCurrencySpacing(text: String): String =
    CurrencySpaceRegex.replace(text) { "$" }

private fun parsePaymentBreakdown(description: String): PaymentBreakdown? {
    val singleSpaced = description.replace(SpacesRegex, " ")   // 1. Convierte \u00A0, \u202F y espacios repetidos en""
    val normalized = cleanCurrencySpacing(singleSpaced).trim() // 2. Quita el espacio después de "$" (p. ej. "$ 120" -> "$120")
    val kilos = KilosRegex.find(normalized)?.groupValues?.get(1) ?: return null
    val arrobaPrice = ArrobaPriceRegex.find(normalized)?.groupValues?.get(1) ?: return null
    val kiloPrice = KiloPriceRegex.find(normalized)?.groupValues?.get(1) ?: return null

    return PaymentBreakdown(kilos = kilos, arrobaPrice = arrobaPrice, kiloPrice = kiloPrice)
}

@Composable
fun PaymentsHistoryRemoteScreen(
    farms: List<Farm>,
    state: PaymentsHistoryState,
    onSelectFarm: (Farm) -> Unit,
    onSelectPage: (Int) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currency = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO")) }
    val showPaginationBar = farms.isNotEmpty() && state.totalPages > 1

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (farms.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CardShape,
                    color = CardWhite,
                    border = BorderStroke(1.dp, BorderGray),
                    shadowElevation = 2.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Historial de pagos",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                        )
                        Text(
                            text = "Pagos registrados en GuestCafé",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "No hay fincas vinculadas a esta cuenta.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary,
                        )
                    }
                }
                return@Column
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Historial de pagos",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )
                Text(
                    text = "Pagos registrados en GuestCafé",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    ),
                    color = InkSecondary,
                )
            }

            FarmAndRefreshRow(
                farms = farms,
                selectedFarmName = state.farm?.name,
                loading = state.loading,
                onSelectFarm = onSelectFarm,
                onRefresh = onRefresh,
            )

            if (state.loading || state.error != null) {
                StatusFeedbackCard(
                    loading = state.loading,
                    error = state.error,
                )
            }

            if (!state.loading && state.error == null && state.records.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CardShape,
                    color = CardWhite,
                    border = BorderStroke(1.dp, BorderGray),
                    shadowElevation = 2.dp,
                ) {
                    Text(
                        text = "No hay pagos registrados en esta página.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                    )
                }
            }

            state.records.forEach { payment ->
                PaymentRecordCard(
                    employee = payment.employee,
                    date = payment.date,
                    amountText = cleanCurrencySpacing(currency.format(payment.amountCop)),
                    description = payment.description,
                )
            }

            Spacer(modifier = Modifier.height(if (showPaginationBar) 74.dp else 12.dp))
        }

        if (showPaginationBar) {
            PaginationBar(
                page = state.page,
                totalPages = state.totalPages,
                loading = state.loading,
                onSelectPage = onSelectPage,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun PaymentRecordCard(
    employee: String,
    date: String,
    amountText: String,
    description: String,
) {
    val breakdown = remember(description) { parsePaymentBreakdown(description) }
    val cleanDescription = remember(description) { cleanCurrencySpacing(description) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        color = CardWhite,
        border = BorderStroke(1.dp, BorderGray),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Franja superior verde: agrupa claramente a quién y en qué fecha pertenece este pago
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(HeaderTopShape)
                    .background(CoffeeGreen)
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = employee,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                    ),
                    fontWeight = FontWeight.Bold,
                    color = CoffeeCream,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = date,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
                    fontWeight = FontWeight.Medium,
                    color = CoffeeCreamMuted,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Total pagado",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                        fontWeight = FontWeight.Medium,
                        color = InkSecondary,
                        maxLines = 1,
                    )
                    Text(
                        text = amountText,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 22.sp,
                            lineHeight = 26.sp,
                        ),
                        fontWeight = FontWeight.Bold,
                        color = CoffeeGreen,
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                if (description.isNotBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = ControlShape,
                        color = SoftGreenTint,
                        border = BorderStroke(1.dp, DividerGray),
                    ) {
                        if (breakdown != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                MetricCell(
                                    label = "Kilos",
                                    value = breakdown.kilos + " kg",
                                    modifier = Modifier.weight(1f),
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .fillMaxHeight()
                                        .background(BorderGray),
                                )
                                MetricCell(
                                    label = "Arroba",
                                    value = "$" + breakdown.arrobaPrice,
                                    modifier = Modifier.weight(1f),
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .fillMaxHeight()
                                        .background(BorderGray),
                                )
                                MetricCell(
                                    label = "Kilo",
                                    value = "$" + breakdown.kiloPrice,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        } else {
                            Text(
                                text = cleanDescription,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp,
                                ),
                                color = InkPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
            fontWeight = FontWeight.Medium,
            color = InkSecondary,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 14.sp,
                lineHeight = 18.sp,
            ),
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FarmAndRefreshRow(
    farms: List<Farm>,
    selectedFarmName: String?,
    loading: Boolean,
    onSelectFarm: (Farm) -> Unit,
    onRefresh: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            LightOutlinedButton(
                onClick = { menuOpen = true },
                enabled = !loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                contentPadding = PaddingValues(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            ) {
                Text(
                    text = selectedFarmName ?: "Elegir finca",
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start,
                )
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = if (loading) MutedIconGray else CoffeeGreen,
                )
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
            ) {
                farms.forEach { farm ->
                    DropdownMenuItem(
                        text = { Text(farm.name) },
                        onClick = {
                            menuOpen = false
                            onSelectFarm(farm)
                        },
                    )
                }
            }
        }

        LightOutlinedButton(
            onClick = onRefresh,
            enabled = !loading,
            modifier = Modifier.height(40.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = if (loading) MutedIconGray else CoffeeGreen,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "Actualizar", maxLines = 1, softWrap = false)
        }
    }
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
                        text = "Consultando pagos...",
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
private fun PaginationBar(
    page: Int,
    totalPages: Int,
    loading: Boolean,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, BorderGray),
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { onSelectPage(page - 1) },
                enabled = page > 1 && !loading,
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp),
                shape = ControlShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoffeeGreen,
                    contentColor = CoffeeCream,
                    disabledContainerColor = DisabledBg,
                    disabledContentColor = InkMuted,
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            ) {
                Text(
                    text = "Anterior",
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            Surface(
                shape = ControlShape,
                color = SoftGreenTint,
                border = BorderStroke(1.dp, BorderGray),
            ) {
                Text(
                    text = "$page / $totalPages",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            Button(
                onClick = { onSelectPage(page + 1) },
                enabled = page < totalPages && !loading,
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp),
                shape = ControlShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoffeeGreen,
                    contentColor = CoffeeCream,
                    disabledContainerColor = DisabledBg,
                    disabledContentColor = InkMuted,
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            ) {
                Text(
                    text = "Siguiente",
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun LightOutlinedButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = ControlShape,
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) BorderGray else DividerGray,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (enabled) PureWhite else DisabledBg,
            contentColor = InkPrimary,
            disabledContainerColor = DisabledBg,
            disabledContentColor = InkMuted,
        ),
        contentPadding = contentPadding,
        content = content,
    )
}