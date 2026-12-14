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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * HU 5.0 - ViewModel de Editar Cita (Cloud Firestore + Dagger Hilt).
 *
 * - Precarga la cita desde Firestore por su ID.
 * - Carga las razas de Dog CEO (Retrofit) para el autocompletado.
 * - Al guardar, actualiza el documento y SOLO consulta una imagen nueva
 *   en Dog CEO si la raza fue modificada.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class EditarCitaViewModel @Inject constructor(
    private val repository: CitaRepository
) : ViewModel() {

    private val _citaId = MutableStateFlow<String?>(null)

    /** La cita a editar, observada en tiempo real desde Firestore. */
    val cita: LiveData<Cita?> = _citaId.flatMapLatest { id ->
        if (id.isNullOrBlank()) flowOf(null) else repository.obtenerCitaPorId(id)
    }.asLiveData()

    private var listaRazas: List<RazaMascota> = emptyList()

    private val _razas = MutableLiveData<List<RazaMascota>>()
    val razas: LiveData<List<RazaMascota>> = _razas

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
                listaRazas = repository.obtenerRazas()
                _razas.value = listaRazas
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = "No fue posible cargar las razas"
            }
        }
    }

    /**
     * Guarda los cambios de la cita [original] en Firestore.
     *
     * Si la raza cambió, consulta una imagen nueva de esa raza; si la raza es la misma
     * (o la API falla) se conserva la foto que ya tenía la cita.
     */
    fun guardarCambios(
        original: Cita,
        nombreMascota: String,
        raza: String,
        nombrePropietario: String,
        telefono: String
    ) {
        viewModelScope.launch {
            try {
                val imagenUrl = if (razaCambio(original.raza, raza)) {
                    obtenerImagenNueva(raza, original.imagenUrl)
                } else {
                    original.imagenUrl
                }

                repository.actualizarCita(
                    original.copy(
                        nombreMascota = nombreMascota,
                        raza = raza,
                        nombrePropietario = nombrePropietario,
                        telefono = telefono,
                        imagenUrl = imagenUrl
                    )
                )
                _guardado.value = true
            } catch (e: CancellationException) {
                throw e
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

    private fun razaCambio(razaOriginal: String, razaNueva: String): Boolean =
        !razaNueva.trim().equals(razaOriginal.trim(), ignoreCase = true)

    private suspend fun obtenerImagenNueva(razaNombre: String, imagenActual: String): String {
        val rutaApi = listaRazas
            .firstOrNull { it.nombre.equals(razaNombre.trim(), ignoreCase = true) }
            ?.rutaApi
            ?: return imagenActual

        return try {
            repository.obtenerImagenRaza(rutaApi)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            imagenActual
        }
    }
}
