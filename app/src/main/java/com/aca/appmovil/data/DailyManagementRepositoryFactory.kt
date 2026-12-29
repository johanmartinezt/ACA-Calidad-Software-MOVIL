package com.aca.appmovil.data

import com.aca.appmovil.BuildConfig
import com.aca.appmovil.domain.DailyManagementRepository
import com.aca.appmovil.domain.model.AppSession

object DailyManagementRepositoryFactory {
    fun create(session: AppSession): DailyManagementRepository = CoffeeDailyManagementApi(
        HttpApiTransport(BuildConfig.GESTCAFE_API_URL) { session.token }
    )
}
