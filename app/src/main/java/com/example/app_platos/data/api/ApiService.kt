package com.example.app_platos.data.api

import com.example.app_platos.data.dto.LoginRequest
import com.example.app_platos.data.dto.RecomendacionRequest
import com.example.app_platos.data.dto.RegisterRequest
import com.example.app_platos.data.model.Plato
import com.example.app_platos.data.model.PlatoSimple
import com.example.app_platos.data.model.Receta
import com.example.app_platos.data.model.RecetaIngrediente
import com.example.app_platos.data.model.RegisterResponse
import com.example.app_platos.data.model.Ingrediente

import retrofit2.http.*

interface ApiService {

    // ── Autenticación ──────────────────────────────────────────
    @POST("usuarios")
    suspend fun registro(@Body request: RegisterRequest): RegisterResponse

    // El servidor devuelve el usuario (id, email, nombre, fecha_creacion) — sin token JWT
    @POST("login")
    suspend fun login(@Body request: LoginRequest): RegisterResponse

    // ── Ingredientes y Platos ──────────────────────────────────
    @GET("ingredientes")
    suspend fun obtenerIngredientes(): List<String>

    @GET("platos")
    suspend fun listarPlatos(): List<PlatoSimple>

    @GET("plato/{plato_id}")
    suspend fun obtenerPlato(
        @Path("plato_id") id: String
    ): Plato

    // ── Recomendaciones ────────────────────────────────────────
    // Recibe uno o más ingredientes por query y devuelve una lista de recetas completas
    @GET("recetas")
    suspend fun obtenerRecetasPorIngredientes(
        @Query("ingredientes") ingredientes: List<String>
    ): List<Receta>

    // Si aún usas estos endpoints en otro flujo, los dejamos definidos,
    // pero para la pantalla actual usaremos solo obtenerRecetasPorIngredientes.
    @POST("recomendar-platos")
    suspend fun recomendarPlatos(
        @Body request: RecomendacionRequest
    ): List<Receta>

    @POST("recomendar")
    suspend fun recomendar(
        @Body request: RecomendacionRequest
    ): Receta

    @GET("recetas/{id}")
    suspend fun obtenerReceta(
        @Path("id") id: String
    ): Receta
}