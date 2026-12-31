package com.aca.appmovil.ui.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemColors
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aca.appmovil.R
import com.aca.appmovil.data.SalesRepositoryFactory
import com.aca.appmovil.domain.ArrobaPayment
import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.domain.model.Farm
import com.aca.appmovil.ui.auth.AuthViewModel
import com.aca.appmovil.ui.auth.LoginScreen
import com.aca.appmovil.ui.auth.RegisterFarmScreen
import com.aca.appmovil.ui.auth.RegisterUserScreen
import com.aca.appmovil.ui.auth.ResetPasswordScreen
import com.aca.appmovil.ui.components.GuestCafeWordmarkCafeWordmark
import com.aca.appmovil.ui.farms.FarmPreview
import com.aca.appmovil.ui.farms.FarmsScreen
import com.aca.appmovil.ui.farms.FarmsSelectScreen
import com.aca.appmovil.ui.farms.FarmsViewModel
import com.aca.appmovil.ui.home.HomeScreen
import com.aca.appmovil.ui.home.PaymentsHistoryRemoteScreen
import com.aca.appmovil.ui.home.PaymentsHistoryViewModel
import com.aca.appmovil.ui.management.DailyManagementScreen
import com.aca.appmovil.ui.management.DailyManagementViewModel
import com.aca.appmovil.ui.production.CoffeeAnalyticsScreen
import com.aca.appmovil.ui.production.ProductionScreen
import com.aca.appmovil.ui.production.SalesViewModel
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.launch

private const val HOME_DESTINATION = "home"
private const val GESTION_DESTINATION = "gestion"
private const val HISTORIAL_DESTINATION = "historial"
private const val PRODUCTION_DESTINATION = "production"
private const val FARMS_DESTINATION = "farms"
private const val ANALYTICS_DESTINATION = "analytics"

// Paleta GuestCafé (versión web)
private val CoffeeGreen = Color(0xFF1A4D2E)
private val CoffeeGreenSelected = Color(0xFF2B6B44)
private val CoffeeCream = Color(0xFFF4E3C0)
private val CoffeeCreamBright = Color(0xFFFFF7E3)
private val CoffeeBrown = Color(0xFF68432E)
private val WarmStripBg = Color(0xFFF5F1E8)
private val SoftGreenTint = Color(0xFFEEF3F0)
private val WarmDivider = Color(0xFFE4DDD0)
private val BorderGray = Color(0xFFD1D5DB)
private val InkPrimary = Color(0xFF1B1B1B)
private val InkSecondary = Color(0xFF4B5563)
private val ActiveDotGreen = Color(0xFF00A96E)

// Rango de precios por arroba (de $ 5.000 a $ 20.000 en saltos de $ 500)
private val ARROBA_PRICE_OPTIONS: List<Long> = (5_000L..20_000L step 500L).toList()

private fun formatCopTight(amount: Long, locale: Locale): String {
    val number = NumberFormat.getIntegerInstance(locale).format(amount)
    return "$\u00A0$number"
}

