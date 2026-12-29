package com.aca.appmovil.domain.model

data class AssignedWorker(
    val assignmentId: Int,
    val employeeId: Int,
    val name: String,
    val weekId: Int,
    val kilograms: Int,
    val advancesCop: Long,
)

data class EmployeeOption(val id: Int, val name: String)

data class DailyMovement(val date: String, val time: String, val value: Long)
