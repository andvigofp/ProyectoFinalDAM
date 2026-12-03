package com.example.helpdeskpro.viemodel.ustate

import com.example.helpdeskpro.modelo.AdminUsuarioDTO

/**
 * Estado observable de la pantalla de gestión de usuarios.
 *
 * @param usuarios usuarios disponibles para mostrar.
 * @param searchQuery texto usado para filtrar los usuarios.
 * @param isLoading indica si se están cargando o guardando usuarios.
 * @param errorMessage error producido durante la carga o el guardado.
 */
data class AdminUsuariosUiState(
    val usuarios: List<AdminUsuarioDTO> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val usuariosFiltrados: List<AdminUsuarioDTO>
        get() = usuarios
}
