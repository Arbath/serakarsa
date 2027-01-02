package com.teknohole.serakarsa.core.network.di

import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.google.gson.JsonPrimitive

private val credential = Regex(
    "password|passwd|secret|otp|token|authorization|cookie|apikey|credential|verificationcode|privatekey|pin$",
    RegexOption.IGNORE_CASE
)

internal fun sensitive(name: String) = credential.containsMatchIn(name.filter(Char::isLetterOrDigit))

internal fun sanitizeJson(text: String): String {
    val parsed = JsonParser.parseString(text)
    require(parsed.isJsonObject || parsed.isJsonArray)
    return sanitize(parsed).toString()
}

private fun sanitize(value: JsonElement): JsonElement {
    when {
        value.isJsonObject -> {
            val obj = value.asJsonObject
            val field = obj.get("field")?.takeIf { it.isJsonPrimitive }?.asString
            obj.entrySet().forEach { entry ->
                val hide = sensitive(entry.key) ||
                    (entry.key in listOf("received", "value") && field != null && sensitive(field))
                entry.setValue(if (hide) JsonPrimitive("***") else sanitize(entry.value))
            }
        }
        value.isJsonArray -> value.asJsonArray.forEachIndexed { i, item ->
            value.asJsonArray.set(i, sanitize(item))
        }
        value.isJsonPrimitive && value.asJsonPrimitive.isString -> {
            val raw = value.asString.trim()
            if ((raw.startsWith("{") && raw.endsWith("}")) ||
                (raw.startsWith("[") && raw.endsWith("]"))
            ) {
                val nested = runCatching { sanitizeJson(raw) }
                return JsonPrimitive(nested.getOrElse { if (sensitive(raw)) "***" else value.asString })
            }
            if (raw.startsWith("Bearer ", true)) return JsonPrimitive("***")
        }
    }
    return value
}
