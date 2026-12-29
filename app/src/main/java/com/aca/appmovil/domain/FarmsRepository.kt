package com.aca.appmovil.domain

import com.aca.appmovil.domain.model.AppSession
import com.aca.appmovil.domain.model.Farm
import com.aca.appmovil.domain.model.FarmDetails

interface FarmsRepository {
    suspend fun list(session: AppSession): List<Farm>
    suspend fun save(session: AppSession, farmId: Int?, details: FarmDetails)
}
