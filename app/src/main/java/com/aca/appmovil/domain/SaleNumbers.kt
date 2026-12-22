package com.aca.appmovil.domain

import java.math.BigDecimal

object SaleNumbers {
    private val decimalPattern = Regex("[0-9]+([.,][0-9]+)?")

    fun nonNegative(input: String): BigDecimal? = input.trim()
        .takeIf { decimalPattern.matches(it) }
        ?.replace(',', '.')
        ?.toBigDecimalOrNull()

    fun quantity(input: String): Double? = nonNegative(input)
        ?.toDouble()
        ?.takeIf { it.isFinite() && it >= 1.0 }

    fun value(input: String): BigDecimal? = nonNegative(input)?.takeIf { it >= BigDecimal.ONE }

    fun forInput(value: BigDecimal): String = value.stripTrailingZeros().toPlainString()
}
