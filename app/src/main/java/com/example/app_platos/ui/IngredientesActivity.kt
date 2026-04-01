package com.example.app_platos.ui

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import com.example.app_platos.R
import com.example.app_platos.data.api.RetrofitClient
import com.example.app_platos.data.model.Ingrediente
import com.example.app_platos.ui.adapter.IngredienteAdapter

class IngredientesActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var botonBuscar: MaterialButton
    private lateinit var botonGenerarIA: MaterialButton
    private lateinit var progressBar: ProgressBar
    private var ingredientesSeleccionados: List<String> = listOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ingredientes)

        recyclerView   = findViewById(R.id.recyclerIngredientes)
        botonBuscar    = findViewById(R.id.botonBuscar)
        botonGenerarIA = findViewById(R.id.botonGenerarIA)
        progressBar    = findViewById(R.id.progressBar)

        recyclerView.layoutManager = LinearLayoutManager(this)

        cargarIngredientes()

        botonBuscar.setOnClickListener {
            if (ingredientesSeleccionados.isNotEmpty()) {
                // Reutilizamos la misma pantalla de lista de recetas/platos recomendados
                PlatosRecomendadosActivity.launch(this, ingredientesSeleccionados)
            } else {
                Toast.makeText(this, "Selecciona al menos un ingrediente", Toast.LENGTH_SHORT).show()
            }
        }

        botonGenerarIA.setOnClickListener {
            if (ingredientesSeleccionados.isEmpty()) {
                Toast.makeText(this, "Selecciona al menos un ingrediente", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // "Generar con IA" = llamar a obtener receta usando los ingredientes.
            // En este proyecto el flujo correcto ya es: GET /recetas?ingredientes=...
            // y luego elegir una receta en la lista.
            Log.d("RECETAS", "[IA] Click generar receta. Ingredientes → $ingredientesSeleccionados")
            PlatosRecomendadosActivity.launch(this, ingredientesSeleccionados)
        }
    }

    private fun cargarIngredientes() {
        lifecycleScope.launch {
            try {
                val ingredientes = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.obtenerIngredientes()
                }

                Log.d("API", "Ingredientes cargados: ${ingredientes.size}")

                val ingredientesList = ingredientes.map { Ingrediente(nombre = it) }
                recyclerView.adapter = IngredienteAdapter(ingredientesList) { seleccionados ->
                    ingredientesSeleccionados = seleccionados
                }

            } catch (e: Exception) {
                Log.e("API", "Error cargando ingredientes: ${e.message}")
                Toast.makeText(this@IngredientesActivity, "Error al cargar ingredientes", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
