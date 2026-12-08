package com.example.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.dogapp.model.Cita
import com.example.dogapp.repository.CitaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * HU 4.0 - DetalleViewModel migrado a Cloud Firestore y Dagger Hilt.
 */
@HiltViewModel
class DetalleViewModel @Inject constructor(
    private val repository: CitaRepository
) : ViewModel() {

    private val _citaId = MutableLiveData<String>()

    /** Observa el documento en firestore.collection("citas").document(citaId). */
    val cita: LiveData<Cita?> = _citaId.switchMap { id ->
        repository.obtenerCitaPorId(id).asLiveData()
    }

    private val _citaEliminada = MutableLiveData(false)
    val citaEliminada: LiveData<Boolean> = _citaEliminada

    var eliminando = false
        private set

    fun cargarCita(id: String) {
        if (id.isNotBlank() && _citaId.value != id) {
            _citaId.value = id
        }
    }

    /** Elimina inmediatamente la cita de Cloud Firestore y señala el retorno a HU 2.0. */
    fun eliminar() {
        val idActual = _citaId.value ?: return
        if (eliminando) return
        eliminando = true

        viewModelScope.launch {
            try {
                repository.eliminarCita(idActual)
                _citaEliminada.value = true
            } catch (_: Exception) {
                eliminando = false
            }
        }
    }
}
