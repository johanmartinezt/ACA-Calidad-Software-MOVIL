package com.aca.appmovil.domain

import java.math.BigDecimal

object ArrobaPayment {
    fun amountCop(kilograms: Int, pricePerArrobaCop: Long): Long {
        require(kilograms > 0 && pricePerArrobaCop > 0)
        return BigDecimal.valueOf(pricePerArrobaCop)
            .multiply(BigDecimal.valueOf(kilograms.toLong()))
            .divide(BigDecimal("12.5"))
            .longValueExact()
    }

    fun description(kilograms: Int, pricePerArrobaCop: Long): String =
        "Recolectó $kilograms kilos. Arroba: $pricePerArrobaCop COP. Kilo: ${pricePerArrobaCop / 12.5} COP."
}
