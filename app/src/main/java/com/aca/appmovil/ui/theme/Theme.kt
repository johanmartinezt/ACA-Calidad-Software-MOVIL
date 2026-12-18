package com.aca.appmovil.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GestCafeColorScheme = lightColorScheme(
    primary = Color(0xFF174F35),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE2EDE5),
    onPrimaryContainer = Color(0xFF123E2B),
    secondary = Color(0xFF68432E),
    onSecondary = Color.White,
    tertiary = Color(0xFFE8D6A8),
    background = Color(0xFFF5F4EC),
    onBackground = Color(0xFF1E2A22),
    surface = Color.White,
    onSurface = Color(0xFF1E2A22),
    onSurfaceVariant = Color(0xFF5F6B62),
    outline = Color(0xFFBBC6BC),
    error = Color(0xFFB3261E),
    onError = Color.White,
)

@Composable
fun GestCafeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GestCafeColorScheme,
        content = content,
    )
}
object GestCafeChartColors {
    val ValueBarGreen = Color(0xFF2E7D32)
    val GreenCoffeeBadge = Color(0xFF2E7D32)
    val DryCoffeeBadge = Color(0xFFF2E65D)
    val DryCoffeeBadgeText = Color(0xFF1E2A22)
    val PasillaBadge = Color(0xFF68432E)
}