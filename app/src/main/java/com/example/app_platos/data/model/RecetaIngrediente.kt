package com.example.app_platos.data.model

import com.google.gson.annotations.SerializedName

data class RecetaIngrediente(
    @SerializedName("nombre") val nombre: String?,
    @SerializedName("cantidad") val cantidad: String?
)