@Composable
fun GuestCafeApp() {
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
    val authState by authViewModel.state.collectAsStateWithLifecycle()
    val session = authState.session
    var authRoute by rememberSaveable { mutableStateOf("login") }
    var authInfoMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedFarmId by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(session) {
        if (session != null) {
            authRoute = "login"
            authInfoMessage = null
        } else {
            selectedFarmId = null
        }
    }

    LaunchedEffect(authState.pendingOwnerSession) {
        if (authState.pendingOwnerSession != null && authRoute == "register") {
            authInfoMessage = null
            authRoute = "register_farm"
        }
    }

    LaunchedEffect(authState.registrationCompletedRole, authState.resetPasswordCompleted) {
        if (authState.registrationCompletedRole != null || authState.resetPasswordCompleted) {
            authInfoMessage = authState.infoMessage
            authViewModel.consumeCompletionEvents()
            authRoute = "login"
        }
    }

    if (session != null && selectedFarmId == null && session.farms.isNotEmpty()) {
        val farmPreviews = remember(session.farms, session.role, session.displayName) {
            session.farms.map { farm ->
                FarmPreview(
                    id = farm.id,
                    name = farm.name,
                    administrator = if (session.role == "ADMINISTRADOR") {
                        session.displayName.ifBlank { "—" }
                    } else {
                        "—"
                    },
                    location = farm.location.ifBlank { "Sin ubicación" },
                    hectares = farm.hectares.trim().toIntOrNull() ?: 0,
                )
            }
        }
        FarmsSelectScreen(
            farms = farmPreviews,
            onSelectFarm = { farm -> selectedFarmId = farm.id },
        )
    } else if (session != null) {
        MainScaffold(
            session = session,
            selectedFarmId = selectedFarmId,
            initialDestination = if (session.farms.isEmpty() && session.role == "PROPIETARIO") {
                FARMS_DESTINATION
            } else {
                HOME_DESTINATION
            },
            onSyncFarms = authViewModel::syncSessionFarms,
            onLogout = authViewModel::logout,
        )
    } else when (authRoute) {
        "reset" -> ResetPasswordScreen(
            onSave = authViewModel::resetPassword,
            onBackToLogin = {
                authViewModel.clearError()
                authRoute = "login"
            },
            isLoading = authState.isLoading,
            errorMessage = authState.error,
        )
        "register" -> RegisterUserScreen(
            onRegister = authViewModel::registerUser,
            onBackToLogin = {
                authViewModel.clearError()
                authRoute = "login"
            },
            isLoading = authState.isLoading,
            errorMessage = authState.error,
        )
        "register_farm" -> RegisterFarmScreen(
            onRegisterFarm = authViewModel::registerFarm,
            onFinish = {
                authInfoMessage = null
                authViewModel.finishOwnerRegistration()
            },
            onBackToLogin = {
                val savedCount = authState.registeredFarmsCount
                authViewModel.cancelPendingRegistration()
                authInfoMessage = if (savedCount > 0) {
                    "Cuenta creada con $savedCount finca(s) guardada(s). Inicia sesión para continuar."
                } else {
                    "Cuenta de propietario creada. Inicia sesión para agregar tus fincas."
                }
                authRoute = "login"
            },
            registeredCount = authState.registeredFarmsCount,
            farmSavedEvent = authState.farmSavedEvent,
            isLoading = authState.isLoading,
            errorMessage = authState.error,
        )
        else -> LoginScreen(
            onLogin = { identification, password ->
                authInfoMessage = null
                authViewModel.login(identification, password)
            },
            isLoading = authState.isLoading,
            errorMessage = authState.error,
            infoMessage = authInfoMessage,
            onForgotPassword = {
                authInfoMessage = null
                authViewModel.clearError()
                authRoute = "reset"
            },
            onCreateAccount = {
                authInfoMessage = null
                authViewModel.clearError()
                authRoute = "register"
            },
        )
    }
}

