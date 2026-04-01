package com.example.app_platos.data.model

data class Plato(
    val id: String,
    val nombre: String,
    val descripcion: String,
    val preparacion: String,
    val precio: Double,
    val ingredientes: List<String>
)