package com.example.helpdeskpro.modelo

/**
 * Datos necesarios para establecer una contraseña nueva con un código de recuperación.
 *
 * @param email correo electrónico asociado a la cuenta.
 * @param codigo código de verificación recibido por correo.
 * @param nuevaContrasena contraseña nueva que se va a establecer.
 */
data class RestablecerContrasenaDTO(
    val email: String,
    val codigo: String,
    val nuevaContrasena: String
)
