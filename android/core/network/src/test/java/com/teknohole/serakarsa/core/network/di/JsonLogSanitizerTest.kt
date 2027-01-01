package com.teknohole.serakarsa.core.network.di

import org.junit.Assert.assertEquals
import org.junit.Test

class JsonLogSanitizerTest {
    @Test
    fun hidesCredentialsAndPersonalDataButKeepsFeatureNames() {
        val input = """{"password":"secret","data":[{"access_token":"token","email":"me","feature":["telemetry","relay"]}]}"""
        val expected = """{"password":"***","data":[{"access_token":"***","email":"***","feature":["telemetry","relay"]}]}"""
        assertEquals(expected, sanitizeJson(input))
    }
}
