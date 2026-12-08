package com.example.dogapp.repository

import com.example.dogapp.data.local.dao.CitaDao
import com.example.dogapp.data.local.entity.CitaEntity
import com.example.dogapp.data.remote.api.DogCeoApi
import com.example.dogapp.data.remote.model.RazaMascota
import com.example.dogapp.model.Cita
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class CitaRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val dogCeoApi: DogCeoApi
) {
    private var citaDaoTemporal: CitaDao? = null

    // Constructor secundario temporal mientras Home/Nueva/Editar terminan de migrar de Room
    constructor(citaDao: CitaDao, dogCeoApi: DogCeoApi) : this(
        FirebaseFirestore.getInstance(),
        dogCeoApi
    ) {
        this.citaDaoTemporal = citaDao
    }

    // =========================================================================
    // HU 4.0 - MÉTODOS DE CLOUD FIRESTORE (Agudelo Juan)
    // =========================================================================

    fun obtenerCitaPorId(citaId: String): Flow<Cita?> = callbackFlow {
        val listener = firestore.collection("citas")
            .document(citaId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val cita = snapshot?.toObject(Cita::class.java)?.copy(id = snapshot.id)
                trySend(cita)
            }
        awaitClose { listener.remove() }
    }

    suspend fun eliminarCita(citaId: String) {
        firestore.collection("citas")
            .document(citaId)
            .delete()
            .await()
    }

    // =========================================================================
    // MÉTODOS DE RETROFIT (Dog CEO API)
    // =========================================================================

    suspend fun obtenerRazas(): List<RazaMascota> {
        val respuesta = dogCeoApi.obtenerRazas()

        if (!respuesta.isSuccessful) {
            throw Exception("No se pudieron consultar las razas")
        }

        val mapaRazas = respuesta.body()?.message
            ?: throw Exception("La API no devolvió información")

        return mapaRazas.flatMap { (raza, subrazas) ->
            if (subrazas.isEmpty()) {
                listOf(
                    RazaMascota(
                        nombre = raza.replaceFirstChar { it.uppercase() },
                        rutaApi = raza
                    )
                )
            } else {
                subrazas.map { subraza ->
                    RazaMascota(
                        nombre = "${raza.replaceFirstChar { it.uppercase() }} ${
                            subraza.replaceFirstChar { it.uppercase() }
                        }",
                        rutaApi = "$raza/$subraza"
                    )
                }
            }
        }.sortedBy { it.nombre }
    }

    suspend fun obtenerImagenRaza(rutaApi: String): String {
        val respuesta = dogCeoApi.obtenerImagenRaza(rutaApi)

        if (!respuesta.isSuccessful) {
            throw Exception("No se pudo obtener la imagen de la raza")
        }

        return respuesta.body()?.message
            ?: throw Exception("La API no devolvió una imagen")
    }

    // =========================================================================
    // MÉTODOS TEMPORALES DE ROOM (Para no romper compilación de otras HU)
    // =========================================================================

    fun observarCita(id: Long): Flow<CitaEntity?> =
        citaDaoTemporal!!.observarPorId(id)

    suspend fun actualizarCita(cita: CitaEntity): Int =
        citaDaoTemporal!!.actualizar(cita)

    suspend fun insertarCita(cita: CitaEntity): Long =
        citaDaoTemporal!!.insertar(cita)
}