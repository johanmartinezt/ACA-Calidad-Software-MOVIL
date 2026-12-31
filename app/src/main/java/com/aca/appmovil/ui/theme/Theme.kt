package com.aca.appmovil.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object GestCafePalette {
    val ForestGreen = Color(0xFF1A4D2E)
    val ForestGreenSoft = Color(0xFF2B6B44)
    val AccentGreen = Color(0xFF2E7D32)
    val Cream = Color(0xFFF4E3C0)
    val SoftBeige = Color(0xFFE0D2B8)
    val CoffeeBrown = Color(0xFF68432E)
    val PasillaBrown = Color(0xFF553A07)
    val PaymentCardGreen = Color(0xFFC4F4BE)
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
    val BodyText = Color(0xFF3F3F3F)
    val MutedText = Color(0xFF5E5E5E)
    val AppBackground = Color(0xFFF4F1EA)
    val Border = Color(0xFFD1D5DB)
    val Surface = Color.White
    val Danger = Color(0xFFB3261E)
}

private val GestCafeColorScheme = lightColorScheme(
    primary = GestCafePalette.ForestGreen,
    onPrimary = Color.White,
    primaryContainer = GestCafePalette.SoftSageContainer,
    onPrimaryContainer = GestCafePalette.ForestGreen,
    secondary = GestCafePalette.CoffeeBrown,
    onSecondary = Color.White,
    secondaryContainer = GestCafePalette.WarmCreamContainer,
    onSecondaryContainer = GestCafePalette.CoffeeBrown,
    tertiary = GestCafePalette.Cream,
    onTertiary = GestCafePalette.ForestGreen,
    tertiaryContainer = GestCafePalette.WarmTertiaryContainer,
    onTertiaryContainer = GestCafePalette.PasillaBrown,
    background = GestCafePalette.AppBackground,
    onBackground = GestCafePalette.Ink,
    surface = GestCafePalette.Surface,
    onSurface = GestCafePalette.Ink,
    surfaceVariant = GestCafePalette.WarmSurfaceVariant,
    onSurfaceVariant = GestCafePalette.MutedText,
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = GestCafePalette.WarmSurfaceLowest,
    surfaceContainerLow = GestCafePalette.WarmSurfaceLow,
    surfaceContainer = GestCafePalette.WarmSurfaceContainer,
    surfaceContainerHigh = GestCafePalette.WarmSurfaceHigh,
    surfaceContainerHighest = GestCafePalette.WarmSurfaceHighest,
    outline = GestCafePalette.Border,
    outlineVariant = GestCafePalette.WarmOutlineVariant,
    error = GestCafePalette.Danger,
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
    val ValueBarGreen = GestCafePalette.AccentGreen
    val GreenCoffeeBadge = GestCafePalette.AccentGreen
    val DryCoffeeBadge = GestCafePalette.DryCoffeeYellow
    val DryCoffeeBadgeText = GestCafePalette.Ink
    val PasillaBadge = GestCafePalette.PasillaBrown
}