@Composable
private fun MainScaffold(
    session: AppSession,
    selectedFarmId: Int? = null,
    initialDestination: String = HOME_DESTINATION,
    onSyncFarms: (List<Farm>) -> Unit = {},
    onLogout: () -> Unit,
) {
    var selectedDestination by rememberSaveable { mutableStateOf(initialDestination) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val salesViewModel: SalesViewModel = viewModel()
    val salesState by salesViewModel.state.collectAsStateWithLifecycle()
    val farmsViewModel: FarmsViewModel = viewModel()
    val farmsState by farmsViewModel.state.collectAsStateWithLifecycle()
    val paymentsViewModel: PaymentsHistoryViewModel = viewModel()
    val managementViewModel: DailyManagementViewModel = viewModel()
    val managementState by managementViewModel.state.collectAsStateWithLifecycle()

    val orderedFarms = remember(farmsState.farms, selectedFarmId) {
        val active = selectedFarmId?.let { id -> farmsState.farms.firstOrNull { it.id == id } }
        if (active == null) farmsState.farms
        else listOf(active) + farmsState.farms.filterNot { it.id == active.id }
    }

    LaunchedEffect(session.userId, session.token) {
        farmsViewModel.startSession(session)
    }
    LaunchedEffect(session.userId, session.token, orderedFarms) {
        val currentSession = session.withFarms(orderedFarms)
        salesViewModel.startSession(SalesRepositoryFactory.create(currentSession))
        paymentsViewModel.startSession(currentSession)
        managementViewModel.startSession(currentSession)
    }
    LaunchedEffect(farmsState.farms, farmsState.loading) {
        if (!farmsState.loading && farmsState.farms.isNotEmpty()) {
            onSyncFarms(farmsState.farms)
        }
    }
    LaunchedEffect(selectedDestination) {
        refreshDestination(
            destination = selectedDestination,
            salesViewModel = salesViewModel,
            farmsViewModel = farmsViewModel,
            paymentsViewModel = paymentsViewModel,
            managementViewModel = managementViewModel,
        )
    }

    val estimatedPayroll = managementState.assignments
        .takeIf { it.isNotEmpty() }
        ?.sumOf { worker ->
            if (worker.kilograms > 0) ArrobaPayment.amountCop(worker.kilograms, managementState.pricePerArrobaCop)
            else 0L
        }
        ?.let(BigDecimal::valueOf)

    val navigateTo: (String) -> Unit = { destination ->
        selectedDestination = destination
        scope.launch { drawerState.close() }
    }

    val clearAllSessionsAndLogout: () -> Unit = {
        salesViewModel.clearSession()
        farmsViewModel.clearSession()
        paymentsViewModel.clearSession()
        managementViewModel.clearSession()
        onLogout()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            GuestCafeDrawerContentCafeDrawerContent(
                selectedDestination = selectedDestination,
                onNavigate = navigateTo,
            )
        },
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                GuestCafeAppTopBarCafeAppTopBar(
                    selectedDestination = selectedDestination,
                    salesFarmName = salesState.selectedFarm?.name,
                    managementFarmName = managementState.farm?.name,
                    pricePerArrobaCop = managementState.pricePerArrobaCop,
                    onPriceChange = managementViewModel::changePrice,
                    userName = session.displayName.trim().ifBlank { "Usuario" },
                    userRole = session.role,
                    onLogoutClick = clearAllSessionsAndLogout,
                    onMenuClick = { scope.launch { drawerState.open() } },
                )
            },
        ) { innerPadding ->
            GuestCafeDestinationContent(
                selectedDestination = selectedDestination,
                session = session,
                estimatedPayroll = estimatedPayroll,
                salesViewModel = salesViewModel,
                farmsViewModel = farmsViewModel,
                paymentsViewModel = paymentsViewModel,
                managementViewModel = managementViewModel,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

private fun refreshDestination(
    destination: String,
    salesViewModel: SalesViewModel,
    farmsViewModel: FarmsViewModel,
    paymentsViewModel: PaymentsHistoryViewModel,
    managementViewModel: DailyManagementViewModel,
) {
    when (destination) {
        ANALYTICS_DESTINATION -> salesViewModel.refreshStatistics()
        PRODUCTION_DESTINATION -> salesViewModel.refreshSales()
        FARMS_DESTINATION -> farmsViewModel.refresh()
        HISTORIAL_DESTINATION -> paymentsViewModel.refresh()
        GESTION_DESTINATION, HOME_DESTINATION -> managementViewModel.refresh()
    }
}

@Composable
private fun GuestCafeDrawerContentCafeDrawerContent(
    selectedDestination: String,
    onNavigate: (String) -> Unit,
) {
    val drawerItemColors = NavigationDrawerItemDefaults.colors(
        selectedContainerColor = CoffeeGreenSelected,
        unselectedContainerColor = Color.Transparent,
        selectedIconColor = CoffeeCreamBright,
        selectedTextColor = CoffeeCreamBright,
        unselectedIconColor = CoffeeCream,
        unselectedTextColor = CoffeeCream,
    )

    ModalDrawerSheet(
        drawerContainerColor = CoffeeGreen,
        drawerContentColor = CoffeeCream,
        drawerShape = RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp),
        modifier = Modifier.widthIn(max = 300.dp),
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                GuestCafeWordmarkCafeWordmark(
                    style = MaterialTheme.typography.headlineSmall,
                    guestColor = Color.White,
                    cafeColor = CoffeeCream,
                )
                Text(
                    text = "Gestión de fincas cafeteras",
                    style = MaterialTheme.typography.labelMedium,
                    color = CoffeeCream.copy(alpha = 0.80f),
                )
            }
            HorizontalDivider(
                color = CoffeeCream.copy(alpha = 0.22f),
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Mismo orden que el menú lateral web de GuestCafé
            GuestCafeDrawerItemCafeDrawerItem(
                label = stringResource(R.string.nav_home),
                icon = Icons.Filled.Home,
                selected = selectedDestination == HOME_DESTINATION,
                colors = drawerItemColors,
                onClick = { onNavigate(HOME_DESTINATION) },
            )
            GuestCafeDrawerItemCafeDrawerItem(
                label = "Gestión diaria",
                icon = Icons.Filled.Assessment,
                selected = selectedDestination == GESTION_DESTINATION,
                colors = drawerItemColors,
                onClick = { onNavigate(GESTION_DESTINATION) },
            )
            GuestCafeDrawerItemCafeDrawerItem(
                label = "Producción de café",
                icon = Icons.Filled.LocalOffer,
                selected = selectedDestination == PRODUCTION_DESTINATION,
                colors = drawerItemColors,
                onClick = { onNavigate(PRODUCTION_DESTINATION) },
            )
            GuestCafeDrawerItemCafeDrawerItem(
                label = "Historial de Pagos",
                icon = Icons.Filled.Paid,
                selected = selectedDestination == HISTORIAL_DESTINATION,
                colors = drawerItemColors,
                onClick = { onNavigate(HISTORIAL_DESTINATION) },
            )
            GuestCafeDrawerItemCafeDrawerItem(
                label = "Mis Fincas",
                icon = Icons.Filled.Storefront,
                selected = selectedDestination == FARMS_DESTINATION,
                colors = drawerItemColors,
                onClick = { onNavigate(FARMS_DESTINATION) },
            )
            GuestCafeDrawerItemCafeDrawerItem(
                label = "Gráficos / Estadísticas",
                icon = Icons.Filled.BarChart,
                selected = selectedDestination == ANALYTICS_DESTINATION,
                colors = drawerItemColors,
                onClick = { onNavigate(ANALYTICS_DESTINATION) },
            )
        }
    }
}

