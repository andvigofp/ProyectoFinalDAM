package com.example.helpdeskpro.modelo

/**
 * Identidad y rol asignados después de autenticar una cuenta.
 *
 * @param userId identificador del usuario autenticado.
 * @param rol rol asignado al usuario.
 * @param nombre nombre del usuario autenticado.
 */
data class SesionUsuarioDTO(
    val userId: String,
    val rol: String,
    val nombre: String = ""
)
