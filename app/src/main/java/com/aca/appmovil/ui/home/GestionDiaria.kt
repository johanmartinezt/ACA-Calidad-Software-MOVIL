package com.aca.appmovil.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class Empleado(
    val id: Int,
    val nombre: String,
)

data class MovimientoSemana(
    val tipo: String,
    val valor: Double,
    val fechaHora: String,
)

data class RegistroSemanal(
    val empleado: Empleado,
    val kilos: Double = 0.0,
    val adelantos: Double = 0.0,
    val movimientos: List<MovimientoSemana> = emptyList(),
)

data class PagoHistorial(
    val id: Int,
    val empleadoNombre: String,
    val fechaHora: String,
    val kilos: Double,
    val precioArroba: Double,
    val precioKilo: Double,
    val adelantos: Double,
    val totalPagado: Double,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionDiariaScreen(
    modifier: Modifier = Modifier,
    nombreFinca: String = "FINCA FINCA",
    historialPagos: SnapshotStateList<PagoHistorial> = remember { mutableStateListOf() },
) {
    val verdeOscuro = Color(0xFF1B4D2B)
    val grisOscuroBoton = Color(0xFF1A2426)
    val cremaBoton = Color(0xFFF3E5C8)
    val verdeClaroTarjeta = Color(0xFFC8F3C8)
    val fondoPantalla = Color(0xFFF0F2F5)

    val opcionesArroba = remember { (5000..50000 step 500).map { it.toDouble() } }
    var precioArroba by remember { mutableDoubleStateOf(10000.0) }
    var menuArrobaAbierto by remember { mutableStateOf(false) }

    var fechaInicioSemana by remember { mutableStateOf<String?>(null) }
    var fechaFinSemana by remember { mutableStateOf<String?>(null) }
    val haySemanaActiva = fechaInicioSemana != null && fechaFinSemana != null

    val empleadosRegistrados = remember { mutableStateListOf<Empleado>() }
    val registrosSemana = remember { mutableStateListOf<RegistroSemanal>() }

    var textoBusqueda by remember { mutableStateOf("") }

    var mostrarModalNuevaSemana by remember { mutableStateOf(false) }
    var mostrarModalNuevoEmpleado by remember { mutableStateOf(false) }
    var mostrarModalAsignar by remember { mutableStateOf(false) }
    var mostrarModalFinalizar by remember { mutableStateOf(false) }
    var registroParaKilos by remember { mutableStateOf<RegistroSemanal?>(null) }
    var registroParaAdelanto by remember { mutableStateOf<RegistroSemanal?>(null) }
    var registroParaHistorial by remember { mutableStateOf<RegistroSemanal?>(null) }
    var tituloModalExito by remember { mutableStateOf<String?>(null) }

    val precioKiloActual = precioArroba / 12.5
    val totalKilosFinca = registrosSemana.sumOf { it.kilos }
    val totalPagarFinca = registrosSemana.sumOf { (it.kilos * precioKiloActual) - it.adelantos }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(fondoPantalla),
    ) {
        Surface(
            color = Color.White,
            shadowElevation = 2.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFFE11D48),
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = nombreFinca,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF1F2937),
                    )
                }

                Box {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier
                            .clickable { menuArrobaAbierto = true }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formatearPesos(precioArroba),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF111827),
                            )
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = "Cambiar precio arroba",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = "Precio arroba",
                            fontSize = 10.sp,
                            color = Color.Gray,
                        )
                    }

                    DropdownMenu(
                        expanded = menuArrobaAbierto,
                        onDismissRequest = { menuArrobaAbierto = false },
                        modifier = Modifier.heightIn(max = 260.dp),
                    ) {
                        opcionesArroba.forEach { valor ->
                            DropdownMenuItem(
                                text = { Text(formatearPesos(valor), fontSize = 13.sp) },
                                onClick = {
                                    precioArroba = valor
                                    menuArrobaAbierto = false
                                },
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Gestión de empleados",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFF111827),
                        )

                        if (!haySemanaActiva) {
                            Button(
                                onClick = { mostrarModalNuevaSemana = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = verdeOscuro),
                            ) {
                                Text(
                                    text = "Crear nueva semana",
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                )
                            }
                        } else {
                            Text(
                                text = "Semana: $fechaInicioSemana al $fechaFinSemana",
                                fontSize = 11.5.sp,
                                color = verdeOscuro,
                                fontWeight = FontWeight.SemiBold,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Button(
                                    onClick = { mostrarModalFinalizar = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp),
                                    shape = RoundedCornerShape(7.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = verdeOscuro),
                                ) {
                                    IconoFinalizar(
                                        colorCirculo = cremaBoton,
                                        colorCheck = verdeOscuro,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Finalizar",
                                        color = cremaBoton,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }

                                Button(
                                    onClick = { mostrarModalAsignar = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp),
                                    shape = RoundedCornerShape(7.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = grisOscuroBoton),
                                ) {
                                    IconoAsignar(
                                        colorTabla = cremaBoton,
                                        colorCheck = grisOscuroBoton,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Asignar",
                                        color = cremaBoton,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }

                                Button(
                                    onClick = { mostrarModalNuevoEmpleado = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp),
                                    shape = RoundedCornerShape(7.dp),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = verdeOscuro),
                                ) {
                                    IconoEmpleado(
                                        colorIcono = cremaBoton,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Empleado",
                                        color = cremaBoton,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = textoBusqueda,
                                onValueChange = { textoBusqueda = it },
                                placeholder = { Text("Buscar empleado...", fontSize = 12.5.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp),
                                    )
                                },
                                textStyle = TextStyle(fontSize = 13.sp),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )

                            Text(
                                text = "Empleados: ${registrosSemana.size}",
                                fontSize = 11.sp,
                                color = Color.Gray,
                            )
                        }
                    }
                }
            }

            if (haySemanaActiva) {
                val listaFiltrada = registrosSemana.filter {
                    it.empleado.nombre.contains(textoBusqueda, ignoreCase = true)
                }

                items(listaFiltrada, key = { it.empleado.id }) { registro ->
                    val salario = registro.kilos * precioKiloActual
                    val totalPagar = salario - registro.adelantos
                    val tieneMovimientos = registro.movimientos.isNotEmpty()

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(11.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = registro.empleado.nombre,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF111827),
                            )

                            HorizontalDivider(thickness = 0.6.dp)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Kilos: ${formatearNumero(registro.kilos)}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF374151),
                                )
                                Text(
                                    text = "Salario: ${formatearPesos(salario)}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF374151),
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Adelantos: ${formatearPesos(registro.adelantos)}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF374151),
                                )
                                Text(
                                    text = "Total: ${formatearPesos(totalPagar)}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = verdeOscuro,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Button(
                                    onClick = { registroParaKilos = registro },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(30.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = verdeOscuro),
                                ) {
                                    Text(
                                        text = "Kilos",
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }

                                Button(
                                    onClick = { registroParaAdelanto = registro },
                                    modifier = Modifier
                                        .weight(1.15f)
                                        .height(30.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = verdeOscuro),
                                ) {
                                    Text(
                                        text = "Adelantos",
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }

                                Button(
                                    onClick = { registroParaHistorial = registro },
                                    enabled = tieneMovimientos,
                                    modifier = Modifier
                                        .weight(1.05f)
                                        .height(30.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = verdeOscuro,
                                        disabledContainerColor = Color(0xFFD1D5DB),
                                    ),
                                ) {
                                    Text(
                                        text = "Historial",
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }

                                Button(
                                    onClick = {
                                        historialPagos.add(
                                            0,
                                            PagoHistorial(
                                                id = (historialPagos.maxOfOrNull { it.id } ?: 0) + 1,
                                                empleadoNombre = registro.empleado.nombre,
                                                fechaHora = obtenerFechaHoraActual(),
                                                kilos = registro.kilos,
                                                precioArroba = precioArroba,
                                                precioKilo = precioKiloActual,
                                                adelantos = registro.adelantos,
                                                totalPagado = totalPagar,
                                            ),
                                        )
                                        registrosSemana.remove(registro)
                                        tituloModalExito = "Pago Realizado Exitosamente!"
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(30.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = verdeOscuro),
                                ) {
                                    Text(
                                        text = "$ Pagar",
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "Total kilos recolectados: ${formatearNumero(totalKilosFinca)}",
                            fontSize = 12.5.sp,
                            color = Color(0xFF1F2937),
                        )
                        Text(
                            text = "Total a pagar: ${formatearPesos(totalPagarFinca)}",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1F2937),
                        )
                    }
                }
            }
        }
    }

    tituloModalExito?.let { titulo ->
        ModalExitoSweetAlert(
            titulo = titulo,
            onDismiss = { tituloModalExito = null },
        )
    }

    if (mostrarModalNuevaSemana) {
        var inicioDigitos by remember { mutableStateOf("") }
        var finDigitos by remember { mutableStateOf("") }
        var mensajeErrorFecha by remember { mutableStateOf<String?>(null) }
        var abrirPickerInicio by remember { mutableStateOf(false) }
        var abrirPickerFin by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { mostrarModalNuevaSemana = false },
            title = { Text("Nueva semana de trabajo", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = inicioDigitos,
                        onValueChange = { nuevo ->
                            inicioDigitos = nuevo.filter { it.isDigit() }.take(8)
                            mensajeErrorFecha = null
                        },
                        label = { Text("Fecha de inicio", fontSize = 12.sp) },
                        textStyle = TextStyle(fontSize = 13.5.sp),
                        visualTransformation = FechaMaskVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { abrirPickerInicio = true }) {
                                Icon(
                                    imageVector = Icons.Filled.DateRange,
                                    contentDescription = "Elegir fecha de inicio",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = finDigitos,
                        onValueChange = { nuevo ->
                            finDigitos = nuevo.filter { it.isDigit() }.take(8)
                            mensajeErrorFecha = null
                        },
                        label = { Text("Fecha fin", fontSize = 12.sp) },
                        textStyle = TextStyle(fontSize = 13.5.sp),
                        visualTransformation = FechaMaskVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { abrirPickerFin = true }) {
                                Icon(
                                    imageVector = Icons.Filled.DateRange,
                                    contentDescription = "Elegir fecha fin",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    mensajeErrorFecha?.let { error ->
                        Text(
                            text = error,
                            color = Color(0xFFDC2626),
                            fontSize = 11.5.sp,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val fechaIniTexto = formatearDigitosAFecha(inicioDigitos)
                        val fechaFinTexto = formatearDigitosAFecha(finDigitos)
                        val fechaIniDate = parsearFechaEstricta(fechaIniTexto)
                        val fechaFinDate = parsearFechaEstricta(fechaFinTexto)

                        when {
                            inicioDigitos.length < 8 || finDigitos.length < 8 -> {
                                mensajeErrorFecha = "Ambas fechas son obligatorias *"
                            }
                            fechaIniDate == null || fechaFinDate == null -> {
                                mensajeErrorFecha = "Ingresa fechas válidas en formato dd/mm/aaaa *"
                            }
                            !fechaFinDate.after(fechaIniDate) -> {
                                mensajeErrorFecha = "La fecha final debe ser posterior a la fecha inicial *"
                            }
                            else -> {
                                fechaInicioSemana = fechaIniTexto
                                fechaFinSemana = fechaFinTexto
                                registrosSemana.clear()
                                mostrarModalNuevaSemana = false
                                tituloModalExito = "Semana de Trabajo Registrada!"
                            }
                        }
                    },
                    modifier = Modifier.height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = verdeOscuro),
                ) { Text("Guardar", fontSize = 12.5.sp) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarModalNuevaSemana = false }) {
                    Text("Cancelar", fontSize = 12.5.sp)
                }
            },
        )

        if (abrirPickerInicio) {
            val pickerState = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { abrirPickerInicio = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            pickerState.selectedDateMillis?.let { millis ->
                                inicioDigitos = millisADigitosFecha(millis)
                                mensajeErrorFecha = null
                            }
                            abrirPickerInicio = false
                        },
                    ) { Text("Aceptar", fontSize = 12.5.sp) }
                },
                dismissButton = {
                    TextButton(onClick = { abrirPickerInicio = false }) {
                        Text("Cancelar", fontSize = 12.5.sp)
                    }
                },
            ) {
                DatePicker(state = pickerState)
            }
        }

        if (abrirPickerFin) {
            val pickerState = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { abrirPickerFin = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            pickerState.selectedDateMillis?.let { millis ->
                                finDigitos = millisADigitosFecha(millis)
                                mensajeErrorFecha = null
                            }
                            abrirPickerFin = false
                        },
                    ) { Text("Aceptar", fontSize = 12.5.sp) }
                },
                dismissButton = {
                    TextButton(onClick = { abrirPickerFin = false }) {
                        Text("Cancelar", fontSize = 12.5.sp)
                    }
                },
            ) {
                DatePicker(state = pickerState)
            }
        }
    }

    if (mostrarModalNuevoEmpleado) {
        var nombreEmpleado by remember { mutableStateOf("") }
        var mostrarErrorNombre by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { mostrarModalNuevoEmpleado = false },
            title = { Text("Registrar nuevo empleado", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    OutlinedTextField(
                        value = nombreEmpleado,
                        onValueChange = {
                            nombreEmpleado = it
                            mostrarErrorNombre = false
                        },
                        label = { Text("Nombre del empleado", fontSize = 12.sp) },
                        placeholder = { Text("Nombre", fontSize = 12.5.sp) },
                        textStyle = TextStyle(fontSize = 13.5.sp),
                        isError = mostrarErrorNombre,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (mostrarErrorNombre) {
                        Text(
                            text = "El nombre es obligatorio *",
                            color = Color(0xFFDC2626),
                            fontSize = 11.5.sp,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nombreEmpleado.isBlank()) {
                            mostrarErrorNombre = true
                        } else {
                            val nuevo = Empleado(
                                id = (empleadosRegistrados.maxOfOrNull { it.id } ?: 0) + 1,
                                nombre = nombreEmpleado.trim(),
                            )
                            empleadosRegistrados.add(nuevo)
                            mostrarModalNuevoEmpleado = false
                            tituloModalExito = "Empleado Registrado!"
                        }
                    },
                    modifier = Modifier.height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = verdeOscuro),
                ) { Text("Guardar", fontSize = 12.5.sp) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarModalNuevoEmpleado = false }) {
                    Text("Cerrar", fontSize = 12.5.sp)
                }
            },
        )
    }

    if (mostrarModalAsignar) {
        val disponibles = empleadosRegistrados.filter { emp ->
            registrosSemana.none { it.empleado.id == emp.id }
        }
        var seleccionado by remember { mutableStateOf<Empleado?>(null) }

        AlertDialog(
            onDismissRequest = { mostrarModalAsignar = false },
            title = { Text("Asignar empleado a semana", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                if (disponibles.isEmpty()) {
                    Text(
                        text = "No hay empleados disponibles. Registra uno primero con el botón Empleado.",
                        fontSize = 12.5.sp,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Selecciona un empleado:", fontSize = 12.sp)
                        disponibles.forEach { emp ->
                            val esElegido = seleccionado?.id == emp.id
                            OutlinedButton(
                                onClick = { seleccionado = emp },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(36.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (esElegido) verdeClaroTarjeta else Color.Transparent,
                                ),
                            ) {
                                Text(emp.nombre, color = Color(0xFF111827), fontSize = 12.5.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        seleccionado?.let {
                            registrosSemana.add(RegistroSemanal(empleado = it))
                            mostrarModalAsignar = false
                            tituloModalExito = "Empleado Asignado!"
                        }
                    },
                    enabled = seleccionado != null,
                    modifier = Modifier.height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = verdeOscuro),
                ) { Text("Asignar", fontSize = 12.5.sp) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarModalAsignar = false }) {
                    Text("Cancelar", fontSize = 12.5.sp)
                }
            },
        )
    }

    registroParaKilos?.let { registro ->
        var kilosTexto by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { registroParaKilos = null },
            title = { Text("Agregar kilos", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                OutlinedTextField(
                    value = kilosTexto,
                    onValueChange = { kilosTexto = it },
                    label = { Text("Cantidad de kilos", fontSize = 12.sp) },
                    placeholder = { Text("Kilos", fontSize = 12.5.sp) },
                    textStyle = TextStyle(fontSize = 13.5.sp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val kilosNuevos = kilosTexto.toDoubleOrNull() ?: 0.0
                        if (kilosNuevos > 0) {
                            val idx = registrosSemana.indexOf(registro)
                            if (idx != -1) {
                                val mov = MovimientoSemana(
                                    tipo = "Kilos",
                                    valor = kilosNuevos,
                                    fechaHora = obtenerFechaHoraActual(),
                                )
                                registrosSemana[idx] = registro.copy(
                                    kilos = registro.kilos + kilosNuevos,
                                    movimientos = registro.movimientos + mov,
                                )
                                registroParaKilos = null
                                tituloModalExito = "Kilos agregados exitosamente al jornal!"
                            } else {
                                registroParaKilos = null
                            }
                        } else {
                            registroParaKilos = null
                        }
                    },
                    modifier = Modifier.height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = verdeOscuro),
                ) { Text("Guardar", fontSize = 12.5.sp) }
            },
            dismissButton = {
                TextButton(onClick = { registroParaKilos = null }) {
                    Text("Cancelar", fontSize = 12.5.sp)
                }
            },
        )
    }

    registroParaAdelanto?.let { registro ->
        var montoTexto by remember { mutableStateOf("") }
        val adelantosEmpleado = registro.movimientos.filter { it.tipo == "Adelanto" }

        AlertDialog(
            onDismissRequest = { registroParaAdelanto = null },
            title = { Text("Registrar adelanto", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ingrese el monto del adelanto.", fontSize = 12.5.sp)
                    OutlinedTextField(
                        value = montoTexto,
                        onValueChange = { montoTexto = it },
                        placeholder = { Text("Monto", fontSize = 12.5.sp) },
                        textStyle = TextStyle(fontSize = 13.5.sp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (adelantosEmpleado.isEmpty()) {
                        Text(
                            text = "No hay adelantos registrados.",
                            fontSize = 11.5.sp,
                            color = Color.Gray,
                        )
                    } else {
                        adelantosEmpleado.forEach { ad ->
                            Text(
                                text = "• ${formatearPesos(ad.valor)} (${ad.fechaHora})",
                                fontSize = 11.5.sp,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val monto = montoTexto.toDoubleOrNull() ?: 0.0
                        if (monto > 0) {
                            val idx = registrosSemana.indexOf(registro)
                            if (idx != -1) {
                                val mov = MovimientoSemana(
                                    tipo = "Adelanto",
                                    valor = monto,
                                    fechaHora = obtenerFechaHoraActual(),
                                )
                                registrosSemana[idx] = registro.copy(
                                    adelantos = registro.adelantos + monto,
                                    movimientos = registro.movimientos + mov,
                                )
                            }
                        }
                        registroParaAdelanto = null
                    },
                    modifier = Modifier.height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = verdeOscuro),
                ) { Text("Guardar", fontSize = 12.5.sp) }
            },
            dismissButton = {
                TextButton(onClick = { registroParaAdelanto = null }) {
                    Text("Cerrar", fontSize = 12.5.sp)
                }
            },
        )
    }

    registroParaHistorial?.let { registro ->
        AlertDialog(
            onDismissRequest = { registroParaHistorial = null },
            title = { Text("Historial de esta semana", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    registro.movimientos.forEach { mov ->
                        val detalle = if (mov.tipo == "Kilos") {
                            "Agregó ${formatearNumero(mov.valor)} kilos"
                        } else {
                            "Adelanto de ${formatearPesos(mov.valor)}"
                        }
                        Text(
                            text = "• $detalle — ${mov.fechaHora}",
                            fontSize = 12.sp,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { registroParaHistorial = null }) {
                    Text("Cerrar", fontSize = 12.5.sp)
                }
            },
        )
    }

    if (mostrarModalFinalizar) {
        AlertDialog(
            onDismissRequest = { mostrarModalFinalizar = false },
            title = { Text("Finalizar semana", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                val aviso = if (registrosSemana.isNotEmpty()) {
                    "Aún hay ${registrosSemana.size} empleado(s) sin pagar en esta semana. ¿Seguro que deseas finalizarla?"
                } else {
                    "¿Deseas cerrar la semana laboral actual?"
                }
                Text(aviso, fontSize = 12.5.sp)
            },
            confirmButton = {
                Button(
                    onClick = {
                        fechaInicioSemana = null
                        fechaFinSemana = null
                        registrosSemana.clear()
                        mostrarModalFinalizar = false
                    },
                    modifier = Modifier.height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = verdeOscuro),
                ) { Text("Finalizar", fontSize = 12.5.sp) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarModalFinalizar = false }) {
                    Text("Cancelar", fontSize = 12.5.sp)
                }
            },
        )
    }
}

@Composable
private fun IconoFinalizar(
    colorCirculo: Color,
    colorCheck: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawCircle(color = colorCirculo)
        val path = Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.52f)
            lineTo(size.width * 0.44f, size.height * 0.68f)
            lineTo(size.width * 0.74f, size.height * 0.34f)
        }
        drawPath(
            path = path,
            color = colorCheck,
            style = Stroke(
                width = size.width * 0.14f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

@Composable
private fun IconoAsignar(
    colorTabla: Color,
    colorCheck: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            color = colorTabla,
            topLeft = Offset(size.width * 0.32f, size.height * 0.04f),
            size = Size(size.width * 0.36f, size.height * 0.20f),
            cornerRadius = CornerRadius(size.width * 0.08f, size.width * 0.08f),
        )
        drawRoundRect(
            color = colorTabla,
            topLeft = Offset(size.width * 0.16f, size.height * 0.16f),
            size = Size(size.width * 0.68f, size.height * 0.80f),
            cornerRadius = CornerRadius(size.width * 0.14f, size.width * 0.14f),
        )
        val path = Path().apply {
            moveTo(size.width * 0.32f, size.height * 0.58f)
            lineTo(size.width * 0.46f, size.height * 0.72f)
            lineTo(size.width * 0.70f, size.height * 0.44f)
        }
        drawPath(
            path = path,
            color = colorCheck,
            style = Stroke(
                width = size.width * 0.12f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

@Composable
private fun IconoEmpleado(
    colorIcono: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawCircle(
            color = colorIcono,
            radius = size.width * 0.17f,
            center = Offset(size.width * 0.36f, size.height * 0.30f),
        )
        val hombros = Path().apply {
            moveTo(size.width * 0.08f, size.height * 0.86f)
            quadraticTo(
                size.width * 0.08f,
                size.height * 0.56f,
                size.width * 0.36f,
                size.height * 0.56f,
            )
            quadraticTo(
                size.width * 0.64f,
                size.height * 0.56f,
                size.width * 0.64f,
                size.height * 0.86f,
            )
            close()
        }
        drawPath(path = hombros, color = colorIcono)
        val grosor = size.width * 0.11f
        drawLine(
            color = colorIcono,
            start = Offset(size.width * 0.78f, size.height * 0.34f),
            end = Offset(size.width * 0.78f, size.height * 0.62f),
            strokeWidth = grosor,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = colorIcono,
            start = Offset(size.width * 0.64f, size.height * 0.48f),
            end = Offset(size.width * 0.92f, size.height * 0.48f),
            strokeWidth = grosor,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun HistorialPagosScreen(
    historialPagos: List<PagoHistorial>,
    modifier: Modifier = Modifier,
    nombreFinca: String = "FINCA FINCA",
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF0F2F5)),
    ) {
        Surface(
            color = Color.White,
            shadowElevation = 2.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFFE11D48),
                    modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = nombreFinca,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color(0xFF1F2937),
                )
            }
        }

        ListaHistorialPagosContenido(historialPagos = historialPagos)
    }
}

@Composable
private fun ListaHistorialPagosContenido(historialPagos: List<PagoHistorial>) {
    val verdeOscuro = Color(0xFF1B4D2B)
    val verdeClaroTarjeta = Color(0xFFC8F3C8)
    val verdeBadgePagado = Color(0xFF2E7D32)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Historial de Pagos",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF111827),
                    )

                    if (historialPagos.isEmpty()) {
                        Text(
                            text = "Aún no se han registrado pagos.",
                            fontSize = 12.5.sp,
                            color = Color.Gray,
                        )
                    } else {
                        historialPagos.forEach { pago ->
                            Surface(
                                color = verdeClaroTarjeta,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DateRange,
                                        contentDescription = null,
                                        tint = verdeOscuro,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pago.empleadoNombre,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Color(0xFF111827),
                                        )
                                        Text(
                                            text = pago.fechaHora,
                                            fontSize = 10.5.sp,
                                            color = Color(0xFF374151),
                                        )
                                        Text(
                                            text = "Recolectó ${formatearNumero(pago.kilos)} kilos. Arroba: ${formatearPesos(pago.precioArroba)} · Kilo: ${formatearPesos(pago.precioKilo)}.",
                                            fontSize = 11.sp,
                                            color = Color(0xFF374151),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formatearPesos(pago.totalPagado),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Color(0xFF111827),
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Surface(
                                            color = verdeBadgePagado,
                                            shape = RoundedCornerShape(5.dp),
                                        ) {
                                            Text(
                                                text = "Pagado",
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(
                                                    horizontal = 6.dp,
                                                    vertical = 1.5.dp,
                                                ),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModalExitoSweetAlert(
    titulo: String,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(2.5.dp, Color(0xFFDCFCE7)),
                    modifier = Modifier.size(56.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Color(0xFF86EFAC),
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }

                Text(
                    text = titulo,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4B5563),
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = "Operación realizada correctamente.",
                    fontSize = 12.5.sp,
                    color = Color(0xFF6B7280),
                    textAlign = TextAlign.Center,
                )

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .height(34.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7066E0)),
                ) {
                    Text(
                        text = "OK",
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )
                }
            }
        }
    }
}

private class FechaMaskVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val plantilla = "dd/mm/aaaa"
        val digitos = text.text
        val construido = buildAnnotatedString {
            var idxDigito = 0
            for (i in plantilla.indices) {
                val chPlantilla = plantilla[i]
                if (chPlantilla == '/') {
                    withStyle(SpanStyle(color = Color(0xFF374151))) {
                        append('/')
                    }
                } else if (idxDigito < digitos.length) {
                    withStyle(SpanStyle(color = Color(0xFF111827))) {
                        append(digitos[idxDigito])
                    }
                    idxDigito++
                } else {
                    withStyle(SpanStyle(color = Color(0xFF9CA3AF))) {
                        append(chPlantilla)
                    }
                }
            }
        }

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return when (offset) {
                    0 -> 0
                    1 -> 1
                    2 -> 3
                    3 -> 4
                    4 -> 6
                    5 -> 7
                    6 -> 8
                    7 -> 9
                    else -> 10
                }
            }

            override fun transformedToOriginal(offset: Int): Int {
                val raw = when {
                    offset <= 0 -> 0
                    offset == 1 -> 1
                    offset in 2..3 -> 2
                    offset == 4 -> 3
                    offset in 5..6 -> 4
                    offset == 7 -> 5
                    offset == 8 -> 6
                    offset == 9 -> 7
                    else -> 8
                }
                return raw.coerceAtMost(digitos.length)
            }
        }

        return TransformedText(construido, mapping)
    }
}

private fun formatearDigitosAFecha(digitos: String): String {
    if (digitos.length < 8) return digitos
    return "${digitos.substring(0, 2)}/${digitos.substring(2, 4)}/${digitos.substring(4, 8)}"
}

private fun parsearFechaEstricta(fechaTexto: String): Date? {
    return try {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        sdf.isLenient = false
        sdf.parse(fechaTexto)
    } catch (_: Exception) {
        null
    }
}

private fun millisADigitosFecha(millis: Long): String {
    val sdf = SimpleDateFormat("ddMMyyyy", Locale.getDefault())
    sdf.timeZone = TimeZone.getTimeZone("UTC")
    return sdf.format(Date(millis))
}

private fun formatearPesos(valor: Double): String {
    val entero = valor.toLong()
    val formateado = String.format(Locale.US, "%,d", entero).replace(',', '.')
    return "$ $formateado"
}

private fun formatearNumero(valor: Double): String {
    return if (valor % 1.0 == 0.0) {
        valor.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", valor)
    }
}

private fun obtenerFechaHoraActual(): String {
    val formato = SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy, h:mm a", Locale("es", "CO"))
    return formato.format(Date())
}