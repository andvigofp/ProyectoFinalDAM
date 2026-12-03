package com.example.helpdeskpro.data.repository.adminRepository

import com.example.helpdeskpro.modelo.AdminUsuarioDTO
import com.example.helpdeskpro.modelo.HomeAdminDTO

interface AdministracionRepository {
    /**
     * Obtiene el recuento de incidencias por estado.
     *
     * @return resumen de incidencias para el panel de administración.
     */
    suspend fun obtenerResumen(): HomeAdminDTO

    /**
     * Busca usuarios para mostrarlos en la administración.
     *
     * @param busqueda texto opcional para filtrar los usuarios.
     * @return usuarios que coinciden con la búsqueda.
     */
    suspend fun obtenerUsuarios(busqueda: String = ""): List<AdminUsuarioDTO>

    /**
     * Crea o actualiza un usuario.
     *
     * @param usuario datos del usuario que se va a guardar.
     * @param password contraseña para el usuario, si se proporciona.
     * @return datos del usuario guardado.
     */
    suspend fun guardarUsuario(usuario: AdminUsuarioDTO, password: String? = null): AdminUsuarioDTO

    /**
     * Calcula el siguiente identificador disponible para un usuario.
     *
     * @return siguiente identificador de usuario.
     */
    fun siguienteUsuarioId(): Long
}
