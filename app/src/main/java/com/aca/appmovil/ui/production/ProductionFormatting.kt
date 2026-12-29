package com.aca.appmovil.ui.production

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val colombianLocale = Locale.forLanguageTag("es-CO")

internal fun formatKilograms(value: Double): String = NumberFormat.getNumberInstance(colombianLocale)
    .apply { maximumFractionDigits = 2 }
    .format(value)

internal fun formatCop(value: BigDecimal): String = NumberFormat.getNumberInstance(colombianLocale)
    .apply { maximumFractionDigits = 2 }
    .format(value)