@Composable
private fun GuestCafeAppTopBarCafeAppTopBar(
    selectedDestination: String,
    salesFarmName: String?,
    managementFarmName: String?,
    pricePerArrobaCop: Long,
    onPriceChange: (Long) -> Unit,
    userName: String,
    userRole: String,
    onLogoutClick: () -> Unit,
    onMenuClick: () -> Unit,
) {
    if (selectedDestination != GESTION_DESTINATION && selectedDestination != HISTORIAL_DESTINATION) {
        GuestCafeTopBar(
            farmName = resolveTopBarFarmName(selectedDestination, salesFarmName, managementFarmName),
            pricePerArrobaCop = pricePerArrobaCop,
            onPriceChange = onPriceChange,
            userName = userName,
            userRole = userRole,
            onLogoutClick = onLogoutClick,
            onMenuClick = onMenuClick,
        )
    } else {
        GuestCafeSimpleTopBarCafeSimpleTopBar(
            title = if (selectedDestination == GESTION_DESTINATION) "Gestión diaria" else "Historial de Pagos",
            onMenuClick = onMenuClick,
        )
    }
}

private fun resolveTopBarFarmName(
    destination: String,
    salesFarmName: String?,
    managementFarmName: String?,
): String {
    val activeName = if (destination == PRODUCTION_DESTINATION || destination == ANALYTICS_DESTINATION) {
        salesFarmName
    } else {
        managementFarmName
    }
    return activeName ?: "Sin finca seleccionada"
}

@Composable
private fun GuestCafeSimpleTopBarCafeSimpleTopBar(
    title: String,
    onMenuClick: () -> Unit,
) {
    Surface(
        color = Color.White,
        shadowElevation = 3.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onMenuClick) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "Abrir menú",
                        tint = CoffeeGreen,
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(CoffeeGreen),
            )
        }
    }
}

@Composable
private fun GuestCafeDestinationContent(
    selectedDestination: String,
    session: AppSession,
    estimatedPayroll: BigDecimal?,
    salesViewModel: SalesViewModel,
    farmsViewModel: FarmsViewModel,
    paymentsViewModel: PaymentsHistoryViewModel,
    managementViewModel: DailyManagementViewModel,
    modifier: Modifier = Modifier,
) {
    val salesState by salesViewModel.state.collectAsStateWithLifecycle()
    val farmsState by farmsViewModel.state.collectAsStateWithLifecycle()
    val paymentsState by paymentsViewModel.state.collectAsStateWithLifecycle()
    val managementState by managementViewModel.state.collectAsStateWithLifecycle()
    val selectedFarm = salesState.selectedFarm

    when (selectedDestination) {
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
            modifier = modifier,
        )

        HISTORIAL_DESTINATION -> PaymentsHistoryRemoteScreen(
            farms = farmsState.farms,
            state = paymentsState,
            onSelectFarm = paymentsViewModel::selectFarm,
            onSelectPage = paymentsViewModel::selectPage,
            onRefresh = paymentsViewModel::refresh,
            modifier = modifier,
        )

        FARMS_DESTINATION -> FarmsScreen(
            farms = farmsState.farms,
            modifier = modifier,
            canEdit = session.role == "PROPIETARIO",
            loading = farmsState.loading,
            error = farmsState.error,
            saved = farmsState.saved,
            onRefresh = farmsViewModel::refresh,
            onSave = farmsViewModel::save,
        )

        PRODUCTION_DESTINATION -> if (selectedFarm == null) {
            FarmsScreen(salesState.farms, modifier)
        } else ProductionScreen(
            farms = salesState.farms,
            selectedFarm = selectedFarm,
            sales = salesState.sales,
            modifier = modifier,
            statusMessage = salesState.salesError,
            isLoading = salesState.salesLoading,
            onFarmSelected = salesViewModel::selectFarm,
            onRefresh = salesViewModel::refreshSales,
            onSaveSale = salesViewModel::saveSale,
        )

        ANALYTICS_DESTINATION -> if (selectedFarm == null) {
            FarmsScreen(salesState.farms, modifier)
        } else CoffeeAnalyticsScreen(
            farmName = selectedFarm.name,
            sales = salesState.sales,
            modifier = modifier,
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
            modifier = modifier,
        )
    }
}

