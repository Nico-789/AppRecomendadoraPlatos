package com.example.app_platos.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import com.example.app_platos.R
import com.example.app_platos.data.api.RetrofitClient
import com.example.app_platos.data.model.Receta
import com.example.app_platos.ui.adapter.RecetaListAdapter

class PlatosRecomendadosActivity : AppCompatActivity() {

    private lateinit var recyclerPlatos: RecyclerView
    private lateinit var layoutCargando: LinearLayout
    private lateinit var layoutVacio: LinearLayout
    private lateinit var tvContadorPlatos: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_platos_recomendados)

        // Padding para la barra de estado
        val header = findViewById<LinearLayout>(R.id.headerPlatos)
        ViewCompat.setOnApplyWindowInsetsListener(header) { view, insets ->
            val statusBar = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val extra = (16 * resources.displayMetrics.density).toInt()
            view.setPadding(view.paddingLeft, statusBar + extra, view.paddingRight, view.paddingBottom)
            insets
        }

        recyclerPlatos   = findViewById(R.id.recyclerPlatos)
        layoutCargando   = findViewById(R.id.layoutCargando)
        layoutVacio      = findViewById(R.id.layoutVacio)
        tvContadorPlatos = findViewById(R.id.tvContadorPlatos)

        recyclerPlatos.layoutManager = LinearLayoutManager(this)

        // Botón volver
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        // Recibir ingredientes seleccionados y lanzar búsqueda
        val ingredientes = intent.getStringArrayListExtra(EXTRA_INGREDIENTES) ?: arrayListOf()
        if (ingredientes.isEmpty()) {
            finish()
            return
        }

        buscarRecetas(ingredientes)
    }

    /**
     * Llama a GET /recetas?ingredientes=... pasando la lista seleccionada.
     * La API retorna List<Receta> con cada receta completa.
     */
    private fun buscarRecetas(ingredientes: List<String>) {
        mostrarEstado(Estado.CARGANDO)

        lifecycleScope.launch {
            try {
                Log.d("RECETAS", "[CLIENTE] Preparando llamada GET /recetas")
                Log.d("RECETAS", "[CLIENTE] Query ingredientes → $ingredientes")

                val recetas: List<Receta> = withContext(Dispatchers.IO) {
                    RetrofitClient.apiService.obtenerRecetasPorIngredientes(ingredientes)
                }

                Log.d("RECETAS", "[CLIENTE] Respuesta OK. Cantidad recetas: ${recetas.size}")

                if (recetas.isEmpty()) {
                    mostrarEstado(Estado.VACIO)
                    return@launch
                }

                tvContadorPlatos.text = "${recetas.size} receta(s) encontrada(s)"

                // Al hacer click → abrir RecetaActivity con los datos ya disponibles
                recyclerPlatos.adapter = RecetaListAdapter(recetas) { recetaSeleccionada ->
                    Log.d("RECETAS", "Receta seleccionada: ${recetaSeleccionada.nombre}")
                    RecetaActivity.launch(this@PlatosRecomendadosActivity, recetaSeleccionada)
                }

                mostrarEstado(Estado.LISTA)

            } catch (e: Exception) {
                Log.e("RECETAS", "Error buscando recetas: ${e.message}", e)
                mostrarEstado(Estado.VACIO)
                Toast.makeText(
                    this@PlatosRecomendadosActivity,
                    "Error al buscar recetas. Intenta de nuevo.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun mostrarEstado(estado: Estado) {
        layoutCargando.visibility = if (estado == Estado.CARGANDO) View.VISIBLE else View.GONE
        recyclerPlatos.visibility = if (estado == Estado.LISTA)    View.VISIBLE else View.GONE
        layoutVacio.visibility    = if (estado == Estado.VACIO)    View.VISIBLE else View.GONE
    }

    private enum class Estado { CARGANDO, LISTA, VACIO }

    companion object {
        private const val EXTRA_INGREDIENTES = "extra_ingredientes"

        fun launch(context: Context, ingredientes: List<String>) {
            val intent = Intent(context, PlatosRecomendadosActivity::class.java).apply {
                putStringArrayListExtra(EXTRA_INGREDIENTES, ArrayList(ingredientes))
            }
            context.startActivity(intent)
        }
    }
}
