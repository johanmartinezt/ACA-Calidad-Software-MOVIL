package com.aca.appmovil.ui.production

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.aca.appmovil.data.DemoFarms
import com.aca.appmovil.domain.ProductionCalendar
import com.aca.appmovil.domain.model.CoffeeSale
import com.aca.appmovil.domain.model.CoffeeSaleDetails
import com.aca.appmovil.domain.model.CoffeeType
import com.aca.appmovil.ui.theme.GestCafeTheme
import java.math.BigDecimal

@Preview(name = "Producción · venta registrada", showBackground = true, showSystemUi = true)
@Composable
fun ProductionScreenPreview() {
    val farm = DemoFarms.all.first()
    val sale = CoffeeSale(
        id = 1,
        farmId = farm.id,
        details = CoffeeSaleDetails(
            soldOnDate = ProductionCalendar.currentDateKey(),
            quantityKg = 250.5,
            totalValueCop = BigDecimal("2480000"),
            coffeeType = CoffeeType.CAFE_VERDE,
        ),
    )
    GestCafeTheme {
        ProductionScreen(
            farms = DemoFarms.all,
            selectedFarm = farm,
            sales = listOf(sale),
            onFarmSelected = {},
            onSaveSale = { _, _ -> },
        )
    }
}

@Preview(name = "Producción · estado vacío", showBackground = true, showSystemUi = true)
@Composable
fun EmptyProductionScreenPreview() {
    GestCafeTheme {
        ProductionScreen(
            farms = DemoFarms.all,
            selectedFarm = DemoFarms.all.first(),
            sales = emptyList(),
            onFarmSelected = {},
            onSaveSale = { _, _ -> },
        )
    }
}
