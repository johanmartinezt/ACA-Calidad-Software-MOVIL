package com.aca.appmovil.data

import com.aca.appmovil.domain.model.Farm
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertThrows
import org.junit.Test

class RemoteSalesRepositoryTest {
    @Test
    fun rejectsAnUnconfiguredFarmBeforeSendingARequest() {
        val transport = object : ApiTransport {
            override fun request(method: String, path: String, body: String?): String {
                error("No debe enviarse ninguna solicitud")
            }
        }
        val repository = RemoteSalesRepository(listOf(Farm(7, "Finca de pruebas")), CoffeeSalesApi(transport))

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.salesForFarm(8) }
        }
    }
}
