package com.aca.appmovil.ui.management

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aca.appmovil.domain.ArrobaPayment
import com.aca.appmovil.domain.model.Farm
import java.text.NumberFormat
import java.util.Locale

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

@Composable
fun DailyManagementScreen(
    farms: List<Farm>,
    state: DailyManagementState,
    @Suppress("UNUSED_PARAMETER") onSelectFarm: (Farm) -> Unit,
    onChangePrice: (Long) -> Unit,
    onRefresh: () -> Unit,
    onCreateWeek: (String, String) -> Unit,
    onFinishWeek: () -> Unit,
    onCreateEmployee: (String) -> Unit,
    onSearchEmployees: (String) -> Unit,
    onAssignEmployee: (Int) -> Unit,
    onRecordKilograms: (Int, Int) -> Unit,
    onRecordAdvance: (Int, Long) -> Unit,
    onRecordPayment: (Int) -> Unit,
    onShowHistory: (Int, MovementType) -> Unit,
    onCloseHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var action by remember { mutableStateOf<ManagementAction?>(null) }
    var searchName by remember { mutableStateOf("") }
    val money = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO")) }
    val busy = state.loading || state.saving

    LaunchedEffect(state.message) { if (state.message != null) action = null }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                            text = "Gestión diaria",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary,
                        )
                        Text(
                            text = "Primero registra o vincula una finca.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                        )
                    }
                }
                return@Column
            }

            DailyManagementHeader(
                pricePerArrobaCop = state.pricePerArrobaCop,
                money = money,
                onChangePrice = onChangePrice,
            )

            FarmAndRefreshRow(
                selectedFarmName = state.farm?.name ?: farms.firstOrNull()?.name,
                busy = busy,
                onRefresh = onRefresh,
            )

            Text(
                text = "Este precio se mantiene durante la sesión actual y no se guarda en el servidor.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                ),
                color = InkSecondary,
            )

            if (state.loading || state.saving || state.error != null || state.message != null) {
                StatusFeedbackCard(
                    loading = state.loading,
                    saving = state.saving,
                    error = state.error,
                    message = state.message,
                )
            }

            if (state.weekId == null) {
                EmptyWeekCard(
                    busy = busy,
                    onCreateWeekClick = { action = ManagementAction.NewWeek },
                )
            } else {
                ActiveWeekCard(
                    weekId = state.weekId,
                    totalKilograms = state.assignments.sumOf { it.kilograms },
                    workersCount = state.assignments.size,
                    searchName = searchName,
                    onSearchNameChange = { searchName = it },
                    state = state,
                    busy = busy,
                    onNewEmployeeClick = { action = ManagementAction.NewEmployee },
                    onFinishWeekClick = { action = ManagementAction.FinishWeek },
                    onSearchEmployees = onSearchEmployees,
                    onAssignEmployee = onAssignEmployee,
                )

                if (state.assignments.isEmpty() && !state.loading) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = CardShape,
                        color = CardWhite,
                        border = BorderStroke(1.dp, BorderGray),
                        shadowElevation = 2.dp,
                    ) {
                        Text(
                            text = "Aún no hay trabajadores asignados a esta semana.",
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                        )
                    }
                }

                state.assignments.forEach { worker ->
                    val paymentText = if (worker.kilograms > 0) {
                        money.format(ArrobaPayment.amountCop(worker.kilograms, state.pricePerArrobaCop))
                    } else {
                        null
                    }
                    WorkerAssignmentCard(
                        name = worker.name,
                        kilograms = worker.kilograms,
                        advancesText = money.format(worker.advancesCop),
                        paymentText = paymentText,
                        busy = busy,
                        onKilogramsClick = { action = ManagementAction.Kilograms(worker.assignmentId) },
                        onAdvanceClick = { action = ManagementAction.Advance(worker.assignmentId) },
                        onKilogramsHistoryClick = { onShowHistory(worker.assignmentId, MovementType.KILOGRAMS) },
                        onAdvancesHistoryClick = { onShowHistory(worker.assignmentId, MovementType.ADVANCES) },
                        onPaymentClick = { action = ManagementAction.Payment(worker.assignmentId) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    ManagementDialogs(
        action = action,
        state = state,
        busy = busy,
        money = money,
        onActionChange = { action = it },
        onCreateWeek = onCreateWeek,
        onCreateEmployee = onCreateEmployee,
        onRecordKilograms = onRecordKilograms,
        onRecordAdvance = onRecordAdvance,
        onRecordPayment = onRecordPayment,
        onFinishWeek = onFinishWeek,
        onCloseHistory = onCloseHistory,
    )
}

@Composable
private fun DailyManagementHeader(
    pricePerArrobaCop: Long,
    money: NumberFormat,
    onChangePrice: (Long) -> Unit,
) {
    var priceMenuOpen by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Gestión diaria",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = InkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Box {
            Surface(
                onClick = { priceMenuOpen = true },
                shape = RoundedCornerShape(10.dp),
                color = CoffeeGreen,
                shadowElevation = 2.dp,
            ) {
                Row(
                    modifier = Modifier.padding(start = 11.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Precio arroba",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CoffeeCreamMuted,
                            maxLines = 1,
                        )
                        Text(
                            text = money.format(pricePerArrobaCop),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CoffeeCream,
                            maxLines = 1,
                        )
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = CoffeeCream,
                    )
                }
            }
            DropdownMenu(
                expanded = priceMenuOpen,
                onDismissRequest = { priceMenuOpen = false },
            ) {
                (5_000L..20_000L step 500).forEach { price ->
                    DropdownMenuItem(
                        text = { Text(money.format(price)) },
                        onClick = {
                            priceMenuOpen = false
                            onChangePrice(price)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FarmAndRefreshRow(
    selectedFarmName: String?,
    busy: Boolean,
    onRefresh: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(40.dp),
            shape = ControlShape,
            color = PureWhite,
            border = BorderStroke(1.dp, BorderGray),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = CoffeeGreen,
                )
                Text(
                    text = selectedFarmName ?: "Sin finca seleccionada",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        LightOutlinedButton(
            onClick = onRefresh,
            enabled = !busy,
            modifier = Modifier.height(40.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = if (busy) MutedIconGray else CoffeeGreen,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "Actualizar", maxLines = 1, softWrap = false)
        }
    }
}

@Composable
private fun StatusFeedbackCard(
    loading: Boolean,
    saving: Boolean,
    error: String?,
    message: String?,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = ControlShape,
        color = CardWhite,
        border = BorderStroke(1.dp, BorderGray),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (loading) Text("Cargando semana y trabajadores...", style = MaterialTheme.typography.bodySmall, color = InkPrimary)
            if (saving) Text("Guardando en GuestCafé...", style = MaterialTheme.typography.bodySmall, color = InkPrimary)
            if (error != null) Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            if (message != null) Text(message, style = MaterialTheme.typography.bodySmall, color = CoffeeGreen, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun EmptyWeekCard(
    busy: Boolean,
    onCreateWeekClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        color = CardWhite,
        border = BorderStroke(1.dp, BorderGray),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "No hay semana activa en esta finca.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkPrimary,
            )
            Button(
                onClick = onCreateWeekClick,
                enabled = !busy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                shape = ControlShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoffeeGreen,
                    contentColor = CoffeeCream,
                    disabledContainerColor = DisabledBg,
                    disabledContentColor = InkMuted,
                ),
            ) {
                Text("Crear semana", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ActiveWeekCard(
    weekId: Int,
    totalKilograms: Int,
    workersCount: Int,
    searchName: String,
    onSearchNameChange: (String) -> Unit,
    state: DailyManagementState,
    busy: Boolean,
    onNewEmployeeClick: () -> Unit,
    onFinishWeekClick: () -> Unit,
    onSearchEmployees: (String) -> Unit,
    onAssignEmployee: (Int) -> Unit,
) {
    var searchExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(state.employeeOptions) {
        if (state.employeeOptions.isNotEmpty()) searchExpanded = true
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        color = CardWhite,
        border = BorderStroke(1.dp, BorderGray),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Encabezado compacto estilo tabla web (#1A4D2E + crema)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(HeaderTopShape)
                    .background(CoffeeGreen)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Semana activa #$weekId",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = CoffeeCream,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$totalKilograms kg · $workersCount trab.",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = CoffeeCreamMuted,
                    maxLines = 1,
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GreenActionButton(
                        text = "Trabajador",
                        icon = Icons.Filled.Add,
                        enabled = !busy,
                        onClick = onNewEmployeeClick,
                        modifier = Modifier.weight(1.12f),
                    )
                    GreenActionButton(
                        text = "Asignar",
                        icon = Icons.Filled.Search,
                        enabled = !busy,
                        activeToggle = searchExpanded,
                        onClick = { searchExpanded = !searchExpanded },
                        modifier = Modifier.weight(0.95f),
                    )
                    GreenActionButton(
                        text = "Finalizar",
                        icon = Icons.Filled.CheckCircle,
                        enabled = !busy,
                        onClick = onFinishWeekClick,
                        modifier = Modifier.weight(0.93f),
                    )
                }

                if (searchExpanded) {
                    EmployeeSearchRow(
                        searchName = searchName,
                        onSearchNameChange = onSearchNameChange,
                        busy = busy,
                        onSearchEmployees = onSearchEmployees,
                    )
                    EmployeeOptionsList(
                        state = state,
                        busy = busy,
                        onAssignEmployee = onAssignEmployee,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmployeeSearchRow(
    searchName: String,
    onSearchNameChange: (String) -> Unit,
    busy: Boolean,
    onSearchEmployees: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EmployeeSearchField(
            searchName = searchName,
            onSearchNameChange = onSearchNameChange,
            modifier = Modifier.weight(1f),
        )

        Button(
            onClick = { onSearchEmployees(searchName) },
            enabled = searchName.isNotBlank() && !busy,
            modifier = Modifier.height(38.dp),
            shape = ControlShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = CoffeeGreen,
                contentColor = CoffeeCream,
                disabledContainerColor = DisabledBg,
                disabledContentColor = InkMuted,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        ) {
            Text(
                text = "Buscar",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun EmployeeSearchField(
    searchName: String,
    onSearchNameChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchFocused by remember { mutableStateOf(false) }
    val borderWidth = if (searchFocused) 1.5.dp else 1.dp
    val borderColor = if (searchFocused) CoffeeGreen else BorderGray
    val iconTint = if (searchFocused) CoffeeGreen else MutedIconGray

    BasicTextField(
        value = searchName,
        onValueChange = onSearchNameChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = InkPrimary,
            fontSize = 13.sp,
        ),
        cursorBrush = SolidColor(CoffeeGreen),
        modifier = modifier
            .height(38.dp)
            .onFocusChanged { searchFocused = it.isFocused },
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PureWhite, ControlShape)
                    .border(
                        width = borderWidth,
                        color = borderColor,
                        shape = ControlShape,
                    )
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = iconTint,
                )
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (searchName.isEmpty()) {
                        Text(
                            text = "Buscar trabajador para asignar",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    innerTextField()
                }
            }
        },
    )
}

@Composable
private fun EmployeeOptionsList(
    state: DailyManagementState,
    busy: Boolean,
    onAssignEmployee: (Int) -> Unit,
) {
    if (state.employeeOptions.isEmpty()) return

    HorizontalDivider(color = DividerGray)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        state.employeeOptions.forEach { employee ->
            val assigned = state.assignments.any { it.employeeId == employee.id }
            EmployeeOptionButton(
                employeeName = employee.name,
                assigned = assigned,
                busy = busy,
                onClick = { onAssignEmployee(employee.id) },
            )
        }
    }
}

@Composable
private fun EmployeeOptionButton(
    employeeName: String,
    assigned: Boolean,
    busy: Boolean,
    onClick: () -> Unit,
) {
    val label = if (assigned) "$employeeName · ya asignado" else "Asignar a $employeeName"
    LightOutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp),
        enabled = !assigned && !busy,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun GreenActionButton(
    text: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    activeToggle: Boolean = false,
) {
    val container = when {
        !enabled -> DisabledBg
        activeToggle -> SoftGreenTint
        else -> CoffeeGreen
    }
    val content = when {
        !enabled -> InkMuted
        activeToggle -> CoffeeGreen
        else -> CoffeeCream
    }
    val border = if (activeToggle && enabled) BorderStroke(1.dp, CoffeeGreen) else null

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(36.dp),
        shape = ControlShape,
        border = border,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = DisabledBg,
            disabledContentColor = InkMuted,
        ),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun WorkerAssignmentCard(
    name: String,
    kilograms: Int,
    advancesText: String,
    paymentText: String?,
    busy: Boolean,
    onKilogramsClick: () -> Unit,
    onAdvanceClick: () -> Unit,
    onKilogramsHistoryClick: () -> Unit,
    onAdvancesHistoryClick: () -> Unit,
    onPaymentClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        color = CardWhite,
        border = BorderStroke(1.dp, BorderGray),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "$kilograms kg · adelantos: $advancesText",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                        ),
                        color = InkSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (paymentText != null) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Pago calculado",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 15.sp,
                            ),
                            fontWeight = FontWeight.Medium,
                            color = InkSecondary,
                            maxLines = 1,
                        )
                        Text(
                            text = paymentText,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 21.sp,
                                lineHeight = 25.sp,
                            ),
                            fontWeight = FontWeight.Bold,
                            color = CoffeeGreen,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            HorizontalDivider(color = DividerGray)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LightOutlinedButton(
                    onClick = onKilogramsClick,
                    enabled = !busy,
                    modifier = Modifier
                        .weight(if (paymentText != null) 0.78f else 1f)
                        .height(36.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                    Text(
                        text = "Kilos",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                LightOutlinedButton(
                    onClick = onAdvanceClick,
                    enabled = !busy,
                    modifier = Modifier
                        .weight(if (paymentText != null) 0.96f else 1f)
                        .height(36.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                    Text(
                        text = "Adelanto",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                if (paymentText != null) {
                    Button(
                        onClick = onPaymentClick,
                        enabled = !busy,
                        modifier = Modifier
                            .weight(1.30f)
                            .height(36.dp),
                        shape = ControlShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoffeeGreen,
                            contentColor = CoffeeCream,
                            disabledContainerColor = DisabledBg,
                            disabledContentColor = InkMuted,
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                        Text(
                            text = "Registrar pago",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(
                    onClick = onKilogramsHistoryClick,
                    modifier = Modifier
                        .weight(0.85f)
                        .heightIn(min = 28.dp),
                    colors = ButtonDefaults.textButtonColors(contentColor = CoffeeGreen),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "Historial kg",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                }
                TextButton(
                    onClick = onAdvancesHistoryClick,
                    modifier = Modifier
                        .weight(1.15f)
                        .heightIn(min = 28.dp),
                    colors = ButtonDefaults.textButtonColors(contentColor = CoffeeGreen),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "Historial adelantos",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun LightOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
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

@Composable
private fun ManagementDialogs(
    action: ManagementAction?,
    state: DailyManagementState,
    busy: Boolean,
    money: NumberFormat,
    onActionChange: (ManagementAction?) -> Unit,
    onCreateWeek: (String, String) -> Unit,
    onCreateEmployee: (String) -> Unit,
    onRecordKilograms: (Int, Int) -> Unit,
    onRecordAdvance: (Int, Long) -> Unit,
    onRecordPayment: (Int) -> Unit,
    onFinishWeek: () -> Unit,
    onCloseHistory: () -> Unit,
) {
    when (action) {
        ManagementAction.NewWeek -> WeekDialog(
            busy = busy,
            error = state.error,
            onDismiss = { onActionChange(null) },
            onSave = onCreateWeek,
        )
        ManagementAction.NewEmployee -> TextEntryDialog(
            title = "Registrar trabajador",
            label = "Nombre",
            busy = busy,
            error = state.error,
            validValue = { it.trim().matches(Regex("^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ ]+$")) },
            onDismiss = { onActionChange(null) },
            onSave = onCreateEmployee,
        )
        is ManagementAction.Kilograms -> TextEntryDialog(
            title = "Registrar kilos",
            label = "Kilos recolectados",
            busy = busy,
            error = state.error,
            validValue = { (it.toIntOrNull() ?: 0) > 0 },
            onDismiss = { onActionChange(null) },
            onSave = { value -> onRecordKilograms(action.assignmentId, value.toInt()) },
        )
        is ManagementAction.Advance -> TextEntryDialog(
            title = "Registrar adelanto",
            label = "Valor en COP",
            busy = busy,
            error = state.error,
            validValue = { (it.toLongOrNull() ?: 0L) > 0L },
            onDismiss = { onActionChange(null) },
            onSave = { value -> onRecordAdvance(action.assignmentId, value.toLong()) },
        )
        is ManagementAction.Payment -> {
            val worker = state.assignments.firstOrNull { it.assignmentId == action.assignmentId }
            if (worker != null) AlertDialog(
                onDismissRequest = { onActionChange(null) },
                title = { Text("Confirmar pago") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = worker.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary,
                        )
                        Text(
                            text = money.format(
                                ArrobaPayment.amountCop(worker.kilograms, state.pricePerArrobaCop),
                            ),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 24.sp,
                                lineHeight = 28.sp,
                            ),
                            fontWeight = FontWeight.Bold,
                            color = CoffeeGreen,
                        )
                        Text(
                            text = "Los adelantos se registran por separado y no se descuentan automáticamente de este pago.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { onRecordPayment(worker.assignmentId) },
                        enabled = !busy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoffeeGreen,
                            contentColor = CoffeeCream,
                        ),
                    ) { Text("Pagar") }
                },
                dismissButton = {
                    TextButton(
                        onClick = { onActionChange(null) },
                        colors = ButtonDefaults.textButtonColors(contentColor = CoffeeGreen),
                    ) { Text("Cancelar") }
                },
            )
        }
        ManagementAction.FinishWeek -> AlertDialog(
            onDismissRequest = { onActionChange(null) },
            title = { Text("Finalizar semana") },
            text = {
                Text("La semana dejará de aparecer como activa. Trabajadores aún sin pago: ${state.assignments.size}.")
            },
            confirmButton = {
                Button(
                    onClick = onFinishWeek,
                    enabled = !busy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoffeeGreen,
                        contentColor = CoffeeCream,
                    ),
                ) { Text("Finalizar") }
            },
            dismissButton = {
                TextButton(
                    onClick = { onActionChange(null) },
                    colors = ButtonDefaults.textButtonColors(contentColor = CoffeeGreen),
                ) { Text("Cancelar") }
            },
        )
        null -> Unit
    }

    if (state.historyAssignmentId != null && state.historyType != null) {
        AlertDialog(
            onDismissRequest = onCloseHistory,
            title = {
                Text(
                    if (state.historyType == MovementType.KILOGRAMS) {
                        "Historial de kilos"
                    } else {
                        "Historial de adelantos"
                    },
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    when {
                        state.historyLoading -> Text("Consultando historial...")
                        state.historyError != null -> Text(state.historyError, color = MaterialTheme.colorScheme.error)
                        state.history.isEmpty() -> Text("No hay movimientos registrados.")
                    }
                    state.history.forEachIndexed { index, movement ->
                        val value = if (state.historyType == MovementType.KILOGRAMS) {
                            "${movement.value} kg"
                        } else {
                            money.format(movement.value)
                        }
                        Text(
                            text = "${movement.date} ${movement.time} · $value",
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                        if (index < state.history.lastIndex) {
                            HorizontalDivider(color = DividerGray)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = onCloseHistory,
                    colors = ButtonDefaults.textButtonColors(contentColor = CoffeeGreen),
                ) { Text("Cerrar") }
            },
        )
    }
}

private sealed interface ManagementAction {
    data object NewWeek : ManagementAction
    data object NewEmployee : ManagementAction
    data class Kilograms(val assignmentId: Int) : ManagementAction
    data class Advance(val assignmentId: Int) : ManagementAction
    data class Payment(val assignmentId: Int) : ManagementAction
    data object FinishWeek : ManagementAction
}

@Composable
private fun WeekDialog(
    busy: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva semana") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("Inicio (AAAA-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = { Text("Fin (AAAA-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(startDate, endDate) },
                enabled = !busy && startDate.length == 10 && endDate.length == 10,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoffeeGreen,
                    contentColor = CoffeeCream,
                ),
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = CoffeeGreen),
            ) { Text("Cancelar") }
        },
    )
}

@Composable
private fun TextEntryDialog(
    title: String,
    label: String,
    busy: Boolean,
    error: String?,
    validValue: (String) -> Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var value by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text(label) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(value) },
                enabled = !busy && validValue(value),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoffeeGreen,
                    contentColor = CoffeeCream,
                ),
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = CoffeeGreen),
            ) { Text("Cancelar") }
        },
    )
}