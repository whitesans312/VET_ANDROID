package com.example.dogapp.model

/**
 * Modelo de perfil de usuario para la colección `usuarios` en Cloud Firestore,
 * vinculado al `uid` de Firebase Authentication.
 */
data class Usuario(
    val uid: String = "",
    val email: String = "",
    val nombre: String = "",
    val fechaRegistro: Long = 0L
)
