package com.example.helpdeskpro.modelo

import kotlinx.serialization.Serializable

/**
 * Datos de un usuario mostrados y editados desde la administración.
 *
 * @param id identificador único del usuario.
 * @param nombre nombre del usuario.
 * @param apellidos apellidos del usuario.
 * @param email correo electrónico del usuario.
 * @param telefono teléfono de contacto.
 * @param rol rol asignado al usuario.
 * @param departamento departamento al que pertenece.
 * @param activo indica si la cuenta está activa.
 */
@Serializable
data class AdminUsuarioDTO(
    val id: Long,
    val nombre: String,
    val apellidos: String,
    val email: String,
    val telefono: String,
    val rol: String,
    val departamento: String,
    val activo: Boolean
)
