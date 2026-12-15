package com.aca.appmovil.domain.model

/** Trabajador y producción en kilogramos registrada cada día de una semana. */
data class Worker(
    val id: Int,
    val name: String,
    val farmName: String,
    val kilogramsByDay: Map<WorkDay, Double> = emptyMap(),
) {
    val weeklyKilograms: Double
        get() = kilogramsByDay.values.sum()
}

/** Días de registro de lunes a domingo, incluidos sábado y domingo. */
enum class WorkDay {
    MONDAY,
    TUESDAY,
    WEDNESDAY,
    THURSDAY,
    FRIDAY,
    SATURDAY,
    SUNDAY,
}
