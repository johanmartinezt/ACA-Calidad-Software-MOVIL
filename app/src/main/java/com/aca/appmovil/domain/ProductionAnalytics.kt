package com.aca.appmovil.domain

import com.aca.appmovil.domain.model.CoffeeSale
import com.aca.appmovil.domain.model.CoffeeType
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

/** Resumen mensual acumulado (kilos y valor total) para un tipo de café. */
data class MonthlyCoffeeStat(
    val year: Int,
    val month: Int,
    val totalKilograms: Double,
    val totalCop: BigDecimal,
)

/** Datos listos para graficar por tipo de café en un año seleccionado. */
data class CoffeeTypeChartData(
    val coffeeType: CoffeeType,
    val year: Int,
    val monthlyStats: List<MonthlyCoffeeStat>,
    val kgAxisMax: Double,
    val copAxisMax: Double,
    val axisSteps: Int = 5,
)

/** Transforma las ventas registradas en series mensuales para los gráficos. */
object ProductionAnalytics {
    private val spanishColombiaLocale = Locale.forLanguageTag("es-CO")

    fun availableYears(sales: List<CoffeeSale>, currentYear: Int): List<Int> =
        (sales.map { it.details.year } + currentYear).distinct().sortedDescending()

    /**
     * Construye un gráfico por cada tipo de café que tenga ventas en [year].
     * Si un tipo (por ejemplo, Pasilla) no tiene ventas en ese año, no genera tarjeta.
     */
    fun chartsForYear(
        sales: List<CoffeeSale>,
        year: Int,
        axisSteps: Int = 5,
    ): List<CoffeeTypeChartData> {
        val salesInYear = sales.filter { it.details.year == year }
        if (salesInYear.isEmpty()) return emptyList()

        return CoffeeType.entries.mapNotNull { type ->
            val typeSales = salesInYear.filter { it.details.coffeeType == type }
            if (typeSales.isEmpty()) return@mapNotNull null

            val monthlyStats = typeSales
                .groupBy { it.details.month }
                .entries
                .sortedBy { it.key }
                .map { (month, monthSales) ->
                    MonthlyCoffeeStat(
                        year = year,
                        month = month,
                        totalKilograms = monthSales.sumOf { it.details.quantityKg },
                        totalCop = monthSales.fold(BigDecimal.ZERO) { acc, sale ->
                            acc.add(sale.details.totalValueCop)
                        },
                    )
                }

            val rawMaxKg = monthlyStats.maxOfOrNull { it.totalKilograms } ?: 0.0
            val rawMaxCop = monthlyStats.maxOfOrNull { it.totalCop.toDouble() } ?: 0.0

            CoffeeTypeChartData(
                coffeeType = type,
                year = year,
                monthlyStats = monthlyStats,
                kgAxisMax = calculateNiceMax(rawMaxKg, axisSteps),
                copAxisMax = calculateNiceMax(rawMaxCop, axisSteps),
                axisSteps = axisSteps,
            )
        }
    }

    fun chartsFromMonthlyStats(
        year: Int,
        statsByType: Map<CoffeeType, List<MonthlyCoffeeStat>>,
        axisSteps: Int = 5,
    ): List<CoffeeTypeChartData> = CoffeeType.entries.mapNotNull { type ->
        val stats = statsByType[type].orEmpty().sortedBy { it.month }
        if (stats.isEmpty()) return@mapNotNull null
        CoffeeTypeChartData(
            coffeeType = type,
            year = year,
            monthlyStats = stats,
            kgAxisMax = calculateNiceMax(stats.maxOf { it.totalKilograms }, axisSteps),
            copAxisMax = calculateNiceMax(stats.maxOf { it.totalCop.toDouble() }, axisSteps),
            axisSteps = axisSteps,
        )
    }

    fun monthLabelUppercase(year: Int, month: Int, abbreviated: Boolean = false): String {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val pattern = if (abbreviated) "MMM" else "MMMM"
        return SimpleDateFormat(pattern, spanishColombiaLocale)
            .format(calendar.time)
            .replace(".", "")
            .uppercase(spanishColombiaLocale)
    }

    /**
     * Garantiza [steps] divisiones exactas y alineadas entre ambos ejes Y
     * sin marcas decimales irregulares.
     */
    fun calculateNiceMax(rawMax: Double, steps: Int = 5): Double {
        if (!rawMax.isFinite() || rawMax <= 0.0) return steps.toDouble()
        val roughStep = rawMax / steps
        val magnitude = 10.0.pow(floor(log10(roughStep)))
        val normalized = roughStep / magnitude
        val niceFraction = when {
            normalized <= 1.0 -> 1.0
            normalized <= 2.0 -> 2.0
            normalized <= 2.5 -> 2.5
            normalized <= 3.0 -> 3.0
            normalized <= 5.0 -> 5.0
            else -> 10.0
        }
        return niceFraction * magnitude * steps
    }
}
