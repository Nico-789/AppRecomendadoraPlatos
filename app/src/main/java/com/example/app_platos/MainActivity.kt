package com.example.app_platos.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import com.example.app_platos.R
import com.example.app_platos.data.SessionManager
import com.example.app_platos.data.api.RetrofitClient
import com.example.app_platos.data.dto.RecomendacionRequest
import com.example.app_platos.data.model.Ingrediente
import com.example.app_platos.ui.adapter.IngredienteAdapter

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var botonBuscar: MaterialButton
    private lateinit var botonGenerarIA: MaterialButton
    private lateinit var tvHeaderTitle: TextView
    private lateinit var tvHeaderSubtitle: TextView
    private lateinit var sessionManager: SessionManager

    private var ingredientesSeleccionados: List<String> = listOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)

        if (!sessionManager.isLoggedIn()) {
            navigateToLogin()
            return
        }

        setContentView(R.layout.activity_main)

        recyclerView     = findViewById(R.id.recyclerIngredientes)
        botonBuscar      = findViewById(R.id.botonBuscar)
        botonGenerarIA   = findViewById(R.id.botonGenerarIA)
        tvHeaderTitle    = findViewById(R.id.tvHeaderTitle)
        tvHeaderSubtitle = findViewById(R.id.tvHeaderSubtitle)

        findViewById<ImageButton>(R.id.btnLogout)?.setOnClickListener { confirmLogout() }

        recyclerView.layoutManager = LinearLayoutManager(this)
        cargarIngredientes()

        botonBuscar.setOnClickListener {
            if (ingredientesSeleccionados.isNotEmpty()) {
                buscarReceta(ingredientesSeleccionados)
            } else {
                android.widget.Toast.makeText(
                    this, "Selecciona al menos un ingrediente", android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }

        botonGenerarIA.setOnClickListener {
            if (ingredientesSeleccionados.isNotEmpty()) {
                Log.d("RECETAS", "[IA] Click generar receta. Ingredientes → $ingredientesSeleccionados")
                generarRecetaConIA(ingredientesSeleccionados)
            } else {
                android.widget.Toast.makeText(
                    this, "Selecciona al menos un ingrediente", android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // ── Carga los ingredientes desde la API ─────────────────────
    private fun cargarIngredientes() {
        lifecycleScope.launch {
            try {
                val ingredientes = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.obtenerIngredientes()
                }
                val lista = ingredientes.map { Ingrediente(nombre = it) }
                recyclerView.adapter = IngredienteAdapter(lista) { seleccionados ->
                    ingredientesSeleccionados = seleccionados
                }
            } catch (e: Exception) {
                Log.e("API", "Error cargando ingredientes: ${e.message}")
            }
        }
    }

    // ── Navega a la lista de platos recomendados ────────────────
    private fun buscarReceta(ingredientes: List<String>) {
        // Abre PlatosRecomendadosActivity que llama POST /recomendar-platos
        // y luego GET /recetas/{id} al seleccionar un plato
        PlatosRecomendadosActivity.launch(this, ingredientes)
    }

    // ── Generar receta con IA (POST /recomendar) ───────────────
    private fun generarRecetaConIA(ingredientes: List<String>) {
        lifecycleScope.launch {
            try {
                Log.d("RECETAS", "[IA] Preparando llamada POST /recomendar")
                Log.d("RECETAS", "[IA] Cuerpo → {ingredientes=$ingredientes}")

                val receta = withContext(Dispatchers.IO) {
                    // Endpoint documentado: POST /recomendar
                    RetrofitClient.apiService.recomendar(
                        RecomendacionRequest(ingredientes)
                    )
                }

                Log.d("RECETAS", "[IA] Respuesta OK. Receta → ${receta.nombre}")
                RecetaActivity.launch(this@MainActivity, receta)

            } catch (e: Exception) {
                Log.e("RECETAS", "[IA] Error llamando /recomendar: ${e.message}", e)
                android.widget.Toast.makeText(
                    this@MainActivity,
                    "No se pudo generar la receta. Intenta de nuevo.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // ── Logout ──────────────────────────────────────────────────
    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle("Cerrar sesión")
            .setMessage("¿Deseas cerrar tu sesión?")
            .setPositiveButton("Sí") { _, _ ->
                sessionManager.logout()
                navigateToLogin()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun navigateToLogin() {
        startActivity(
            Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )
        finish()
    }
}
