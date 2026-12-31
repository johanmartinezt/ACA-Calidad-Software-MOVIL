package com.aca.appmovil.data

import java.net.HttpURLConnection
import java.net.URL

interface ApiTransport {
    fun request(method: String, path: String, body: String? = null): String
}

class HttpApiTransport(
    private val baseUrl: String,
    private val tokenProvider: () -> String? = { null },
) : ApiTransport {
    override fun request(method: String, path: String, body: String?): String {
        val connection = URL(baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")
            tokenProvider()?.let { connection.setRequestProperty("Authorization", "Bearer $it") }
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(body) }
            }
            val statusCode = connection.responseCode
            val response = if (statusCode in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
            }
            if (statusCode !in 200..299) throw ApiException(statusCode, response)
            return response
        } finally {
            connection.disconnect()
        }
    }
}

class ApiException(val statusCode: Int, val responseBody: String) :
    Exception("La API respondió con HTTP $statusCode: ${responseBody.take(180)}")
