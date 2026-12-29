package com.aca.appmovil.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.InetAddress
import java.net.ServerSocket

class ApiTransportTest {
    @Test
    fun sendsBearerTokenWithFarmRequest() {
        var receivedToken: String? = null
        ServerSocket(0, 1, InetAddress.getByName("127.0.0.1")).use { server ->
            val responder = Thread {
                server.accept().use { socket ->
                    val reader = socket.getInputStream().bufferedReader()
                    val requestLine = reader.readLine()
                    assertEquals("GET /api/fincas/123 HTTP/1.1", requestLine)
                    while (true) {
                        val header = reader.readLine()
                        if (header.isNullOrEmpty()) break
                        if (header.startsWith("Authorization:", ignoreCase = true)) {
                            receivedToken = header.substringAfter(':').trim()
                        }
                    }
                    val response = """{"data":[]}"""
                    socket.getOutputStream().write(
                        ("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\n" +
                            "Content-Length: ${response.toByteArray().size}\r\nConnection: close\r\n\r\n" +
                            response).toByteArray()
                    )
                }
            }
            responder.start()
            val transport = HttpApiTransport("http://127.0.0.1:${server.localPort}") {
                "test-token"
            }

            assertEquals("""{"data":[]}""", transport.request("GET", "/api/fincas/123"))
            responder.join(2_000)
            assertEquals("Bearer test-token", receivedToken)
        }
    }
}
