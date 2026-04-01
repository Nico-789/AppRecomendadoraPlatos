package com.example.app_platos.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.app_platos.R
import com.example.app_platos.data.model.PlatoRecomendado
import com.google.android.material.appbar.MaterialToolbar
import android.graphics.Color

class DetallePlatoFragment : Fragment() {

    private lateinit var plato: PlatoRecomendado

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            plato = it.getParcelable("plato") ?: throw IllegalArgumentException("Plato is null")
            Log.d("DetallePlatoFragment", "Plato recibido: ${plato.nombre}")
            Log.d("DetallePlatoFragment", "Descripción: ${plato.descripcion}")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_detalle_plato, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val toolbar = view.findViewById<MaterialToolbar>(R.id.toolbarDetalle)
        val imgPlato = view.findViewById<ImageView>(R.id.imgPlatoDetalle)
        val tvNombre = view.findViewById<TextView>(R.id.tvNombreDetalle)
        val tvDescripcion = view.findViewById<TextView>(R.id.tvDescripcionDetalle)
        val tvPrecio = view.findViewById<TextView>(R.id.tvPrecioDetalle)
        val tvCoincidencias = view.findViewById<TextView>(R.id.tvCoincidenciasDetalle)
        val tvIngredientesTotales = view.findViewById<TextView>(R.id.tvIngredientesTotales)
        val tvIngredientesFaltantes = view.findViewById<TextView>(R.id.tvIngredientesFaltantes)

        // Configurar toolbar
        toolbar.setNavigationOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        // Llenar datos
        tvNombre.text = plato.nombre
        
        // Mostrar preparación si existe, sino mostrar descripción
        val textoMostrar = if (plato.preparacion.isNotEmpty()) plato.preparacion else plato.descripcion
        tvDescripcion.text = textoMostrar
        tvDescripcion.visibility = View.VISIBLE
        
        Log.d("DetallePlatoFragment", "Nombre: ${plato.nombre}")
        Log.d("DetallePlatoFragment", "Descripción: ${plato.descripcion}")
        Log.d("DetallePlatoFragment", "Preparación: ${plato.preparacion}")
        Log.d("DetallePlatoFragment", "Texto mostrado: $textoMostrar")
        
        tvPrecio.text = "$${plato.precio}"
        tvCoincidencias.text = "${plato.coincidencias} ingredientes coinciden"

        // Mostrar imagen
        if (!plato.imagen.isNullOrEmpty()) {
            Glide.with(this)
                .load(plato.imagen)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .centerCrop()
                .into(imgPlato)
        } else {
            imgPlato.setBackgroundColor(Color.parseColor("#FF6B6B"))
            imgPlato.setImageResource(R.drawable.ic_launcher_background)
        }

        // Mostrar ingredientes faltantes
        if (plato.ingredientesFaltantes.isEmpty()) {
            tvIngredientesFaltantes.text = "✓ Tienes todos los ingredientes para preparar este plato"
            tvIngredientesFaltantes.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            tvIngredientesFaltantes.text = "Ingredientes faltantes:\n• " + plato.ingredientesFaltantes.joinToString("\n• ")
            tvIngredientesFaltantes.setTextColor(Color.parseColor("#D32F2F"))
        }

        tvIngredientesTotales.text = "Total de ingredientes: ${plato.coincidencias + plato.ingredientesFaltantes.size}"
    }

    companion object {
        fun newInstance(plato: PlatoRecomendado): DetallePlatoFragment {
            return DetallePlatoFragment().apply {
                arguments = Bundle().apply {
                    putParcelable("plato", plato)
                }
            }
        }
    }
}

