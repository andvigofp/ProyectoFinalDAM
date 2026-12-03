package com.example.helpdeskpro.data.repository.perfilRepository

import com.example.helpdeskpro.modelo.EditarPerfilDTO
import com.example.helpdeskpro.modelo.PerfilDTO

interface PerfilRepository {
    /**
     * Obtiene el perfil de un usuario.
     *
     * @param userId identificador del usuario.
     * @return perfil del usuario solicitado.
     */
    suspend fun obtenerPerfil(userId: String): PerfilDTO

    /**
     * Actualiza los datos personales del perfil.
     *
     * @param datos nuevos datos del perfil.
     * @return perfil actualizado.
     */
    suspend fun actualizarPerfil(datos: EditarPerfilDTO): PerfilDTO
}