@Composable
private fun GuestCafeDrawerItemCafeDrawerItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    colors: NavigationDrawerItemColors,
    onClick: () -> Unit,
) {
    NavigationDrawerItem(
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
        },
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        colors = colors,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
    )
}

@Composable
private fun GuestCafeTopBar(
    farmName: String,
    pricePerArrobaCop: Long,
    onPriceChange: (Long) -> Unit,
    userName: String,
    userRole: String,
    onLogoutClick: () -> Unit,
    onMenuClick: () -> Unit,
) {
    val esCoLocale = Locale.forLanguageTag("es-CO")
    val cleanUserName = userName.trim().ifBlank { "Usuario" }
    val roleLabel = userRole
        .replace('_', ' ')
        .lowercase(esCoLocale)
        .replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(esCoLocale) else it.toString()
        }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    Surface(
        color = Color.White,
        shadowElevation = 3.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Fila superior: menú, logo y perfil
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 8.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onMenuClick) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "Abrir menú",
                        tint = CoffeeGreen,
                    )
                }
                Spacer(modifier = Modifier.size(2.dp))
                GuestCafeWordmarkCafeWordmark(style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.weight(1f))

                ProfileMenuButton(
                    cleanUserName = cleanUserName,
                    roleLabel = roleLabel,
                    onRequestLogout = { showLogoutConfirm = true },
                )
            }

            HorizontalDivider(color = WarmDivider)

            // Franja inferior cálida: finca activa y selector interactivo de precio por arroba
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WarmStripBg)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = CoffeeBrown,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = farmName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                ArrobaPriceSelector(
                    pricePerArrobaCop = pricePerArrobaCop,
                    esCoLocale = esCoLocale,
                    onPriceChange = onPriceChange,
                )
            }

            // Línea verde GuestCafé para enmarcar la barra sobre el fondo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(CoffeeGreen),
            )
        }
    }

    if (showLogoutConfirm) {
        LogoutConfirmDialog(
            onConfirm = {
                showLogoutConfirm = false
                onLogoutClick()
            },
            onDismiss = { showLogoutConfirm = false },
        )
    }
}

@Composable
private fun ProfileMenuButton(
    cleanUserName: String,
    roleLabel: String,
    onRequestLogout: () -> Unit,
) {
    val userInitial = cleanUserName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    var menuExpanded by remember { mutableStateOf(false) }

    Box {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button) { menuExpanded = true }
                .semantics { contentDescription = "Cuenta de $cleanUserName" },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(CoffeeGreen),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = userInitial,
                        color = CoffeeCream,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 1.dp, y = (-1).dp)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(ActiveDotGreen)
                        .border(
                            width = 2.dp,
                            color = CoffeeGreen,
                            shape = CircleShape,
                        ),
                )
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BorderGray),
        ) {
            ProfileDropdownHeader(
                cleanUserName = cleanUserName,
                roleLabel = roleLabel,
            )
            HorizontalDivider(color = WarmDivider)
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(R.string.logout_action),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                    )
                },
                onClick = {
                    menuExpanded = false
                    onRequestLogout()
                },
            )
        }
    }
}

