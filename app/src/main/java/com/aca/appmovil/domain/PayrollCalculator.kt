package com.aca.appmovil.domain

import com.aca.appmovil.domain.model.Worker
import java.math.BigDecimal
import java.math.RoundingMode

/** Reglas de negocio para estimar la nómina semanal del prototipo. */
object PayrollCalculator {
    private val poundsPerKilogram = BigDecimal("2.20462")

    /** Convierte kilogramos usando la equivalencia acordada para el proyecto. */
    fun kilogramsToPounds(kilograms: Double): BigDecimal {
        require(kilograms.isFinite() && kilograms >= 0.0) {
            "Los kilogramos deben ser un valor finito no negativo."
        }

        return BigDecimal.valueOf(kilograms).multiply(poundsPerKilogram)
    }

    /** Calcula COP por trabajador y redondea al peso más cercano (HALF_UP). */
    fun estimatePaymentInCop(kilograms: Double, copPerPound: Long): BigDecimal {
        require(copPerPound >= 0) { "La tarifa por libra no puede ser negativa." }

        return kilogramsToPounds(kilograms)
            .multiply(BigDecimal.valueOf(copPerPound))
            .setScale(0, RoundingMode.HALF_UP)
    }

    /**
     * Devuelve null si no hay trabajadores o si alguna finca no tiene tarifa.
     * El total suma los pagos individuales ya redondeados al peso.
     */
    fun estimateTotalPaymentInCop(
        workers: List<Worker>,
        copPerPoundByFarm: Map<String, Long>,
    ): BigDecimal? {
        if (workers.isEmpty() || workers.any { it.farmName !in copPerPoundByFarm }) {
            return null
        }

        return workers.fold(BigDecimal.ZERO) { total, worker ->
            total.add(
                estimatePaymentInCop(
                    kilograms = worker.weeklyKilograms,
                    copPerPound = copPerPoundByFarm.getValue(worker.farmName),
                ),
            )
        }
    }
}
