package com.aca.appmovil.data

import com.aca.appmovil.domain.DailyManagementRepository
import com.aca.appmovil.domain.model.AssignedWorker
import com.aca.appmovil.domain.model.EmployeeOption
import com.aca.appmovil.domain.model.DailyMovement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URLEncoder

class CoffeeDailyManagementApi(
    private val transport: ApiTransport,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : DailyManagementRepository {
    override suspend fun activeWeek(farmId: Int): Int? = withContext(ioDispatcher) {
        val data = JsonParser.parseString(transport.request("GET", "/api/semanas/$farmId"))
            .asJsonObject.get("data")
        data?.takeUnless { it.isJsonNull }?.asInt
    }

    override suspend fun assignments(farmId: Int): List<AssignedWorker> = withContext(ioDispatcher) {
        JsonParser.parseString(transport.request("GET", "/api/asignaciones/$farmId"))
            .asJsonObject.getAsJsonArray("data").map { item ->
                val assignment = item.asJsonObject
                AssignedWorker(
                    assignmentId = assignment.get("id_asignacion").asInt,
                    employeeId = assignment.get("id_empleado").asInt,
                    name = assignment.get("nombre").asString,
                    weekId = assignment.get("id_semana").asInt,
                    kilograms = assignment.get("kilos").asInt,
                    advancesCop = assignment.get("adelantos").asLong,
                )
            }
    }

    override suspend fun searchEmployees(name: String): List<EmployeeOption> = withContext(ioDispatcher) {
        val query = URLEncoder.encode(name.trim(), "UTF-8")
        JsonParser.parseString(transport.request("GET", "/api/empleados/buscar?search=$query"))
            .asJsonObject.getAsJsonArray("data").map { item ->
                val employee = item.asJsonObject
                EmployeeOption(employee.get("id_empleado").asInt, employee.get("nombre").asString)
            }
    }

    override suspend fun createEmployee(name: String): Int = withContext(ioDispatcher) {
        val body = JsonObject().apply { addProperty("nombre", name.trim()) }
        JsonParser.parseString(transport.request("POST", "/api/empleados", body.toString()))
            .asJsonObject.getAsJsonObject("data").get("insertId").asInt
    }

    override suspend fun createWeek(farmId: Int, startDate: String, endDate: String) {
        withContext(ioDispatcher) {
            val body = JsonObject().apply {
                addProperty("fecha_inicio", startDate)
                addProperty("fecha_fin", endDate)
                addProperty("id_finca", farmId)
            }
            transport.request("POST", "/api/semanas", body.toString())
        }
    }

    override suspend fun finishWeek(weekId: Int) {
        withContext(ioDispatcher) { transport.request("PUT", "/api/semanas/$weekId") }
    }

    override suspend fun assignEmployee(employeeId: Int, weekId: Int) {
        withContext(ioDispatcher) {
            val body = JsonObject().apply {
                addProperty("id_empleado", employeeId)
                addProperty("id_semana", weekId)
            }
            transport.request("POST", "/api/asignaciones", body.toString())
        }
    }

    override suspend fun recordKilograms(assignmentId: Int, kilograms: Int) {
        withContext(ioDispatcher) {
            val body = JsonObject().apply {
                addProperty("kilos", kilograms)
                addProperty("id_asignacion", assignmentId)
            }
            transport.request("POST", "/api/jornales", body.toString())
        }
    }

    override suspend fun recordAdvance(assignmentId: Int, amountCop: Long) {
        withContext(ioDispatcher) {
            val body = JsonObject().apply {
                addProperty("valor", amountCop)
                addProperty("id_asignacion", assignmentId)
            }
            transport.request("POST", "/api/adelantos", body.toString())
        }
    }

    override suspend fun recordPayment(assignmentId: Int, amountCop: Long, description: String) {
        withContext(ioDispatcher) {
            val body = JsonObject().apply {
                addProperty("valor", amountCop)
                addProperty("observacion", description)
                addProperty("id_asignacion", assignmentId)
            }
            transport.request("POST", "/api/pagos", body.toString())
        }
    }

    override suspend fun kilogramHistory(assignmentId: Int): List<DailyMovement> =
        history("/api/jornales/historial-kilos/$assignmentId", "kilos")

    override suspend fun advanceHistory(assignmentId: Int): List<DailyMovement> =
        history("/api/adelantos/historial-adelantos/$assignmentId", "valor")

    private suspend fun history(path: String, valueField: String): List<DailyMovement> =
        withContext(ioDispatcher) {
            JsonParser.parseString(transport.request("GET", path))
                .asJsonObject.getAsJsonArray("data").map { item ->
                    val movement = item.asJsonObject
                    DailyMovement(
                        date = movement.get("fecha").asString.take(10),
                        time = movement.get("hora").asString,
                        value = movement.get(valueField).asLong,
                    )
                }
        }
}
