package com.aca.appmovil.domain.model

import java.math.BigDecimal

data class PaymentRecord(
    val farm: String,
    val employee: String,
    val date: String,
    val amountCop: BigDecimal,
    val description: String,
)

data class PaymentPage(val records: List<PaymentRecord>, val totalPages: Int)
