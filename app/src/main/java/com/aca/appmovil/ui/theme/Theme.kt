package com.aca.appmovil.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GestCafeColorScheme = lightColorScheme(
    primary = Color(0xFF174F35),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE1F0E6),
    onPrimaryContainer = Color(0xFF123E2B),
    secondary = Color(0xFF68432E),
    onSecondary = Color.White,
    tertiary = Color(0xFFE8D6A8),
    background = Color(0xFFF6F8F4),
    onBackground = Color(0xFF1E2A22),
    surface = Color.White,
    surfaceVariant = Color(0xFFEEF3ED),
    onSurface = Color(0xFF1E2A22),
    onSurfaceVariant = Color(0xFF5F6B62),
    outline = Color(0xFFBBC6BC),
    outlineVariant = Color(0xFFDDE5DC),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFFFE9E6),
)

private val GestCafeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun GestCafeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GestCafeColorScheme,
        shapes = GestCafeShapes,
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
