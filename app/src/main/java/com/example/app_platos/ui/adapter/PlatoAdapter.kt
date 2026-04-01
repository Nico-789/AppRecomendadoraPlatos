package com.example.app_platos.ui.adapter

import com.example.app_platos.data.model.PlatoRecomendado
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.ImageView
import android.util.Log
import android.graphics.Color
import androidx.recyclerview.widget.RecyclerView
import com.example.app_platos.R
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy

class PlatoAdapter(
    private val platos: List<PlatoRecomendado>,
    private val onPlatoClick: (PlatoRecomendado) -> Unit = {}
) : RecyclerView.Adapter<PlatoAdapter.PlatoViewHolder>() {

    // Colores para cada plato (para hacer que se vea mejor)
    private val colores = listOf(
        "#FF6B6B", "#4ECDC4", "#45B7D1", "#FFA502",
        "#9B59B6", "#3498DB", "#E74C3C", "#2ECC71"
    )

    inner class PlatoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val imgPlato: ImageView = itemView.findViewById(R.id.imgPlato)
        private val tvNombre: TextView = itemView.findViewById(R.id.tvNombrePlato)
        private val tvDescripcion: TextView = itemView.findViewById(R.id.tvDescripcion)
        private val tvPrecio: TextView = itemView.findViewById(R.id.tvPrecio)
        private val tvCoincidencias: TextView = itemView.findViewById(R.id.tvCoincidencias)
        private val tvFaltantes: TextView = itemView.findViewById(R.id.tvFaltantes)

        fun bind(plato: PlatoRecomendado) {

            tvNombre.text = plato.nombre
            tvDescripcion.text = plato.descripcion
            tvPrecio.text = "Precio: \$${plato.precio}"
            tvCoincidencias.text = "Coincidencias: ${plato.coincidencias}"

            tvFaltantes.text =
                if (plato.ingredientesFaltantes.isEmpty())
                    "Tienes todos los ingredientes"
                else
                    "Faltan: ${plato.ingredientesFaltantes.joinToString(", ")}"

            // Cargar imagen con Glide
            Log.d("PlatoAdapter", "Cargando plato: ${plato.nombre}")
            Log.d("PlatoAdapter", "URL Imagen: ${plato.imagen}")

            // Obtener color basado en la posición
            val colorFondo = colores[adapterPosition % colores.size]

            if (plato.imagen.isNullOrEmpty()) {
                // Si no hay imagen, mostrar color sólido con placeholder
                imgPlato.setBackgroundColor(Color.parseColor(colorFondo))
                imgPlato.setImageResource(R.drawable.ic_launcher_background)
                Log.d("PlatoAdapter", "Usando placeholder - sin imagen disponible")
            } else {
                // Si hay imagen, intentar cargarla
                imgPlato.setBackgroundColor(Color.WHITE)
                Glide.with(itemView.context)
                    .load(plato.imagen)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .centerCrop()
                    .into(imgPlato)
            }

            // Agregar click listener
            itemView.setOnClickListener {
                onPlatoClick(plato)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlatoViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_plato, parent, false)

        return PlatoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlatoViewHolder, position: Int) {
        try {
            val plato = platos[position]
            if (plato != null) {
                holder.bind(plato)
            } else {
                Log.e("PlatoAdapter", "Plato en posición $position es null")
            }
        } catch (e: Exception) {
            Log.e("PlatoAdapter", "Error en onBindViewHolder posición $position: ${e.message}", e)
        }
    }

    override fun getItemCount(): Int = platos.size
}
