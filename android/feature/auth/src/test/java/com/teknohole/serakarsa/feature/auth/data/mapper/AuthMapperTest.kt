package com.teknohole.serakarsa.feature.auth.data.mapper

import com.teknohole.serakarsa.core.common.domain.Gender
import com.teknohole.serakarsa.feature.auth.domain.model.RegisterParam
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthMapperTest {
    @Test
    fun registrationUsesLowercaseGenderValues() {
        val registration = RegisterParam(
            firstName = "Ari",
            lastName = "Putra",
            gender = Gender.MALE,
            birthday = "2000-01-01",
            email = "ari@example.com",
            password = "test-password",
            verifyPassword = "test-password",
            address = "Bandung"
        )

        assertEquals("male", registration.toRegisterRequestDto().gender)
        assertEquals("female", registration.copy(gender = Gender.FEMALE).toRegisterRequestDto().gender)
    }
}
