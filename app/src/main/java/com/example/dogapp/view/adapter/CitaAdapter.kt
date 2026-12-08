package com.example.dogapp.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.example.dogapp.databinding.ItemCitaBinding
import com.example.dogapp.model.Cita
import com.example.dogapp.view.viewHolder.CitaViewHolder

/**
 * HU 2.0 - Subtarea "RecyclerView + Adapter + ViewHolder" (Medina Hernán).
 *
 * ListAdapter con DiffUtil sobre el modelo [Cita] de Cloud Firestore: cuando
 * Firestore emite una lista nueva (crear, editar o borrar una cita), el Home
 * se refresca solo sin recargar la pantalla. La identidad de cada ítem es el
 * ID del documento (`cita.id`), no la posición.
 */
class CitaAdapter(
    private val alHacerClic: (Cita) -> Unit
) : ListAdapter<Cita, CitaViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CitaViewHolder {
        val binding = ItemCitaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CitaViewHolder(binding, alHacerClic)
    }

    override fun onBindViewHolder(holder: CitaViewHolder, position: Int) {
        holder.pintar(getItem(position))
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Cita>() {
            override fun areItemsTheSame(oldItem: Cita, newItem: Cita): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Cita, newItem: Cita): Boolean =
                oldItem == newItem
        }
    }
}
