package com.aca.appmovil.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object GuestCafePaletteCafePalette {
    val ForestGreen = Color(0xFF1A4D2E)
    val AccentGreen = Color(0xFF2E7D32)
    val Cream = Color(0xFFF4E3C0)
    val CoffeeBrown = Color(0xFF68432E)
    val PasillaBrown = Color(0xFF553A07)
    val DryCoffeeYellow = Color(0xFFEFF170)
    val SoftSageContainer = Color(0xFFDCEBE0)
    val WarmCreamContainer = Color(0xFFF2E2CA)
    val WarmTertiaryContainer = Color(0xFFF7ECD6)
    val WarmSurfaceLowest = Color(0xFFFFFFFF)
    val WarmSurfaceLow = Color(0xFFFAF8F3)
    val WarmSurfaceContainer = Color(0xFFF3EFE6)
    val WarmSurfaceHigh = Color(0xFFECE6D9)
    val WarmSurfaceHighest = Color(0xFFE4DCCB)
    val WarmSurfaceVariant = Color(0xFFEEE8DC)
    val WarmOutlineVariant = Color(0xFFD6CEC0)

    val Ink = Color(0xFF1B1B1B)
    val MutedText = Color(0xFF5E5E5E)
    val AppBackground = Color(0xFFF4F1EA)
    val Border = Color(0xFFD1D5DB)
    val Surface = Color.White
    val Danger = Color(0xFFB3261E)
}

private val GuestCafeColorScheme = lightColorScheme(
    primary = GuestCafePaletteCafePalette.ForestGreen,
    onPrimary = Color.White,
    primaryContainer = GuestCafePaletteCafePalette.SoftSageContainer,
    onPrimaryContainer = GuestCafePaletteCafePalette.ForestGreen,
    secondary = GuestCafePaletteCafePalette.CoffeeBrown,
    onSecondary = Color.White,
    secondaryContainer = GuestCafePaletteCafePalette.WarmCreamContainer,
    onSecondaryContainer = GuestCafePaletteCafePalette.CoffeeBrown,
    tertiary = GuestCafePaletteCafePalette.Cream,
    onTertiary = GuestCafePaletteCafePalette.ForestGreen,
    tertiaryContainer = GuestCafePaletteCafePalette.WarmTertiaryContainer,
    onTertiaryContainer = GuestCafePaletteCafePalette.PasillaBrown,
    background = GuestCafePaletteCafePalette.AppBackground,
    onBackground = GuestCafePaletteCafePalette.Ink,
    surface = GuestCafePaletteCafePalette.Surface,
    onSurface = GuestCafePaletteCafePalette.Ink,
    surfaceVariant = GuestCafePaletteCafePalette.WarmSurfaceVariant,
    onSurfaceVariant = GuestCafePaletteCafePalette.MutedText,
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = GuestCafePaletteCafePalette.WarmSurfaceLowest,
    surfaceContainerLow = GuestCafePaletteCafePalette.WarmSurfaceLow,
    surfaceContainer = GuestCafePaletteCafePalette.WarmSurfaceContainer,
    surfaceContainerHigh = GuestCafePaletteCafePalette.WarmSurfaceHigh,
    surfaceContainerHighest = GuestCafePaletteCafePalette.WarmSurfaceHighest,
    outline = GuestCafePaletteCafePalette.Border,
    outlineVariant = GuestCafePaletteCafePalette.WarmOutlineVariant,
    error = GuestCafePaletteCafePalette.Danger,
    onError = Color.White,
)

@Composable
fun GuestCafeThemeCafeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GuestCafeColorScheme,
        content = content,
    )
}

object GuestCafeChartColors {
    val ValueBarGreen = GuestCafePaletteCafePalette.AccentGreen
    val GreenCoffeeBadge = GuestCafePaletteCafePalette.AccentGreen
    val DryCoffeeBadge = GuestCafePaletteCafePalette.DryCoffeeYellow
    val DryCoffeeBadgeText = GuestCafePaletteCafePalette.Ink
    val PasillaBadge = GuestCafePaletteCafePalette.PasillaBrown
}