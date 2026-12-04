package com.example.dogapp.model

/**
 * Modelo para la colección `mascotas` en Cloud Firestore (perfil independiente de mascota).
 *
 * Los datos propios de una atención médica (`sintoma`, `turno`) pertenecen a [Cita].
 */
data class Mascota(
    val id: String = "",
    val userId: String = "",
    val nombre: String = "",
    val raza: String = "",
    val nombrePropietario: String = "",
    val telefono: String = "",
    val imagenUrl: String = ""
)
