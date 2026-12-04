package com.example.dogapp.model

/**
 * Modelo de raza compatible con Dog CEO API (`rutaApi`) y almacenamiento en Cloud Firestore.
 */
data class Raza(
    val id: String = "",
    val nombre: String = "",
    val rutaApi: String = "",
    val imagenUrl: String = ""
)
