package com.aca.appmovil.data

import com.google.gson.JsonParser
import com.aca.appmovil.domain.model.PaymentPage
import com.aca.appmovil.domain.model.PaymentRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CoffeePaymentsApi(private val transport: ApiTransport) {
    suspend fun history(farmId: Int, page: Int): PaymentPage = withContext(Dispatchers.IO) {
        require(farmId > 0 && page > 0)
        val response = JsonParser.parseString(
            transport.request("GET", "/api/pagos/$farmId?pagina=$page")
        ).asJsonObject
        val records = response.getAsJsonArray("data").map { item ->
            val payment = item.asJsonObject
            PaymentRecord(
                farm = payment.get("finca").asString,
                employee = payment.get("empleado").asString,
                date = payment.get("fecha").asString.take(10),
                amountCop = payment.get("valor").asBigDecimal,
                description = payment.get("observacion")?.takeUnless { it.isJsonNull }?.asString.orEmpty(),
            )
        }
        PaymentPage(records, response.get("totalPaginas").asInt)
    }
}
