package com.aca.appmovil.domain

import com.aca.appmovil.domain.model.AssignedWorker
import com.aca.appmovil.domain.model.EmployeeOption
import com.aca.appmovil.domain.model.DailyMovement

interface DailyManagementRepository {
    suspend fun activeWeek(farmId: Int): Int?
    suspend fun assignments(farmId: Int): List<AssignedWorker>
    suspend fun searchEmployees(name: String): List<EmployeeOption>
    suspend fun createEmployee(name: String): Int
    suspend fun createWeek(farmId: Int, startDate: String, endDate: String)
    suspend fun finishWeek(weekId: Int)
    suspend fun assignEmployee(employeeId: Int, weekId: Int)
    suspend fun recordKilograms(assignmentId: Int, kilograms: Int)
    suspend fun recordAdvance(assignmentId: Int, amountCop: Long)
    suspend fun recordPayment(assignmentId: Int, amountCop: Long, description: String)
    suspend fun kilogramHistory(assignmentId: Int): List<DailyMovement>
    suspend fun advanceHistory(assignmentId: Int): List<DailyMovement>
}
