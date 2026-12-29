package com.aca.appmovil.data

import com.aca.appmovil.BuildConfig
import com.aca.appmovil.domain.SalesRepository
import com.aca.appmovil.domain.model.AppSession

object SalesRepositoryFactory {
    fun create(session: AppSession): SalesRepository {
        require(BuildConfig.GESTCAFE_API_URL.isNotBlank())
        return RemoteSalesRepository(
            farms = session.farms,
            api = CoffeeSalesApi(HttpApiTransport(BuildConfig.GESTCAFE_API_URL) { session.token }),
        )
    }
}
