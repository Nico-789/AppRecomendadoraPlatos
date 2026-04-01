package com.example.app_platos.data.model

import com.google.gson.annotations.SerializedName

/**
 * Respuesta del endpoint POST /registro
 * La API devuelve el usuario creado (sin token).
 */
data class RegisterResponse(
    @SerializedName("id") val id: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("nombre") val nombre: String?,
    @SerializedName("fecha_creacion") val fechaCreacion: String?
)

