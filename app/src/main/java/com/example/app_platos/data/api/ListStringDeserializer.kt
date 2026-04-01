package com.example.app_platos.data.api

import com.google.gson.Gson
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonParseException
import java.lang.reflect.Type

class ListStringDeserializer : JsonDeserializer<List<String>> {
    @Throws(JsonParseException::class)
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): List<String> {
        return when {
            json.isJsonArray -> {
                json.asJsonArray.map { element ->
                    if (element.isJsonPrimitive) {
                        element.asString
                    } else {
                        element.toString()
                    }
                }
            }
            json.isJsonPrimitive -> listOf(json.asString)
            else -> emptyList()
        }
    }
}

