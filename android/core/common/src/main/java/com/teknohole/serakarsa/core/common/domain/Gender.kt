package com.teknohole.serakarsa.core.common.domain

import java.util.Locale

enum class Gender(val value: String) {
    MALE("Male"),
    FEMALE("Female")
}

fun String.toGender(): Gender {
    return when (this.trim().lowercase(Locale.ROOT)) {
        "male" -> Gender.MALE
        "female" -> Gender.FEMALE
        else -> throw IllegalArgumentException("Invalid gender value: $this")
    }
}