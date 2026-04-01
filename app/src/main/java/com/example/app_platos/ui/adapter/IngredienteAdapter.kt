package com.example.app_platos.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.app_platos.R
import com.example.app_platos.data.model.Ingrediente

class IngredienteAdapter(
    private val lista: List<Ingrediente>,
    private val onSeleccionCambio: (List<String>) -> Unit
) : RecyclerView.Adapter<IngredienteAdapter.ViewHolder>() {

    private val seleccionados = mutableListOf<String>()

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkBox: CheckBox = itemView.findViewById(R.id.checkBoxIngrediente)
        val textIngrediente: TextView = itemView.findViewById(R.id.textIngrediente)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ingrediente, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ingrediente = lista[position]

        holder.checkBox.setOnCheckedChangeListener(null)

        // Asignar el nombre al TextView en lugar del CheckBox
        holder.textIngrediente.text = ingrediente.nombre
        holder.checkBox.isChecked = ingrediente.nombre in seleccionados

        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                seleccionados.add(ingrediente.nombre)
            } else {
                seleccionados.remove(ingrediente.nombre)
            }
            onSeleccionCambio(seleccionados)
        }
    }

    override fun getItemCount(): Int = lista.size
}





















