package com.example.app_platos.data.model

import com.google.gson.annotations.SerializedName

data class Receta(
    @SerializedName("id") val id: String?,
    @SerializedName("nombre") val nombre: String?,
    @SerializedName("ingredientes") val ingredientes: List<RecetaIngrediente>?,
    @SerializedName("pasos") val pasos: List<String>?,
    @SerializedName("tiempo_preparacion") val tiempoPreparacion: String?
)

