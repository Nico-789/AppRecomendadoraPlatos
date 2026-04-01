package com.example.app_platos.data.dto


import com.google.gson.annotations.SerializedName

data class RecomendacionRequest(
    @SerializedName("ingredientes") val ingredientes: List<String>
)