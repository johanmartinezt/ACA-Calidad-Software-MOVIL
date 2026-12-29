package com.aca.appmovil.data

import com.aca.appmovil.BuildConfig
import com.aca.appmovil.domain.PaymentsRepository
import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.domain.model.PaymentPage

object PaymentsRepositoryFactory {
    fun create(session: AppSession): PaymentsRepository {
        val api = CoffeePaymentsApi(HttpApiTransport(BuildConfig.GESTCAFE_API_URL) { session.token })
        return object : PaymentsRepository {
            override suspend fun history(farmId: Int, page: Int): PaymentPage = api.history(farmId, page)
        }
    }
}
