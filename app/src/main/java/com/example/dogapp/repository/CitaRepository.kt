package com.example.dogapp.repository

import com.example.dogapp.data.local.dao.CitaDao
import com.example.dogapp.data.local.entity.CitaEntity
import com.example.dogapp.data.remote.api.DogCeoApi
import com.example.dogapp.data.remote.model.RazaMascota
import com.example.dogapp.model.Cita
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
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
    // HU 2.0 - LISTADO EN TIEMPO REAL DESDE CLOUD FIRESTORE (Medina Hernán)
    // =========================================================================

    /**
     * Observa la colección `citas` ordenada por `turno` ascendente.
     *
     * Firestore reconstruye la lista en cada alta, edición o borrado del
     * documento (también si el cambio viene de la consola de Firebase), así
     * que el Home se refresca solo sin recargar. A cada documento se le
     * inyecta su ID real (`document.id`) en [Cita.id].
     */
    fun observarTodas(): Flow<List<Cita>> = callbackFlow {
        val listener = firestore.collection("citas")
            .orderBy("turno", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Sin red/permisos se muestra el estado vacío, no se rompe la vista.
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val citas = snapshot?.documents.orEmpty().mapNotNull { documento ->
                    documento.toObject(Cita::class.java)?.copy(id = documento.id)
                }
                trySend(citas)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Crea una cita en Firestore asignándole el turno consecutivo (#1, #2...).
     *
     * El contador vive en el documento `contadores/citas` (campo
     * `ultimoTurno`) y se incrementa dentro de una transacción, así dos
     * altas seguidas nunca repiten turno. Si el contador aún no existe (p.
     * ej. citas sembradas desde la consola), se inicializa con el mayor
     * turno ya presente en la colección.
     *
     * @return el ID del documento creado.
     */
    suspend fun crearCita(cita: Cita): String {
        val contadorRef = firestore.collection("contadores").document("citas")
        if (!contadorRef.get().await().exists()) {
            val maximoTurno = firestore.collection("citas")
                .orderBy("turno", Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .await()
                .documents
                .firstOrNull()
                ?.getLong("turno") ?: 0L
            contadorRef.set(mapOf("ultimoTurno" to maximoTurno)).await()
        }

        val citaRef = firestore.collection("citas").document()
        firestore.runTransaction { transaccion ->
            val ultimoTurno = transaccion.get(contadorRef).getLong("ultimoTurno") ?: 0L
            val nuevoTurno = (ultimoTurno + 1).toInt()
            transaccion.update(contadorRef, "ultimoTurno", nuevoTurno.toLong())
            transaccion.set(citaRef, cita.copy(id = citaRef.id, turno = nuevoTurno))
            null
        }.await()
        return citaRef.id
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

    /**
     * HU 5.0 - Actualiza solo los campos editables del documento existente.
     *
     * Se usa update() y no set(): conserva el turno y el síntoma, y falla si la cita ya
     * fue eliminada en vez de volver a crearla.
     */
    suspend fun actualizarCita(cita: Cita) {
        firestore.collection("citas")
            .document(cita.id)
            .update(
                mapOf(
                    "nombreMascota" to cita.nombreMascota,
                    "raza" to cita.raza,
                    "nombrePropietario" to cita.nombrePropietario,
                    "telefono" to cita.telefono,
                    "imagenUrl" to cita.imagenUrl
                )
            )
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