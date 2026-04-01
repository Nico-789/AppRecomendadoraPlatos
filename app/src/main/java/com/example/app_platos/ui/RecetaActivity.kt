package com.example.app_platos.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.app_platos.R
import com.example.app_platos.data.model.Receta
import com.google.gson.Gson

class RecetaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_receta)

        // Ajustar padding del header para la barra de estado
        val header = findViewById<LinearLayout>(R.id.headerReceta)
        ViewCompat.setOnApplyWindowInsetsListener(header) { view, insets ->
            val statusBar = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val extra = (16 * resources.displayMetrics.density).toInt()
            view.setPadding(view.paddingLeft, statusBar + extra, view.paddingRight, view.paddingBottom)
            insets
        }

        // Recibir la receta desde el Intent (como JSON)
        val recetaJson = intent.getStringExtra(EXTRA_RECETA)
            ?: run { finish(); return }
        val receta = Gson().fromJson(recetaJson, Receta::class.java)
            ?: run { finish(); return }

        mostrarReceta(receta)
    }

    private fun mostrarReceta(receta: Receta) {
        // Convertir campos nullable a listas seguras una sola vez
        val ingredientes = receta.ingredientes.orEmpty()
        val pasos        = receta.pasos.orEmpty()

        // ── Header ──────────────────────────────────────────────
        findViewById<TextView>(R.id.tvNombreReceta).text       = receta.nombre ?: "Sin nombre"
        findViewById<TextView>(R.id.tvTiempoReceta).text       = receta.tiempoPreparacion ?: "—"
        findViewById<TextView>(R.id.tvCantidadIngredientes).text = "${ingredientes.size} ingredientes"

        // Contadores
        findViewById<TextView>(R.id.tvContadorIngredientes).text = "${ingredientes.size} items"
        findViewById<TextView>(R.id.tvContadorPasos).text        = "${pasos.size} pasos"

        // Botón volver
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        // ── Ingredientes ─────────────────────────────────────────
        val containerIngredientes = findViewById<LinearLayout>(R.id.containerIngredientes)
        ingredientes.forEachIndexed { index, ingrediente ->
            val nombre   = ingrediente.nombre   ?: "Ingrediente"
            val cantidad = ingrediente.cantidad ?: "—"
            val fila = crearFilaIngrediente(nombre, cantidad, index)
            containerIngredientes.addView(fila)
        }

        // ── Pasos ────────────────────────────────────────────────
        val containerPasos = findViewById<LinearLayout>(R.id.containerPasos)
        pasos.forEachIndexed { index, paso ->
            val filaPaso = crearFilaPaso(index + 1, paso)
            containerPasos.addView(filaPaso)
        }
    }

    /** Crea una fila de ingrediente: [nombre] [cantidad badge] */
    private fun crearFilaIngrediente(nombre: String, cantidad: String, index: Int): View {
        val fila = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            val padV = dp(12)
            val padH = dp(4)
            setPadding(padH, padV, padH, padV)
            // Alternar fondo levemente para mejor lectura
            if (index % 2 == 0) setBackgroundColor(Color.parseColor("#FAFAFA"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        // Punto decorativo
        val punto = TextView(this).apply {
            text = "•"
            textSize = 16f
            setTextColor(Color.parseColor("#FF6B6B"))
            layoutParams = LinearLayout.LayoutParams(dp(24), LinearLayout.LayoutParams.WRAP_CONTENT)
            gravity = android.view.Gravity.CENTER
        }

        // Nombre del ingrediente
        val tvNombre = TextView(this).apply {
            text = nombre
            textSize = 15f
            setTextColor(Color.parseColor("#212121"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setPadding(dp(4), 0, dp(8), 0)
            // Permitir que el nombre use 2 líneas si es necesario (mejor que cortar)
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
        }

        // Badge cantidad
        val tvCantidad = TextView(this).apply {
            text = cantidad
            textSize = 12f
            setTextColor(Color.parseColor("#2E7D32"))
            setBackgroundResource(R.drawable.badge_cantidad)
            setPadding(dp(10), dp(4), dp(10), dp(4))
            gravity = android.view.Gravity.CENTER
            // Evitar que un texto muy largo empuje el layout y se vea "raro"
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                // Separación consistente del nombre
                marginStart = dp(8)
                // Si la cantidad es larga, seguirá siendo legible sin romper la fila
            }
        }

        fila.addView(punto)
        fila.addView(tvNombre)
        fila.addView(tvCantidad)
        return fila
    }

    /** Crea una fila de paso: [número] [texto del paso] */
    private fun crearFilaPaso(numero: Int, texto: String): View {
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(20)
        }

        val fila = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.TOP
            layoutParams = params
        }

        // Círculo con número
        val circulo = TextView(this).apply {
            text = "$numero"
            textSize = 13f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setBackgroundResource(R.drawable.circle_step)
            gravity = android.view.Gravity.CENTER
            val size = dp(32)
            layoutParams = LinearLayout.LayoutParams(size, size).apply {
                marginEnd = dp(14)
                topMargin = dp(2)
            }
        }

        // Texto del paso
        val tvPaso = TextView(this).apply {
            text = texto
            textSize = 15f
            setTextColor(Color.parseColor("#424242"))
            setLineSpacing(4f, 1.0f)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        fila.addView(circulo)
        fila.addView(tvPaso)
        return fila
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    companion object {
        const val EXTRA_RECETA = "extra_receta"

        fun launch(context: android.content.Context, receta: Receta) {
            val intent = Intent(context, RecetaActivity::class.java).apply {
                putExtra(EXTRA_RECETA, Gson().toJson(receta))
            }
            context.startActivity(intent)
        }
    }
}

