package com.example.app_platos.data.model

import com.google.gson.annotations.SerializedName

data class AuthResponse(
    // FastAPI suele devolver "access_token"; también soportamos "token" por si cambia
    @SerializedName("access_token") val accessToken: String?,
    @SerializedName("token") val token: String?,
    @SerializedName("token_type") val tokenType: String?,
    @SerializedName("mensaje") val mensaje: String?,
    @SerializedName("detail") val detail: String?,
    @SerializedName("usuario") val usuario: UsuarioResponse?
) {
    /** Devuelve el token sin importar cómo lo llame la API */
    fun getAuthToken(): String? = accessToken ?: token
}

data class UsuarioResponse(
    @SerializedName("id") val id: String?,
    @SerializedName("nombre") val nombre: String?,
    @SerializedName("email") val email: String?
)
