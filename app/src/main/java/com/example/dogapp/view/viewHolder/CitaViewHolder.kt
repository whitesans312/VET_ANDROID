package com.example.dogapp.view.viewHolder

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.dogapp.R
import com.example.dogapp.databinding.ItemCitaBinding
import com.example.dogapp.model.Cita

/**
 * HU 2.0 - Subtarea "RecyclerView + Adapter + ViewHolder" (Medina Hernán).
 *
 * Pinta una cita del Home: avatar circular con Glide, nombre de la mascota,
 * síntoma y número de turno (campo `turno` del documento de Firestore, el
 * consecutivo #1, #2...). La logica de presentacion vive aqui, no en el
 * layout.
 */
class CitaViewHolder(
    private val binding: ItemCitaBinding,
    private val alHacerClic: (Cita) -> Unit
) : RecyclerView.ViewHolder(binding.root) {

    fun pintar(cita: Cita) {
        binding.tvNombreMascota.text = cita.nombreMascota
        binding.tvSintoma.text = cita.sintoma
        binding.tvTurno.text = binding.root.context.getString(R.string.home_turno, cita.turno)

        Glide.with(binding.root)
            .load(cita.imagenUrl)
            .placeholder(R.drawable.ic_dog_head)
            .error(R.drawable.ic_dog_head)
            .centerCrop()
            .into(binding.ivMascota)

        binding.cardCita.setOnClickListener { alHacerClic(cita) }
    }
}
