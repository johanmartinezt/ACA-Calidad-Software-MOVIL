package com.aca.appmovil.ui.navigation

import androidx.compose.material.icons.filled.BarChart
import com.aca.appmovil.ui.production.CoffeeAnalyticsScreen
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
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
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.aca.appmovil.R
import com.aca.appmovil.domain.ArrobaPayment
import com.aca.appmovil.data.SalesRepositoryFactory
import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.ui.auth.LoginScreen
import com.aca.appmovil.ui.auth.AuthViewModel
import com.aca.appmovil.ui.components.GestCafeWordmark
import com.aca.appmovil.ui.farms.FarmsScreen
import com.aca.appmovil.ui.farms.FarmsViewModel
import com.aca.appmovil.ui.home.PaymentsHistoryRemoteScreen
import com.aca.appmovil.ui.home.PaymentsHistoryViewModel
import com.aca.appmovil.ui.home.HomeScreen
import com.aca.appmovil.ui.management.DailyManagementScreen
import com.aca.appmovil.ui.management.DailyManagementViewModel
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale
import com.aca.appmovil.ui.production.ProductionScreen
import com.aca.appmovil.ui.production.SalesViewModel

private const val HOME_DESTINATION = "home"
private const val GESTION_DESTINATION = "gestion"
private const val HISTORIAL_DESTINATION = "historial"
private const val PRODUCTION_DESTINATION = "production"
private const val FARMS_DESTINATION = "farms"

private const val ANALYTICS_DESTINATION = "analytics"

@Composable
fun GestCafeApp() {
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
    val authState by authViewModel.state.collectAsStateWithLifecycle()
    val session = authState.session
    if (session != null) {
        MainScaffold(session = session, onLogout = authViewModel::logout)
    } else {
        LoginScreen(
            onLogin = authViewModel::login,
            isLoading = authState.isLoading,
            errorMessage = authState.error,
        )
    }
}

