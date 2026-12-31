package com.aca.appmovil.ui.production

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aca.appmovil.R
import com.aca.appmovil.domain.ProductionCalendar
import com.aca.appmovil.domain.model.CoffeeSale
import com.aca.appmovil.domain.model.CoffeeSaleDetails
import com.aca.appmovil.domain.model.Farm

// Paleta GestCafé (versión web)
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

// Quita espacios normales, indivisibles (\u00A0) o finos (\u202F) después del signo $
private const val Ws = "[\\s\u00A0\u202F]"
private val CurrencySpaceRegex = Regex("\\$" + Ws + "+")

private fun cleanCurrencySpacing(text: String): String =
    CurrencySpaceRegex.replace(text) { "$" }

@Composable
fun ProductionScreen(
    farms: List<Farm>,
    selectedFarm: Farm,
    sales: List<CoffeeSale>,
    onFarmSelected: (Farm) -> Unit,
    onRefresh: () -> Unit,
    onSaveSale: (saleId: Int?, details: CoffeeSaleDetails) -> Unit,
    modifier: Modifier = Modifier,
    statusMessage: String? = null,
    isLoading: Boolean = false,
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var editingSaleId by rememberSaveable { mutableStateOf<Int?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.production_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )
                Text(
                    text = stringResource(R.string.production_description),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        lineHeight = 16.sp,
                    ),
                    color = InkSecondary,
                )
            }

            FarmSelector(farms, selectedFarm, onFarmSelected)

            if (statusMessage != null || isLoading) {
                StatusFeedbackCard(
                    isLoading = isLoading,
                    statusMessage = statusMessage,
                )
            }

            ProductionSummaryCard(sales.sumOf { it.details.quantityKg }, sales.size)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!isLoading && sales.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.production_sales_heading),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                OutlinedButton(
                    onClick = onRefresh,
                    enabled = !isLoading,
                    modifier = Modifier.height(38.dp),
                    shape = ControlShape,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (!isLoading) BorderGray else DividerGray,
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (!isLoading) PureWhite else DisabledBg,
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
                        tint = if (isLoading) MutedIconGray else CoffeeGreen,
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.production_refresh_sales),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            if (!isLoading) {
                if (sales.isEmpty()) {
                    EmptySalesCard()
                } else {
                    sales.sortedByDescending { it.id }.forEach { sale ->
                        SaleCard(sale) {
                            editingSaleId = sale.id
                            showDialog = true
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(78.dp))
        }

        AddSaleBottomBar(
            onClick = {
                editingSaleId = null
                showDialog = true
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }

    if (showDialog) {
        CoffeeSaleDialog(
            sale = sales.firstOrNull { it.id == editingSaleId },
            onDismiss = { showDialog = false },
            onConfirm = { details ->
                onSaveSale(editingSaleId, details)
                showDialog = false
            },
        )
    }
}

@Composable
private fun StatusFeedbackCard(
    isLoading: Boolean,
    statusMessage: String?,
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
            if (isLoading) {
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
                        text = "Cargando ventas…",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkPrimary,
                    )
                }
            }
            if (statusMessage != null) {
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun ProductionSummaryCard(totalKilograms: Double, saleCount: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        color = CoffeeGreen,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SummaryMetric(
                label = stringResource(R.string.production_total_kilograms),
                value = formatKilograms(totalKilograms),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(CoffeeCream.copy(alpha = 0.28f)),
            )
            SummaryMetric(
                label = stringResource(R.string.production_sales_count),
                value = saleCount.toString(),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
            )
        }
    }
}

@Composable
private fun SummaryMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
            color = CoffeeCreamMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 24.sp,
                lineHeight = 28.sp,
            ),
            fontWeight = FontWeight.Bold,
            color = CoffeeCream,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun SaleCard(sale: CoffeeSale, onEdit: () -> Unit) {
    val details = sale.details
    val formattedValue = cleanCurrencySpacing(
        stringResource(
            R.string.production_sale_value,
            cleanCurrencySpacing(formatCop(details.totalValueCop)),
        ),
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        color = CardWhite,
        border = BorderStroke(1.dp, BorderGray),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Franja superior verde: identifica claramente cada venta y su tipo de café
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(HeaderTopShape)
                    .background(CoffeeGreen)
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.production_sale_number, sale.id),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                    ),
                    fontWeight = FontWeight.Bold,
                    color = CoffeeCream,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                CoffeeTypeBadge(details.coffeeType)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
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
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = formattedValue,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 18.sp,
                                lineHeight = 23.sp,
                            ),
                            fontWeight = FontWeight.Bold,
                            color = CoffeeGreen,
                        )
                        Text(
                            text = stringResource(
                                R.string.production_sale_kilograms,
                                formatKilograms(details.quantityKg),
                            ),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.5.sp,
                                lineHeight = 20.sp,
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            R.string.production_sale_date,
                            ProductionCalendar.displayDate(details.soldOnDate),
                        ),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = InkSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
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
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.production_edit_sale),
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

@Composable
private fun EmptySalesCard() {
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
                text = stringResource(R.string.production_empty_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.production_empty_description),
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun AddSaleBottomBar(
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
                    imageVector = Icons.Filled.PointOfSale,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.production_add_sale),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}