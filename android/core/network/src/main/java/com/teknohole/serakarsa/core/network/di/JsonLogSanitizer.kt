package com.teknohole.serakarsa.core.network.di

import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.google.gson.JsonPrimitive

private val visibleFields = setOf(
    "success", "status", "code", "feature", "model", "relay", "duration",
    "repeat", "time", "is_enable", "temperature", "humidity", "soil_moisture",
    "light_lux", "field", "type", "platform", "created_at", "updated_at"
)

internal fun sanitizeJson(text: String): String =
    sanitize(JsonParser.parseString(text), "").toString()

private fun sanitize(value: JsonElement, field: String): JsonElement {
    when {
        value.isJsonObject -> value.asJsonObject.entrySet().forEach { entry ->
            entry.setValue(sanitize(entry.value, entry.key))
        }
        value.isJsonArray -> value.asJsonArray.forEachIndexed { index, element ->
            value.asJsonArray.set(index, sanitize(element, field))
        }
        !value.isJsonNull && field !in visibleFields -> return JsonPrimitive("***")
    }
    return value
}
