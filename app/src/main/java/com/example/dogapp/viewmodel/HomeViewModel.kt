package com.example.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.example.dogapp.model.Cita
import com.example.dogapp.repository.CitaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * HU 2.0 - Home Administrador de Citas migrado a Cloud Firestore (Medina Hernán).
 *
 * [CitaRepository.observarTodas] escucha la colección `citas` de Firestore y
 * emite una lista nueva en cada alta, edición o borrado (en tiempo real).
 * Aquí se convierte una sola vez con asLiveData(): el Home observa el
 * LiveData y el RecyclerView se refresca solo, sin recargar la pantalla.
 *
 * Se inyecta el repositorio por constructor (Hilt) para poder usar un mock
 * de Mockito en los tests unitarios.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    repository: CitaRepository
) : ViewModel() {

    val citas: LiveData<List<Cita>> = repository.observarTodas().asLiveData()
}
