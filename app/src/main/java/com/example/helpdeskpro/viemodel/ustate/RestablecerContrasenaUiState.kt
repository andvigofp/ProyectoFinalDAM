package com.example.helpdeskpro.viemodel.ustate

/**
 * Estado observable del formulario de restablecimiento de contraseña.
 *
 * @param email correo asociado a la solicitud de recuperación.
 * @param codigo código de verificación recibido.
 * @param nuevaContrasena contraseña nueva introducida.
 * @param emailError error de validación del correo.
 * @param codigoError error de validación del código.
 * @param contrasenaError error de validación de la nueva contraseña.
 * @param isLoading indica si se está procesando el restablecimiento.
 * @param errorMessage error general de la operación.
 * @param successMessage confirmación de que la contraseña se restableció correctamente.
 */
data class RestablecerContrasenaUiState(
    val email: String = "",
    val codigo: String = "",
    val nuevaContrasena: String = "",
    val emailError: String? = null,
    val codigoError: String? = null,
    val contrasenaError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
