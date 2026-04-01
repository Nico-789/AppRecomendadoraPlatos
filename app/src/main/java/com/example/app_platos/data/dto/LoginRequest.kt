package com.example.app_platos.data.dto

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("contrasena") val contrasena: String
)