@Composable
private fun ProfileDropdownHeader(
    cleanUserName: String,
    roleLabel: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(WarmStripBg)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Person,
            contentDescription = null,
            tint = CoffeeGreen,
            modifier = Modifier.size(20.dp),
        )
        Column {
            Text(
                text = cleanUserName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary,
            )
            if (roleLabel.isNotBlank()) {
                Text(
                    text = roleLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = CoffeeBrown,
                )
            }
        }
    }
}

@Composable
private fun ArrobaPriceSelector(
    pricePerArrobaCop: Long,
    esCoLocale: Locale,
    onPriceChange: (Long) -> Unit,
) {
    var priceMenuExpanded by remember { mutableStateOf(false) }
    val priceOptions = remember(pricePerArrobaCop) {
        if (pricePerArrobaCop in ARROBA_PRICE_OPTIONS) {
            ARROBA_PRICE_OPTIONS
        } else {
            (ARROBA_PRICE_OPTIONS + pricePerArrobaCop).sorted()
        }
    }
    val priceScrollState = rememberScrollState()
    val density = LocalDensity.current
    val arrowRotation by animateFloatAsState(
        targetValue = if (priceMenuExpanded) 180f else 0f,
        label = "arrobaArrowRotation",
    )
    val borderWidth = if (priceMenuExpanded) 1.5.dp else 1.dp
    val borderColor = if (priceMenuExpanded) CoffeeGreen else BorderGray

    LaunchedEffect(priceMenuExpanded) {
        if (priceMenuExpanded) {
            val selectedIndex = priceOptions.indexOf(pricePerArrobaCop).coerceAtLeast(0)
            val offsetIndex = (selectedIndex - 1).coerceAtLeast(0)
            val targetPx = with(density) { (offsetIndex * 46).dp.roundToPx() }
            withFrameNanos { }
            priceScrollState.scrollTo(targetPx)
        }
    }

    Column(horizontalAlignment = Alignment.End) {
        Box {
            Surface(
                onClick = { priceMenuExpanded = true },
                shape = RoundedCornerShape(8.dp),
                color = Color.White,
                border = BorderStroke(width = borderWidth, color = borderColor),
                modifier = Modifier.semantics {
                    contentDescription = "Cambiar precio por arroba"
                },
            ) {
                Row(
                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = formatCopTight(pricePerArrobaCop, esCoLocale),
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                        fontWeight = FontWeight.Bold,
                        color = CoffeeGreen,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = null,
                        tint = CoffeeGreen,
                        modifier = Modifier
                            .size(20.dp)
                            .rotate(arrowRotation),
                    )
                }
            }

            DropdownMenu(
                expanded = priceMenuExpanded,
                onDismissRequest = { priceMenuExpanded = false },
                scrollState = priceScrollState,
                shape = RoundedCornerShape(10.dp),
                containerColor = Color.White,
                border = BorderStroke(1.dp, BorderGray),
                modifier = Modifier
                    .widthIn(min = 160.dp)
                    .heightIn(max = 330.dp),
            ) {
                Text(
                    text = "Precio por arroba",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = CoffeeBrown,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(WarmStripBg)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                )
                HorizontalDivider(color = WarmDivider)
                priceOptions.forEach { price ->
                    ArrobaPriceMenuItem(
                        priceLabel = formatCopTight(price, esCoLocale),
                        isSelected = price == pricePerArrobaCop,
                        onClick = {
                            priceMenuExpanded = false
                            onPriceChange(price)
                        },
                    )
                }
            }
        }
        Text(
            text = "Precio arroba · sesión",
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary,
            modifier = Modifier.padding(top = 2.dp, end = 2.dp),
        )
    }
}

@Composable
private fun ArrobaPriceMenuItem(
    priceLabel: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
    val textColor = if (isSelected) CoffeeGreen else InkPrimary
    val rowBackground = if (isSelected) SoftGreenTint else Color.Transparent

    DropdownMenuItem(
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = priceLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                    fontWeight = fontWeight,
                    color = textColor,
                    maxLines = 1,
                    softWrap = false,
                )
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Seleccionado",
                        tint = CoffeeGreen,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        },
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        modifier = Modifier.background(rowBackground),
        onClick = onClick,
    )
}

@Composable
private fun LogoutConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        containerColor = Color.White,
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "¿Cerrar sesión?",
                color = InkPrimary,
            )
        },
        text = {
            Text(
                text = "Saldrás de tu cuenta en este dispositivo y tendrás que ingresar nuevamente.",
                color = InkSecondary,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) {
                Text(stringResource(R.string.logout_action))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = CoffeeGreen),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}