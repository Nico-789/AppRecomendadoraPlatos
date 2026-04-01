package com.example.app_platos.data.api

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonParseException
import com.example.app_platos.data.model.PlatoRecomendado
import android.util.Log
import java.lang.reflect.Type

class PlatoRecomendadoDeserializer : JsonDeserializer<PlatoRecomendado> {
    
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): PlatoRecomendado {
        val jsonObj = json.asJsonObject
        
        val id = jsonObj.get("id")?.asString ?: ""
        val nombre = jsonObj.get("nombre")?.asString ?: ""
        val descripcion = jsonObj.get("descripcion")?.asString ?: ""
        val preparacion = jsonObj.get("preparacion")?.asString ?: ""
        val precio = jsonObj.get("precio")?.asDouble ?: 0.0
        val imagen = jsonObj.get("imagen")?.asString
        val coincidencias = jsonObj.get("coincidencias")?.asInt ?: 0
        
        val ingredientesFaltantesJson = jsonObj.get("ingredientes_faltantes")
        val ingredientesFaltantes = if (ingredientesFaltantesJson != null && ingredientesFaltantesJson.isJsonArray) {
            ingredientesFaltantesJson.asJsonArray.map { it.asString }
        } else {
            emptyList()
        }
        
        Log.d("PlatoRecomendadoDeserializer", "Deserializando plato:")
        Log.d("PlatoRecomendadoDeserializer", "ID: $id")
        Log.d("PlatoRecomendadoDeserializer", "Nombre: $nombre")
        Log.d("PlatoRecomendadoDeserializer", "Descripción: $descripcion")
        Log.d("PlatoRecomendadoDeserializer", "Preparación: $preparacion")
        Log.d("PlatoRecomendadoDeserializer", "Precio: $precio")
        Log.d("PlatoRecomendadoDeserializer", "Imagen: $imagen")
        Log.d("PlatoRecomendadoDeserializer", "Coincidencias: $coincidencias")
        Log.d("PlatoRecomendadoDeserializer", "Ingredientes Faltantes: $ingredientesFaltantes")
        Log.d("PlatoRecomendadoDeserializer", "JSON Completo: $jsonObj")
        
        return PlatoRecomendado(
            id = id,
            nombre = nombre,
            descripcion = descripcion,
            preparacion = preparacion,
            precio = precio,
            imagen = imagen,
            coincidencias = coincidencias,
            ingredientesFaltantes = ingredientesFaltantes
        )
    }
}

