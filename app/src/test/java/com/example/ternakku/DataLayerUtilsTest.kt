package com.example.ternakku

import com.example.ternakku.data.local.JwtExpiryParser
import com.example.ternakku.data.remote.ApiErrorParser
import com.example.ternakku.ui.common.Formatters
import java.net.ConnectException
import java.net.SocketTimeoutException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DataLayerUtilsTest {

    @Test
    fun formatters_formatRupiahAndDatesCorrectly() {
        assertEquals("Rp 18.500.000", Formatters.formatRupiah(18_500_000))
        assertEquals("Rp 500", Formatters.formatRupiah(500))
        assertEquals("12 Mei 2024", Formatters.formatBirthDateDisplay("2024-05-12"))
        assertEquals("Belum diisi", Formatters.formatBirthDateDisplay(null))

        val millis = Formatters.isoDateToEpochMillis("2024-05-12")
        assertEquals("2024-05-12", Formatters.epochMillisToIsoDate(millis!!))
    }

    @Test
    fun jwtExpiryParser_extractsExpClaimInMillis() {
        // Payload: {"id":"1","exp":1893456000} -> base64url: eyJpZCI6IjEiLCJleHAiOjE4OTM0NTYwMDB9
        val fakeJwt = "eyJhbGciOiJIUzI1NiJ9.eyJpZCI6IjEiLCJleHAiOjE4OTM0NTYwMDB9.signature"
        assertEquals(1893456000_000L, JwtExpiryParser.extractExpirationMillis(fakeJwt))
        assertNull(JwtExpiryParser.extractExpirationMillis("not-a-jwt"))
    }

    @Test
    fun apiErrorParser_parsesMessageAndValidationErrorsAndAuthStatus() {
        val expressValidationBody = """
            {
              "success": false,
              "errors": [
                {"msg": "Username minimal 3 karakter", "path": "username"},
                {"msg": "Format email salah", "path": "email"}
              ]
            }
        """.trimIndent()

        val valError = ApiErrorParser.parseErrorBody(expressValidationBody, 400, isAuthEndpoint = true)
        assertEquals("Username minimal 3 karakter", valError.fieldErrors["username"])
        assertEquals("Format email salah", valError.fieldErrors["email"])
        assertFalse(valError.isUnauthorized)

        val loginFail = ApiErrorParser.parseErrorBody(
            """{"message":"Password salah"}""",
            401,
            isAuthEndpoint = true
        )
        assertEquals("Password salah", loginFail.message)
        assertFalse(loginFail.isUnauthorized)

        val expiredToken = ApiErrorParser.parseErrorBody(
            """{"message":"Token tidak valid atau kadaluarsa"}""",
            403,
            isAuthEndpoint = false
        )
        assertTrue(expiredToken.isUnauthorized)
        assertEquals("Token tidak valid atau kadaluarsa", expiredToken.message)

        val timeoutErr = ApiErrorParser.parseThrowable(SocketTimeoutException("timeout"))
        assertTrue(timeoutErr.isNetworkError)

        val connectErr = ApiErrorParser.parseThrowable(ConnectException("refused"))
        assertTrue(connectErr.isNetworkError)
    }
}
