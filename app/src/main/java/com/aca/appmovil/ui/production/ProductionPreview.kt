package com.aca.appmovil.ui.production

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.aca.appmovil.domain.ProductionCalendar
import com.aca.appmovil.domain.model.CoffeeSale
import com.aca.appmovil.ui.theme.GestCafeTheme
import java.math.BigDecimal

@Preview(name = "Producción · venta registrada", showBackground = true, showSystemUi = true)
@Composable
fun ProductionScreenPreview() {
    val (year, month, _) = ProductionCalendar.currentYearMonthAndDay()
    val weeks = ProductionCalendar.weeksElapsedInCurrentMonth()
    val sampleSale = CoffeeSale(
        id = 1,
        buyerName = "Cooperativa Cafetera",
        soldOnDate = ProductionCalendar.currentDateKey(),
        year = year,
        month = month,
        kilogramsByWeek = weeks.take(2).associate { it.number to (125.5 + it.number) },
        totalReceivedCop = BigDecimal("2480000"),
    )

    GestCafeTheme {
        ProductionScreen(
            sales = listOf(sampleSale),
            onAddSale = { _, _, _, _, _, _ -> },
        )
    }
}

@Preview(name = "Producción · estado vacío", showBackground = true, showSystemUi = true)
@Composable
fun EmptyProductionScreenPreview() {
    GestCafeTheme {
        ProductionScreen(
            sales = emptyList(),
            onAddSale = { _, _, _, _, _, _ -> },
        )
    }
}
