package com.example.ternakku.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException
import java.net.SocketTimeoutException

class ApiErrorParserTest {

    @Test
    fun `parseErrorBody extracts express-validator errors array`() {
        val json = """
            {
              "success": false,
              "errors": [
                { "msg": "Username minimal 3 karakter", "path": "username" },
                { "msg": "Password minimal 8 karakter", "path": "password" }
              ]
            }
        """.trimIndent()

        val result = ApiErrorParser.parseErrorBody(json, 400)

        assertEquals("Username minimal 3 karakter\nPassword minimal 8 karakter", result)
    }

    @Test
    fun `parseErrorBody extracts message field`() {
        val json = """{ "success": false, "message": "Hewan tidak ditemukan" }"""

        val result = ApiErrorParser.parseErrorBody(json, 404)

        assertEquals("Hewan tidak ditemukan", result)
    }

    @Test
    fun `parseErrorBody falls back to descriptive message when body is malformed`() {
        val result403 = ApiErrorParser.parseErrorBody("not-json", 403)
        val result503 = ApiErrorParser.parseErrorBody(null, 503)

        assertTrue(result403.contains("kadaluarsa"))
        assertTrue(result503.contains("tidak tersedia"))
    }

    @Test
    fun `parseThrowable maps network exceptions to Indonesian messages`() {
        val connectMsg = ApiErrorParser.parseThrowable(ConnectException("Connection refused"))
        val timeoutMsg = ApiErrorParser.parseThrowable(SocketTimeoutException("timeout"))

        assertTrue(connectMsg.contains("port 3000"))
        assertTrue(timeoutMsg.contains("batas waktu"))
    }
}
