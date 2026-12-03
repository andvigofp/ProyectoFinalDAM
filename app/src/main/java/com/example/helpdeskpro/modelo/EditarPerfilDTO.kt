package com.example.helpdeskpro.modelo

import kotlinx.serialization.Serializable

/**
 * Cambios enviados al actualizar los datos personales del usuario autenticado.
 *
 * @param id identificador del usuario que se actualiza.
 * @param nombre nuevo nombre del usuario.
 * @param apellidos nuevos apellidos del usuario.
 * @param email nuevo correo electrónico del usuario.
 * @param telefono nuevo teléfono de contacto.
 * @param contrasena nueva contraseña, si se desea cambiar.
 */
@Serializable
data class EditarPerfilDTO(
    val id: Long,
    val nombre: String,
    val apellidos: String,
    val email: String,
    val telefono: String,
    val contrasena: String? = null
)
