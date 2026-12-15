package com.aca.appmovil.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aca.appmovil.R
import com.aca.appmovil.domain.PayrollCalculator
import com.aca.appmovil.domain.model.Worker
import com.aca.appmovil.domain.model.CoffeeSale
import com.aca.appmovil.ui.auth.LoginScreen
import com.aca.appmovil.ui.components.GestCafeWordmark
import com.aca.appmovil.ui.farms.EmptyFarmsScreen
import com.aca.appmovil.ui.home.GestionDiariaScreen
import com.aca.appmovil.ui.home.HistorialPagosScreen
import com.aca.appmovil.ui.home.HomeScreen
import com.aca.appmovil.ui.home.PagoHistorial
import com.aca.appmovil.ui.payroll.WeeklyPayrollScreen
import com.aca.appmovil.ui.production.ProductionScreen

private const val HOME_DESTINATION = "home"
private const val GESTION_DESTINATION = "gestion"
private const val HISTORIAL_DESTINATION = "historial"
private const val PAYROLL_DESTINATION = "payroll"
private const val PRODUCTION_DESTINATION = "production"
private const val FARMS_DESTINATION = "farms"

@Composable
fun GestCafeApp() {
    var isLoggedIn by rememberSaveable { mutableStateOf(false) }

    if (isLoggedIn) {
        MainScaffold(onLogout = { isLoggedIn = false })
    } else {
        LoginScreen(onLogin = { isLoggedIn = true })
    }
}

@Composable
private fun MainScaffold(onLogout: () -> Unit) {
    var selectedDestination by rememberSaveable {
        mutableStateOf(HOME_DESTINATION)
    }
    val historialPagos = remember { mutableStateListOf<PagoHistorial>() }
    var workers by remember { mutableStateOf(emptyList<Worker>()) }
    var copPerPoundByFarm by remember { mutableStateOf(emptyMap<String, String>()) }
    var coffeeSales by remember { mutableStateOf(emptyList<CoffeeSale>()) }
    val configuredRates = copPerPoundByFarm.mapNotNull { (farmName, rawRate) ->
        rawRate.toLongOrNull()?.let { farmName to it }
    }.toMap()
    val estimatedPayroll = PayrollCalculator.estimateTotalPaymentInCop(
        workers = workers,
        copPerPoundByFarm = configuredRates,
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (selectedDestination != GESTION_DESTINATION && selectedDestination != HISTORIAL_DESTINATION) {
                GestCafeTopBar(onProfileClick = onLogout)
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                tonalElevation = 2.dp,
            ) {
                NavigationBarItem(
                    selected = selectedDestination == HOME_DESTINATION,
                    onClick = { selectedDestination = HOME_DESTINATION },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.nav_home),
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
                NavigationBarItem(
                    selected = selectedDestination == GESTION_DESTINATION,
                    onClick = { selectedDestination = GESTION_DESTINATION },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.DateRange,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    label = {
                        Text(
                            text = "Gestión",
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
                NavigationBarItem(
                    selected = selectedDestination == HISTORIAL_DESTINATION,
                    onClick = { selectedDestination = HISTORIAL_DESTINATION },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Paid,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    label = {
                        Text(
                            text = "Historial",
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
                NavigationBarItem(
                    selected = selectedDestination == PAYROLL_DESTINATION,
                    onClick = { selectedDestination = PAYROLL_DESTINATION },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Payments,
                            contentDescription = null,
                        )
                    },
                    label = { Text(stringResource(R.string.nav_payroll)) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
                NavigationBarItem(
                    selected = selectedDestination == PRODUCTION_DESTINATION,
                    onClick = { selectedDestination = PRODUCTION_DESTINATION },
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                        )
                    },
                    label = { Text(stringResource(R.string.nav_production)) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
                NavigationBarItem(
                    selected = selectedDestination == FARMS_DESTINATION,
                    onClick = { selectedDestination = FARMS_DESTINATION },
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.nav_farms),
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        },
    ) { innerPadding ->
        when (selectedDestination) {
            HOME_DESTINATION -> HomeScreen(
                workers = workers,
                estimatedPayment = estimatedPayroll,
                modifier = Modifier.padding(innerPadding),
            )
            GESTION_DESTINATION -> GestionDiariaScreen(
                modifier = Modifier.padding(innerPadding),
                historialPagos = historialPagos,
            )
            HISTORIAL_DESTINATION -> HistorialPagosScreen(
                historialPagos = historialPagos,
                modifier = Modifier.padding(innerPadding),
            )
            PAYROLL_DESTINATION -> WeeklyPayrollScreen(
                workers = workers,
                copPerPoundByFarm = copPerPoundByFarm,
                modifier = Modifier.padding(innerPadding),
                onAddWorker = { name, farmName ->
                    val trimmedFarmName = farmName.trim()
                    val canonicalFarmName = workers
                        .firstOrNull { it.farmName.equals(trimmedFarmName, ignoreCase = true) }
                        ?.farmName
                        ?: trimmedFarmName
                    val nextId = (workers.maxOfOrNull { it.id } ?: 0) + 1
                    workers = workers + Worker(
                        id = nextId,
                        name = name.trim(),
                        farmName = canonicalFarmName,
                    )
                },
                onRateChange = { farmName, value ->
                    copPerPoundByFarm = copPerPoundByFarm + (farmName to value)
                },
                onRecordKilograms = { workerId, day, kilograms ->
                    workers = workers.map { worker ->
                        if (worker.id == workerId) {
                            worker.copy(
                                kilogramsByDay = worker.kilogramsByDay + (day to kilograms),
                            )
                        } else {
                            worker
                        }
                    }
                },
            )
            FARMS_DESTINATION -> EmptyFarmsScreen(modifier = Modifier.padding(innerPadding))
            PRODUCTION_DESTINATION -> ProductionScreen(
                sales = coffeeSales,
                modifier = Modifier.padding(innerPadding),
                onAddSale = { buyerName, soldOnDate, year, month, kilogramsByWeek, totalReceivedCop ->
                    val nextId = (coffeeSales.maxOfOrNull { it.id } ?: 0) + 1
                    coffeeSales = coffeeSales + CoffeeSale(
                        id = nextId,
                        buyerName = buyerName,
                        soldOnDate = soldOnDate,
                        year = year,
                        month = month,
                        kilogramsByWeek = kilogramsByWeek,
                        totalReceivedCop = totalReceivedCop,
                    )
                },
            )
            else -> HomeScreen(
                workers = workers,
                estimatedPayment = estimatedPayroll,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

@Composable
private fun GestCafeTopBar(onProfileClick: () -> Unit) {
    val profileAction = stringResource(R.string.profile_demo_action)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GestCafeWordmark(style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onProfileClick,
                    modifier = Modifier.semantics {
                        contentDescription = profileAction
                    },
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "A",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.mock_farm_name),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.mock_price_value),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = stringResource(R.string.mock_price_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
