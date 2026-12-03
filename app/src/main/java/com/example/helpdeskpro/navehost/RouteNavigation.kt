package com.example.helpdeskpro.navehost

import kotlinx.serialization.Serializable

/**
 * Rutas tipadas de navegación de HelpDesk Pro.
 * Las nuevas páginas se añadirán aquí como nuevos destinos.
 */
sealed interface RouteNavigation {

    /** Destino de inicio de sesión. */
    @Serializable object Login : RouteNavigation
    /** Destino para solicitar la recuperación de contraseña. */
    @Serializable object RecuperarContrasena : RouteNavigation
    /**
     * Destino para validar el código recibido y establecer una contraseña nueva.
     *
     * @param email correo asociado al proceso de restablecimiento.
     */
    @Serializable
    data class RestablecerContrasena(val email: String) : RouteNavigation
    /** Destino para registrar una cuenta. */
    @Serializable object CrearCuenta : RouteNavigation

    /**
     * Destino de la página principal del empleado.
     *
     * @param userId identificador del usuario autenticado.
     */
    @Serializable
    class HomeEmpleado(val userId: String) : RouteNavigation

    /**
     * Destino de la página principal del técnico.
     *
     * @param userId identificador del técnico autenticado.
     */
    @Serializable
    class HomeTecnico(val userId: String) : RouteNavigation

    /**
     * Destino del panel de administración.
     *
     * @param userId identificador del administrador autenticado.
     */
    @Serializable
    class HomeAdmin(val userId: String) : RouteNavigation

    /**
     * Destino del listado general de incidencias del administrador.
     *
     * @param userId identificador del administrador autenticado.
     */
    @Serializable
    class AdminIncidencias(val userId: String) : RouteNavigation

    /**
     * Destino del listado de usuarios de administración.
     *
     * @param userId identificador del administrador autenticado.
     */
    @Serializable
    class AdminUsuarios(val userId: String) : RouteNavigation

    /**
     * Destino del formulario de alta o edición de un usuario.
     *
     * @param userId identificador del administrador autenticado.
     * @param usuarioId identificador del usuario que se edita, o null para crear uno nuevo.
     */
    @Serializable
    class AdminUsuario(
        val userId: String,
        val usuarioId: Long? = null
    ) : RouteNavigation

    /**
     * Destino del formulario para crear una incidencia.
     *
     * @param userId identificador del usuario que crea la incidencia.
     */
    @Serializable
    class NuevaIncidencia(val userId: String) : RouteNavigation

    /**
     * Destino del detalle de una incidencia para el empleado que la creó.
     *
     * @param userId identificador del empleado autenticado.
     * @param incidenciaId identificador de la incidencia.
     */
    @Serializable
    data class DetalleIncidenciaEmpleado(
        val userId: String,
        val incidenciaId: Long
    ) : RouteNavigation

    /**
     * Destino del detalle de una incidencia seleccionada.
     *
     * @param userId identificador del usuario autenticado.
     * @param incidenciaId identificador de la incidencia.
     * @param titulo título de la incidencia.
     * @param categoria categoría de la incidencia.
     * @param prioridad prioridad de la incidencia.
     * @param fecha fecha de creación de la incidencia.
     * @param estado estado actual de la incidencia.
     * @param desdeHomeTecnico indica si el detalle se abrió desde el listado del técnico.
     * @param desdeHomeAdmin indica si el detalle se abrió desde el listado del administrador.
     */
    @Serializable
    class DetalleIncidenciaTecnico(
        val userId: String,
        val incidenciaId: Long,
        val titulo: String,
        val categoria: String,
        val prioridad: String,
        val fecha: String,
        val estado: String,
        val desdeHomeTecnico: Boolean = false,
        val desdeHomeAdmin: Boolean = false
    ) : RouteNavigation

    /**
     * Destino del perfil del usuario.
     *
     * @param userId identificador del usuario cuyo perfil se muestra.
     * @param esTecnico indica si el usuario tiene rol de técnico.
     * @param esAdmin indica si el usuario tiene rol de administrador.
     */
    @Serializable
    class Perfil(
        val userId: String,
        val esTecnico: Boolean = false,
        val esAdmin: Boolean = false
    ) : RouteNavigation

    /**
     * Destino común para editar los datos personales de cualquier tipo de usuario.
     *
     * @param userId identificador del usuario cuyo perfil se edita.
     * @param esTecnico indica si el usuario tiene rol de técnico.
     * @param esAdmin indica si el usuario tiene rol de administrador.
     */
    @Serializable
    class EditarPerfil(
        val userId: String,
        val esTecnico: Boolean = false,
        val esAdmin: Boolean = false
    ) : RouteNavigation

}
