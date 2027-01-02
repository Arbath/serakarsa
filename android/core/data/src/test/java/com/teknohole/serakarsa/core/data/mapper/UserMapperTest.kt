package com.teknohole.serakarsa.core.data.mapper

import com.teknohole.serakarsa.core.common.domain.Gender
import com.teknohole.serakarsa.core.domain.model.UpdateProfileRequest
import java.util.Date
import org.junit.Assert.assertEquals
import org.junit.Test

class UserMapperTest {

    private fun request(gender: Gender): UpdateProfileRequest {
        return UpdateProfileRequest(
            firstName = "Farhan",
            lastName = "Pratama",
            gender = gender,
            birthday = Date(0),
            email = "farhan@teknohole.id",
            phoneNumber = "+628123456789",
            address = "Bandung"
        )
    }

    @Test
    fun updateProfileRequest_genderMale_mapsToCapitalizedValue() {
        val dto = request(Gender.MALE).toDto()

        assertEquals("Male", dto.gender)
    }

    @Test
    fun updateProfileRequest_genderFemale_mapsToCapitalizedValue() {
        val dto = request(Gender.FEMALE).toDto()

        assertEquals("Female", dto.gender)
    }

    @Test
    fun updateProfileRequest_birthday_mapsToIsoString() {
        val dto = request(Gender.MALE).toDto()

        assertEquals("1970-01-01T00:00:00Z", dto.birthday)
    }
}
