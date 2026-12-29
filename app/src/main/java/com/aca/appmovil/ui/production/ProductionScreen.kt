package com.aca.appmovil.ui.production

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aca.appmovil.R
import com.aca.appmovil.domain.ProductionCalendar
import com.aca.appmovil.domain.model.CoffeeSale
import com.aca.appmovil.domain.model.CoffeeSaleDetails
import com.aca.appmovil.domain.model.Farm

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
        FarmSelector(farms, selectedFarm, onFarmSelected)
        if (statusMessage != null) {
            Text(statusMessage, color = MaterialTheme.colorScheme.error)
        }
        ProductionSummaryCard(sales.sumOf { it.details.quantityKg }, sales.size)
        Button(
            onClick = {
                editingSaleId = null
                showDialog = true
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Filled.PointOfSale, contentDescription = null)
            Text(stringResource(R.string.production_add_sale), Modifier.padding(start = 8.dp))
        }
        TextButton(onClick = onRefresh, enabled = !isLoading) {
            Icon(Icons.Filled.Refresh, contentDescription = null)
            Text(stringResource(R.string.production_refresh_sales), Modifier.padding(start = 8.dp))
        }
        if (isLoading) {
            Text("Cargando ventas…", style = MaterialTheme.typography.bodyMedium)
        } else if (sales.isEmpty()) {
            EmptySalesCard()
        } else {
            Text(
                text = stringResource(R.string.production_sales_heading),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            sales.sortedByDescending { it.id }.forEach { sale ->
                SaleCard(sale) {
                    editingSaleId = sale.id
                    showDialog = true
                }
            }
        }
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
private fun ProductionSummaryCard(totalKilograms: Double, saleCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            SummaryMetric(
                label = stringResource(R.string.production_total_kilograms),
                value = formatKilograms(totalKilograms),
                modifier = Modifier.weight(1f),
            )
            SummaryMetric(
                label = stringResource(R.string.production_sales_count),
                value = saleCount.toString(),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SummaryMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary)
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

@Composable
private fun SaleCard(sale: CoffeeSale, onEdit: () -> Unit) {
    val details = sale.details
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.production_sale_number, sale.id),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                CoffeeTypeBadge(details.coffeeType)
            }
            Text(
                text = stringResource(R.string.production_sale_kilograms, formatKilograms(details.quantityKg)),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(stringResource(R.string.production_sale_value, formatCop(details.totalValueCop)))
            Text(
                text = stringResource(
                    R.string.production_sale_date,
                    ProductionCalendar.displayDate(details.soldOnDate),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onEdit) {
                Text(stringResource(R.string.production_edit_sale))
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
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                Icons.Filled.LocalCafe,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
            )
            Text(stringResource(R.string.production_empty_title), fontWeight = FontWeight.Bold)
            Text(
                stringResource(R.string.production_empty_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
