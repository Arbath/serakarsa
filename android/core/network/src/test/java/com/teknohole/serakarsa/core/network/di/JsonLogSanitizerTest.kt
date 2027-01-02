package com.teknohole.serakarsa.core.network.di

import org.junit.Assert.assertEquals
import org.junit.Test

class JsonLogSanitizerTest {
    @Test
    fun hidesCredentialsButKeepsApplicationData() {
        val input = """{"password":"secret","data":[{"access_token":"token","email":"me","feature":["telemetry","relay"]}]}"""
        val expected = """{"password":"***","data":[{"access_token":"***","email":"me","feature":["telemetry","relay"]}]}"""
        assertEquals(expected, sanitizeJson(input))
    }
    @Test
    fun preservesLongMessagesAndMasksNestedSecrets() {
        val message = "a".repeat(70001) + "\uD83C\uDF31"
        val clean = sanitizeJson("""{"message":"$message","args":{"otp":"123","refreshToken":"key"}}""")
        assertEquals("""{"message":"$message","args":{"otp":"***","refreshToken":"***"}}""", logParts(clean).joinToString(""))
    }
}
