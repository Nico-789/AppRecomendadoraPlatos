package com.example.app_platos.data.model

data class PlatoSimple(
    val id: String,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val ingredientes: List<String>
)
