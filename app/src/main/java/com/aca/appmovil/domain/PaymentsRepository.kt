package com.aca.appmovil.domain

import com.aca.appmovil.domain.model.PaymentPage

interface PaymentsRepository {
    suspend fun history(farmId: Int, page: Int): PaymentPage
}
