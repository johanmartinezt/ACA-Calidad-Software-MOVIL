package com.aca.appmovil.ui.payroll

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.aca.appmovil.domain.model.WorkDay
import com.aca.appmovil.domain.model.Worker
import com.aca.appmovil.ui.theme.GestCafeTheme

/** Sample data shown only in Android Studio's Compose Preview. */
@Preview(
    name = "Nómina semanal",
    showBackground = true,
    showSystemUi = true,
)
@Composable
fun WeeklyPayrollScreenPreview() {
    val sampleWorkers = listOf(
        Worker(
            id = 1,
            name = "María Gómez",
            farmName = "Finca El Porvenir",
            kilogramsByDay = mapOf(
                WorkDay.MONDAY to 12.5,
                WorkDay.WEDNESDAY to 9.0,
                WorkDay.SATURDAY to 8.5,
                WorkDay.SUNDAY to 6.0,
            ),
        ),
        Worker(
            id = 2,
            name = "Carlos Rivera",
            farmName = "Finca El Porvenir",
            kilogramsByDay = mapOf(
                WorkDay.TUESDAY to 10.0,
                WorkDay.FRIDAY to 11.5,
            ),
        ),
        Worker(
            id = 3,
            name = "Ana López",
            farmName = "Finca La Esperanza",
            kilogramsByDay = mapOf(WorkDay.THURSDAY to 7.5),
        ),
    )

    GestCafeTheme {
        WeeklyPayrollScreen(
            workers = sampleWorkers,
            copPerPoundByFarm = mapOf(
                "Finca El Porvenir" to "1250",
                "Finca La Esperanza" to "1325",
            ),
            onAddWorker = { _, _ -> },
            onRateChange = { _, _ -> },
            onRecordKilograms = { _, _, _ -> },
        )
    }
}
