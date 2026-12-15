package com.aca.appmovil.domain

import com.aca.appmovil.domain.model.ProductionWeek
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Construye semanas calendario de lunes a domingo y las recorta al mes. */
object ProductionCalendar {
    fun currentYearMonthAndDay(): Triple<Int, Int, Int> {
        val calendar = Calendar.getInstance()
        return Triple(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun currentDateKey(): String {
        val (year, month, day) = currentYearMonthAndDay()
        return String.format(Locale.ROOT, "%04d-%02d-%02d", year, month, day)
    }

    fun displayDate(dateKey: String): String {
        val parts = dateKey.split('-')
        require(parts.size == 3) { "La fecha debe tener el formato AAAA-MM-DD." }
        return "${parts[2]}/${parts[1]}/${parts[0]}"
    }

    fun weeksOfMonth(year: Int, month: Int): List<ProductionWeek> {
        val firstDay = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val daysInMonth = firstDay.getActualMaximum(Calendar.DAY_OF_MONTH)
        val mondayBasedOffset = (firstDay.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val weekCount = (mondayBasedOffset + daysInMonth + 6) / 7

        return (1..weekCount).map { weekNumber ->
            val firstDayInCalendarWeek = 1 - mondayBasedOffset + (weekNumber - 1) * 7
            ProductionWeek(
                number = weekNumber,
                firstDayOfMonth = firstDayInCalendarWeek.coerceAtLeast(1),
                lastDayOfMonth = (firstDayInCalendarWeek + 6).coerceAtMost(daysInMonth),
            )
        }
    }

    fun weeksElapsedInCurrentMonth(): List<ProductionWeek> {
        val (year, month, day) = currentYearMonthAndDay()
        return weeksElapsedInMonth(year, month, day)
    }

    fun weeksElapsedInMonth(year: Int, month: Int, day: Int): List<ProductionWeek> {
        val weeks = weeksOfMonth(year, month)
        val currentWeekNumber = weeks.firstOrNull { week ->
            day in week.firstDayOfMonth..week.lastDayOfMonth
        }?.number ?: weeks.size
        return weeks.take(currentWeekNumber)
    }

    fun monthLabel(year: Int, month: Int): String {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val locale = Locale.forLanguageTag("es-CO")
        val label = SimpleDateFormat("MMMM yyyy", locale).format(calendar.time)
        return label.replaceFirstChar { character -> character.titlecase(locale) }
    }

}
