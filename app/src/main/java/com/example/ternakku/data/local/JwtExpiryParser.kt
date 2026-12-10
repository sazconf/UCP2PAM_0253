// [JWT-HELPER] Decodes the JWT payload (Base64URL) locally to read the "exp" expiration timestamp.
// KEYWORDS: jwt, expiry, base64, token, security
package com.example.ternakku.data.local

import com.google.gson.JsonParser
import java.nio.charset.StandardCharsets

object JwtExpiryParser {
    private const val BASE64_URL_ALPHABET =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"

    /**
     * Extracts the `exp` claim from a standard JWT and returns expiration time in epoch millis,
     * or null if the token is malformed or has no `exp` claim.
     */
    fun extractExpirationMillis(jwt: String): Long? {
        val parts = jwt.split(".")
        if (parts.size < 2) return null
        return try {
            val payloadBytes = decodeBase64Url(parts[1]) ?: return null
            val payloadJson = String(payloadBytes, StandardCharsets.UTF_8)
            val jsonObj = JsonParser.parseString(payloadJson).asJsonObject
            if (!jsonObj.has("exp")) return null
            val expSeconds = jsonObj.get("exp").asLong
            expSeconds * 1000L
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeBase64Url(input: String): ByteArray? {
        val clean = input.trim().trimEnd('=')
        if (clean.isEmpty()) return null
        val lookup = IntArray(128) { -1 }
        BASE64_URL_ALPHABET.forEachIndexed { index, c -> lookup[c.code] = index }

        val out = ByteArray((clean.length * 3) / 4)
        var outIndex = 0
        var buffer = 0
        var bitsCollected = 0

        for (ch in clean) {
            val code = ch.code
            if (code >= 128 || lookup[code] == -1) return null
            buffer = (buffer shl 6) or lookup[code]
            bitsCollected += 6
            if (bitsCollected >= 8) {
                bitsCollected -= 8
                if (outIndex < out.size) {
                    out[outIndex++] = ((buffer shr bitsCollected) and 0xFF).toByte()
                }
            }
        }
        return out.copyOf(outIndex)
    }
}
