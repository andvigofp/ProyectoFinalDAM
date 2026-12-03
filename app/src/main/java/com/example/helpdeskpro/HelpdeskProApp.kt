package com.example.helpdeskpro

import android.app.Application
import com.example.helpdeskpro.data.remote.HelpdeskApiClient
import com.example.helpdeskpro.data.repository.adminRepository.AdministracionRepository
import com.example.helpdeskpro.data.repository.adminRepository.remote.AdministracionRepositoryRemote
import com.example.helpdeskpro.data.repository.authRepository.AuthRepository
import com.example.helpdeskpro.data.repository.authRepository.remote.AuthRepositoryRemote
import com.example.helpdeskpro.data.repository.incidenciasRepository.IncidenciasRepository
import com.example.helpdeskpro.data.repository.incidenciasRepository.remote.IncidenciasRepositoryRemote
import com.example.helpdeskpro.data.repository.perfilRepository.PerfilRepository
import com.example.helpdeskpro.data.repository.perfilRepository.remote.PerfilRepositoryRemote

/**
 * Punto de acceso global a la aplicación y a sus servicios REST.
 *
 * Mantiene una única instancia del cliente API y crea cada repositorio de forma
 * diferida, reutilizando la configuración y el almacenamiento del token.
 *
 * @property authRepository Repositorio para autenticación y gestión de sesiones.
 * @property incidenciasRepository Repositorio para consultar y gestionar incidencias.
 * @property perfilRepository Repositorio para consultar y actualizar el perfil.
 * @property administracionRepository Repositorio para las operaciones de administración.
 */
class HelpdeskProApp : Application() {
    /**
     * Cliente centralizado que configura la API y administra el token de autenticación.
     *
     * Se inicializa únicamente la primera vez que se necesita.
     */
    private val apiClient by lazy { HelpdeskApiClient(this) }

    /** Repositorio remoto para autenticación, registro y gestión de sesiones. */
    val authRepository: AuthRepository by lazy {
        AuthRepositoryRemote(apiClient.api, apiClient.tokenStore)
    }

    /** Repositorio remoto para consultar y gestionar las incidencias. */
    val incidenciasRepository: IncidenciasRepository by lazy {
        IncidenciasRepositoryRemote(apiClient.api)
    }

    /** Repositorio remoto para consultar y actualizar los datos del perfil. */
    val perfilRepository: PerfilRepository by lazy {
        PerfilRepositoryRemote(apiClient.api)
    }

    /** Repositorio remoto para las operaciones de administración. */
    val administracionRepository: AdministracionRepository by lazy {
        AdministracionRepositoryRemote(apiClient.api)
    }

    /**
     * Elimina el token almacenado para cerrar la sesión del usuario actual.
     *
     * No recibe parámetros y deja al cliente sin credenciales persistentes.
     */
    suspend fun cerrarSesion() = apiClient.tokenStore.clear()
}
