package com.example.helpdeskpro.data.repository.perfilRepository.remote

import com.example.helpdeskpro.data.remote.HelpdeskApi
import com.example.helpdeskpro.data.remote.ProfileRequest
import com.example.helpdeskpro.data.remote.apiCall
import com.example.helpdeskpro.data.remote.toPerfil
import com.example.helpdeskpro.modelo.EditarPerfilDTO
import com.example.helpdeskpro.modelo.PerfilDTO

class PerfilRepositoryRemote(
    private val api: HelpdeskApi
) : com.example.helpdeskpro.data.repository.perfilRepository.PerfilRepository {
    /**
     * Obtiene el perfil autenticado y comprueba que corresponda al usuario solicitado.
     *
     * @param userId identificador del usuario cuyo perfil se solicita.
     * @return perfil del usuario autenticado.
     */
    override suspend fun obtenerPerfil(userId: String): PerfilDTO = apiCall {
        val user = api.currentUser()
        if (user.id.toString() != userId) {
            throw IllegalArgumentException("El perfil solicitado no corresponde al usuario autenticado.")
        }
        user.toPerfil()
    }

    /**
     * Actualiza el perfil autenticado en el servidor.
     *
     * @param datos nuevos datos personales y contraseña opcional.
     * @return perfil actualizado.
     */
    override suspend fun actualizarPerfil(datos: EditarPerfilDTO): PerfilDTO = apiCall {
        val updated = api.updateCurrentUser(
            ProfileRequest(
                nombre = datos.nombre,
                apellidos = datos.apellidos,
                email = datos.email,
                telefono = datos.telefono,
                password = datos.contrasena
            )
        )
        if (updated.id != datos.id) {
            throw IllegalArgumentException("El servidor devolvió un perfil distinto al solicitado.")
        }
        updated.toPerfil()
    }
}