@Composable
private fun MainScaffold(session: AppSession, onLogout: () -> Unit) {
    var selectedDestination by rememberSaveable {
        mutableStateOf(HOME_DESTINATION)
    }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val salesViewModel: SalesViewModel = viewModel()
    val salesState by salesViewModel.state.collectAsStateWithLifecycle()
    val farmsViewModel: FarmsViewModel = viewModel()
    val farmsState by farmsViewModel.state.collectAsStateWithLifecycle()
    val paymentsViewModel: PaymentsHistoryViewModel = viewModel()
    val paymentsState by paymentsViewModel.state.collectAsStateWithLifecycle()
    val managementViewModel: DailyManagementViewModel = viewModel()
    val managementState by managementViewModel.state.collectAsStateWithLifecycle()
    val selectedFarm = salesState.selectedFarm
    LaunchedEffect(session) {
        farmsViewModel.startSession(session)
    }
    LaunchedEffect(session, farmsState.farms) {
        val currentSession = session.withFarms(farmsState.farms)
        salesViewModel.startSession(SalesRepositoryFactory.create(currentSession))
        paymentsViewModel.startSession(currentSession)
        managementViewModel.startSession(currentSession)
    }
    LaunchedEffect(selectedDestination) {
        if (selectedDestination == ANALYTICS_DESTINATION) salesViewModel.refreshStatistics()
        if (selectedDestination == PRODUCTION_DESTINATION) salesViewModel.refreshSales()
        if (selectedDestination == FARMS_DESTINATION) farmsViewModel.refresh()
        if (selectedDestination == HISTORIAL_DESTINATION) paymentsViewModel.refresh()
        if (selectedDestination == GESTION_DESTINATION || selectedDestination == HOME_DESTINATION) {
            managementViewModel.refresh()
        }
    }
    val estimatedPayroll = managementState.assignments
        .takeIf { it.isNotEmpty() }
        ?.sumOf { worker ->
            if (worker.kilograms > 0) ArrobaPayment.amountCop(worker.kilograms, managementState.pricePerArrobaCop)
            else 0L
        }
        ?.let(BigDecimal::valueOf)

    val drawerColors = NavigationDrawerItemDefaults.colors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp),
                ) {
                    Text(
                        text = "GestCafé",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                    )
                    HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp))

                    NavigationDrawerItem(
                        selected = selectedDestination == HOME_DESTINATION,
                        onClick = {
                            selectedDestination = HOME_DESTINATION
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_home)) },
                        colors = drawerColors,
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                    )
                    NavigationDrawerItem(
                        selected = selectedDestination == GESTION_DESTINATION,
                        onClick = {
                            selectedDestination = GESTION_DESTINATION
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
                        label = { Text("Gestión") },
                        colors = drawerColors,
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                    )
                    NavigationDrawerItem(
                        selected = selectedDestination == HISTORIAL_DESTINATION,
                        onClick = {
                            selectedDestination = HISTORIAL_DESTINATION
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Filled.Paid, contentDescription = null) },
                        label = { Text("Historial") },
                        colors = drawerColors,
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                    )
                    NavigationDrawerItem(
                        selected = selectedDestination == FARMS_DESTINATION,
                        onClick = {
                            selectedDestination = FARMS_DESTINATION
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_farms)) },
                        colors = drawerColors,
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                    )
                    NavigationDrawerItem(
                        selected = selectedDestination == PRODUCTION_DESTINATION,
                        onClick = {
                            selectedDestination = PRODUCTION_DESTINATION
                            scope.launch { drawerState.close() }
                        },
                        icon = {
                            Icon(
                                Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                            )
                        },
                        label = { Text(stringResource(R.string.nav_production)) },
                        colors = drawerColors,
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                    )
                    NavigationDrawerItem(
                        selected = selectedDestination == ANALYTICS_DESTINATION,
                        onClick = {
                            selectedDestination = ANALYTICS_DESTINATION
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(Icons.Filled.BarChart, contentDescription = null) },
                        label = { Text("Gráficos / Estadísticas") },
                        colors = drawerColors,
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                    )
                }
            }
        },
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (selectedDestination != GESTION_DESTINATION && selectedDestination != HISTORIAL_DESTINATION) {
                    GestCafeTopBar(
                        farmName = if (selectedDestination == PRODUCTION_DESTINATION ||
                            selectedDestination == ANALYTICS_DESTINATION
                        ) selectedFarm?.name ?: "Sin finca seleccionada"
                        else managementState.farm?.name ?: "Sin finca seleccionada",
                        pricePerArrobaCop = managementState.pricePerArrobaCop,
                        userInitial = session.displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                        onProfileClick = {
                            salesViewModel.clearSession()
                            farmsViewModel.clearSession()
                            paymentsViewModel.clearSession()
                            managementViewModel.clearSession()
                            onLogout()
                        },
                        onMenuClick = { scope.launch { drawerState.open() } },
                    )
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 3.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(
                                    imageVector = Icons.Filled.Menu,
                                    contentDescription = "Abrir menú",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text(
                                text = if (selectedDestination == GESTION_DESTINATION) "Gestión" else "Historial",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            when (selectedDestination) {
                HOME_DESTINATION -> HomeScreen(
                    assignments = managementState.assignments,
                    estimatedPayment = estimatedPayroll,
                    weekActive = managementState.weekId != null,
                    farmName = managementState.farm?.name,
                    modifier = Modifier.padding(innerPadding),
                )

                GESTION_DESTINATION -> DailyManagementScreen(
                    farms = farmsState.farms,
                    state = managementState,
                    onSelectFarm = managementViewModel::selectFarm,
                    onChangePrice = managementViewModel::changePrice,
                    onRefresh = managementViewModel::refresh,
                    onCreateWeek = managementViewModel::createWeek,
                    onFinishWeek = managementViewModel::finishWeek,
                    onCreateEmployee = managementViewModel::createEmployee,
                    onSearchEmployees = managementViewModel::searchEmployees,
                    onAssignEmployee = managementViewModel::assignEmployee,
                    onRecordKilograms = managementViewModel::recordKilograms,
                    onRecordAdvance = managementViewModel::recordAdvance,
                    onRecordPayment = managementViewModel::recordPayment,
                    onShowHistory = managementViewModel::showHistory,
                    onCloseHistory = managementViewModel::closeHistory,
                    modifier = Modifier.padding(innerPadding),
                )

                HISTORIAL_DESTINATION -> PaymentsHistoryRemoteScreen(
                    farms = farmsState.farms,
                    state = paymentsState,
                    onSelectFarm = paymentsViewModel::selectFarm,
                    onSelectPage = paymentsViewModel::selectPage,
                    onRefresh = paymentsViewModel::refresh,
                    modifier = Modifier.padding(innerPadding),
                )

                FARMS_DESTINATION -> FarmsScreen(
                    farms = farmsState.farms,
                    modifier = Modifier.padding(innerPadding),
                    canEdit = session.role == "PROPIETARIO",
                    loading = farmsState.loading,
                    error = farmsState.error,
                    saved = farmsState.saved,
                    onRefresh = farmsViewModel::refresh,
                    onSave = farmsViewModel::save,
                )
                PRODUCTION_DESTINATION -> if (selectedFarm == null) {
                    FarmsScreen(salesState.farms, Modifier.padding(innerPadding))
                } else ProductionScreen(
                    farms = salesState.farms,
                    selectedFarm = selectedFarm,
                    sales = salesState.sales,
                    modifier = Modifier.padding(innerPadding),
                    statusMessage = salesState.salesError,
                    isLoading = salesState.salesLoading,
                    onFarmSelected = salesViewModel::selectFarm,
                    onRefresh = salesViewModel::refreshSales,
                    onSaveSale = salesViewModel::saveSale,
                )

                ANALYTICS_DESTINATION -> if (selectedFarm == null) {
                    FarmsScreen(salesState.farms, Modifier.padding(innerPadding))
                } else CoffeeAnalyticsScreen(
                    farmName = selectedFarm.name,
                    sales = salesState.sales,
                    modifier = Modifier.padding(innerPadding),
                    remoteCharts = salesState.charts,
                    onYearSelected = salesViewModel::selectYear,
                    statusMessage = salesState.analyticsError,
                    isLoading = salesState.analyticsLoading,
                    selectedYear = salesState.selectedYear,
                )

                else -> HomeScreen(
                    assignments = managementState.assignments,
                    estimatedPayment = estimatedPayroll,
                    weekActive = managementState.weekId != null,
                    farmName = managementState.farm?.name,
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun GestCafeTopBar(
    farmName: String,
    pricePerArrobaCop: Long,
    userInitial: String,
    onProfileClick: () -> Unit,
    onMenuClick: () -> Unit,
) {
    val profileAction = stringResource(R.string.logout_action)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onMenuClick) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "Abrir menú",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(modifier = Modifier.size(4.dp))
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
                            text = userInitial,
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
                        text = farmName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"))
                            .format(pricePerArrobaCop),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Precio arroba · sesión",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
