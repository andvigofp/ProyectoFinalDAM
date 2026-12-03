package com.example.helpdeskpro.viemodel.ustate

import com.example.helpdeskpro.modelo.PerfilDTO

/**
 * Estado observable del formulario de edición del perfil.
 *
 * @param perfil perfil que se está editando, si ya se ha cargado.
 * @param contrasena nueva contraseña introducida, si se desea cambiar.
 * @param nombreError error de validación del nombre.
 * @param apellidosError error de validación de los apellidos.
 * @param emailError error de validación del correo.
 * @param telefonoError error de validación del teléfono.
 * @param contrasenaError error de validación de la contraseña.
 * @param errorMessage error general al guardar el perfil.
 * @param isLoading indica si se está guardando el perfil.
 */
data class EditarPerfilUiState(
    val perfil: PerfilDTO? = null,
    val contrasena: String = "",
    val nombreError: String? = null,
    val apellidosError: String? = null,
    val emailError: String? = null,
    val telefonoError: String? = null,
    val contrasenaError: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)
