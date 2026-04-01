package com.example.app_platos.data.api

import com.google.gson.GsonBuilder
import com.example.app_platos.data.model.PlatoRecomendado
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // IP especial del emulador para acceder al localhost del PC
    private const val BASE_URL = "http://10.0.2.2:8000/"

    private val retrofit: Retrofit by lazy {
        val gson = GsonBuilder()
            .setLenient()
            .registerTypeAdapter(PlatoRecomendado::class.java, PlatoRecomendadoDeserializer())
            .create()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}
