package com.example.app_platos.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.app_platos.R
import com.example.app_platos.data.model.Receta

class RecetaListAdapter(
    private val recetas: List<Receta>,
    private val onRecetaClick: (Receta) -> Unit
) : RecyclerView.Adapter<RecetaListAdapter.RecetaViewHolder>() {

    inner class RecetaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val tvNombre: TextView     = itemView.findViewById(R.id.tvNombreReceta)
        private val tvTiempo: TextView     = itemView.findViewById(R.id.tvTiempoReceta)
        private val tvIngredientes: TextView = itemView.findViewById(R.id.tvCantidadIngredientes)
        private val tvPasos: TextView      = itemView.findViewById(R.id.tvCantidadPasos)

        fun bind(receta: Receta) {
            tvNombre.text       = receta.nombre ?: "Sin nombre"
            tvTiempo.text       = receta.tiempoPreparacion ?: "—"
            tvIngredientes.text = "${receta.ingredientes?.size ?: 0} ingredientes"
            tvPasos.text        = "${receta.pasos?.size ?: 0} pasos"

            itemView.setOnClickListener { onRecetaClick(receta) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecetaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_receta_lista, parent, false)
        return RecetaViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecetaViewHolder, position: Int) {
        holder.bind(recetas[position])
    }

    override fun getItemCount(): Int = recetas.size
}

