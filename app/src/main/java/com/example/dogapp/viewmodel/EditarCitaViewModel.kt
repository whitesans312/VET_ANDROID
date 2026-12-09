package com.example.dogapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.dogapp.data.remote.model.RazaMascota
import com.example.dogapp.model.Cita
import com.example.dogapp.repository.CitaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class EditarCitaViewModel @Inject constructor(
    private val repository: CitaRepository
) : ViewModel() {

    private val _citaId = MutableStateFlow<String?>(null)

    val cita: LiveData<Cita?> = _citaId.flatMapLatest { id ->
        if (id.isNullOrBlank()) flowOf(null) else repository.obtenerCitaPorId(id)
    }.asLiveData()

    private val _razas = MutableLiveData<List<RazaMascota>>()
    val razas: LiveData<List<RazaMascota>> = _razas

    private val _imagenUrl = MutableLiveData<String?>()
    val imagenUrl: LiveData<String?> = _imagenUrl

    private val _guardado = MutableLiveData<Boolean?>()
    val guardado: LiveData<Boolean?> = _guardado

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        cargarRazas()
    }

    fun cargarCita(citaId: String) {
        _citaId.value = citaId
    }

    private fun cargarRazas() {
        viewModelScope.launch {
            try {
                _razas.value = repository.obtenerRazas()
            } catch (e: Exception) {
                _error.value = "No fue posible cargar las razas"
            }
        }
    }

    fun buscarImagenRaza(raza: RazaMascota) {
        viewModelScope.launch {
            try {
                _imagenUrl.value = repository.obtenerImagenRaza(raza.rutaApi)
            } catch (e: Exception) {
                _error.value = "No fue posible cargar la imagen de la raza"
            }
        }
    }

    fun actualizarCita(cita: Cita) {
        viewModelScope.launch {
            try {
                repository.actualizarCita(cita)
                _guardado.value = true
            } catch (e: Exception) {
                _guardado.value = false
                _error.value = "Ocurrió un error al actualizar la cita"
            }
        }
    }

    fun limpiarResultado() {
        _guardado.value = null
        _error.value = null
    }
}
