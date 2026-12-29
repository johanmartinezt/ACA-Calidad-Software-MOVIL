package com.aca.appmovil.data

import com.aca.appmovil.BuildConfig
import com.aca.appmovil.domain.FarmsRepository
import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.domain.model.Farm
import com.aca.appmovil.domain.model.FarmDetails

object FarmsRepositoryFactory {
    fun create(session: AppSession): FarmsRepository {
        val api = CoffeeFarmsApi(HttpApiTransport(BuildConfig.GESTCAFE_API_URL) { session.token })
        return object : FarmsRepository {
            override suspend fun list(session: AppSession): List<Farm> = api.list(session)
            override suspend fun save(session: AppSession, farmId: Int?, details: FarmDetails) {
                api.save(session, farmId, details)
            }
        }
    }
}
