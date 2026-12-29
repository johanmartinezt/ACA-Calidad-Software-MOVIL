package com.aca.appmovil.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ProductionCalendarTest {
    @Test
    fun clipsCalendarWeeksToTheSelectedMonth() {
        val weeks = ProductionCalendar.weeksOfMonth(2026, 2)

        assertEquals(1, weeks.first().firstDayOfMonth)
        assertEquals(1, weeks.first().lastDayOfMonth)
        assertEquals(28, weeks.last().lastDayOfMonth)
        assertEquals(3, ProductionCalendar.weeksElapsedInMonth(2026, 2, 10).size)
    }
}
