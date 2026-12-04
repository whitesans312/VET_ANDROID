package com.example.dogapp.model

/**
 * Modelo principal para la colección `citas` en Cloud Firestore.
 *
 * Todos los campos tienen valores por defecto para generar el constructor sin argumentos
 * requerido por Firestore (`toObject(Cita::class.java)`).
 */
data class Cita(
    val id: String = "",
    val userId: String = "",
    val turno: Int = 0,
    val nombreMascota: String = "",
    val raza: String = "",
    val nombrePropietario: String = "",
    val telefono: String = "",
    val sintoma: String = "",
    val imagenUrl: String = "",
    val fechaCreacion: Long = 0L
)
