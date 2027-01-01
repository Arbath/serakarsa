package com.teknohole.serakarsa.core.common.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class GenderTest {

    @Test
    fun toGender_parsesCaseInsensitively() {
        assertEquals(Gender.MALE, "Male".toGender())
        assertEquals(Gender.MALE, "male".toGender())
        assertEquals(Gender.MALE, "MALE".toGender())
        assertEquals(Gender.FEMALE, "Female".toGender())
        assertEquals(Gender.FEMALE, "female".toGender())
        assertEquals(Gender.FEMALE, "FEMALE".toGender())
    }

    @Test(expected = IllegalArgumentException::class)
    fun toGender_throwsOnInvalidValue() {
        "unknown".toGender()
    }
}
