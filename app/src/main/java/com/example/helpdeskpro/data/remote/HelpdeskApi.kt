package com.example.helpdeskpro.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface HelpdeskApi {
    /**
     * Inicia sesión con las credenciales proporcionadas.
     *
     * @param request correo y contraseña de acceso.
     * @return token de sesión y datos del usuario autenticado.
     */
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<TokenResponse>

    /**
     * Registra una cuenta de usuario.
     *
     * @param request datos necesarios para crear la cuenta.
     * @return datos del usuario registrado.
     */
    @POST("api/auth/registro")
    suspend fun register(@Body request: RegisterRequest): UserResponse

    /**
     * Solicita el envío de un código para recuperar la contraseña.
     *
     * @param request correo electrónico asociado a la cuenta.
     * @return mensaje con el resultado de la solicitud.
     */
    @POST("api/auth/recuperar-contrasena")
    suspend fun requestPasswordRecovery(
        @Body request: PasswordRecoveryRequest
    ): MessageResponse

    /**
     * Cambia la contraseña usando el código de recuperación.
     *
     * @param request correo, código de verificación y nueva contraseña.
     * @return mensaje con el resultado del cambio.
     */
    @POST("api/auth/restablecer-contrasena")
    suspend fun resetPassword(
        @Body request: ResetPasswordRequest
    ): MessageResponse

    /**
     * Obtiene los datos de la cuenta autenticada.
     *
     * @return datos del usuario autenticado.
     */
    @GET("api/auth/me")
    suspend fun currentUser(): UserResponse

    /**
     * Actualiza el perfil de la cuenta autenticada.
     *
     * @param request nuevos datos del perfil.
     * @return datos actualizados del usuario.
     */
    @PUT("api/auth/me")
    suspend fun updateCurrentUser(@Body request: ProfileRequest): UserResponse

    /**
     * Busca incidencias disponibles para la administración.
     *
     * @param busqueda texto usado para filtrar los resultados.
     * @return incidencias que coinciden con la búsqueda.
     */
    @GET("api/incidencias")
    suspend fun incidents(
        @Query("busqueda") busqueda: String = ""
    ): List<IncidentResponse>

    /**
     * Obtiene las incidencias creadas por un usuario.
     *
     * @param userId identificador del usuario creador.
     * @param busqueda texto usado para filtrar los resultados.
     * @return incidencias del usuario que coinciden con la búsqueda.
     */
    @GET("api/incidencias/usuario/{userId}")
    suspend fun incidentsForUser(
        @Path("userId") userId: Long,
        @Query("busqueda") busqueda: String = ""
    ): List<IncidentResponse>

    /**
     * Obtiene las incidencias asignadas a un técnico.
     *
     * @param userId identificador del técnico.
     * @param busqueda texto usado para filtrar los resultados.
     * @return incidencias asignadas que coinciden con la búsqueda.
     */
    @GET("api/incidencias/tecnico/{userId}")
    suspend fun technicianIncidents(
        @Path("userId") userId: Long,
        @Query("busqueda") busqueda: String = ""
    ): List<IncidentResponse>

    /**
     * Obtiene una incidencia por su identificador.
     *
     * @param id identificador de la incidencia.
     * @return datos de la incidencia solicitada.
     */
    @GET("api/incidencias/{id}")
    suspend fun incident(@Path("id") id: Long): IncidentResponse

    /**
     * Registra una incidencia nueva.
     *
     * @param request datos de la incidencia que se va a crear.
     * @return incidencia creada.
     */
    @POST("api/incidencias")
    suspend fun createIncident(@Body request: IncidentRequest): IncidentResponse

    /**
     * Asigna un técnico a una incidencia.
     *
     * @param id identificador de la incidencia.
     * @param technicianId identificador del técnico asignado.
     * @return incidencia con la asignación actualizada.
     */
    @PUT("api/incidencias/{id}/asignar/{technicianId}")
    suspend fun assignTechnician(
        @Path("id") id: Long,
        @Path("technicianId") technicianId: Long
    ): IncidentResponse

    /**
     * Actualiza el estado de una incidencia.
     *
     * @param id identificador de la incidencia.
     * @param stateId identificador del nuevo estado.
     * @return incidencia con el estado actualizado.
     */
    @PUT("api/incidencias/{id}/estado/{stateId}")
    suspend fun updateIncidentState(
        @Path("id") id: Long,
        @Path("stateId") stateId: Long
    ): IncidentResponse

    /**
     * Registra la solución de una incidencia.
     *
     * @param id identificador de la incidencia.
     * @param request datos que contienen la solución.
     * @return incidencia con la solución registrada.
     */
    @PUT("api/incidencias/{id}/solucion")
    suspend fun registerSolution(
        @Path("id") id: Long,
        @Body request: IncidentRequest
    ): IncidentResponse

    /**
     * Obtiene los comentarios de una incidencia.
     *
     * @param incidentId identificador de la incidencia.
     * @return comentarios asociados a la incidencia.
     */
    @GET("api/comentarios/incidencia/{incidentId}")
    suspend fun comments(@Path("incidentId") incidentId: Long): List<CommentResponse>

    /**
     * Añade un comentario a una incidencia.
     *
     * @param request mensaje y datos de autoría del comentario.
     * @return comentario registrado.
     */
    @POST("api/comentarios")
    suspend fun addComment(@Body request: CommentRequest): CommentResponse

    /**
     * Obtiene el historial de movimientos de una incidencia.
     *
     * @param incidentId identificador de la incidencia.
     * @return movimientos registrados para la incidencia.
     */
    @GET("api/historial/incidencia/{incidentId}")
    suspend fun history(@Path("incidentId") incidentId: Long): List<HistoryResponse>

    /**
     * Busca usuarios.
     *
     * @param busqueda texto usado para filtrar los resultados.
     * @return usuarios que coinciden con la búsqueda.
     */
    @GET("api/usuarios")
    suspend fun users(@Query("busqueda") busqueda: String = ""): List<UserResponse>

    /**
     * Crea un usuario.
     *
     * @param request datos del usuario que se va a crear.
     * @return datos del usuario creado.
     */
    @POST("api/usuarios")
    suspend fun createUser(@Body request: UserRequest): UserResponse

    /**
     * Actualiza los datos de un usuario.
     *
     * @param id identificador del usuario que se va a actualizar.
     * @param request nuevos datos del usuario.
     * @return datos actualizados del usuario.
     */
    @PUT("api/usuarios/{id}")
    suspend fun updateUser(
        @Path("id") id: Long,
        @Body request: UserRequest
    ): UserResponse

    /**
     * Desactiva un usuario.
     *
     * @param id identificador del usuario que se va a desactivar.
     * @return respuesta HTTP de la operación.
     */
    @DELETE("api/usuarios/{id}")
    suspend fun deactivateUser(@Path("id") id: Long): Response<Unit>

    /**
     * Obtiene las opciones de un catálogo.
     *
     * @param catalog nombre del catálogo solicitado.
     * @return elementos disponibles en el catálogo.
     */
    @GET("api/catalogos/{catalog}")
    suspend fun catalog(@Path("catalog") catalog: String): List<CatalogItem>
}

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(
    val nombre: String,
    val apellidos: String,
    val email: String,
    val password: String,
    val telefono: String,
    val departamentoId: Long?
)
data class PasswordRecoveryRequest(val email: String)
data class ResetPasswordRequest(
    val email: String,
    val codigo: String,
    val nuevaContrasena: String
)
data class MessageResponse(val mensaje: String)
data class ProfileRequest(
    val nombre: String,
    val apellidos: String,
    val email: String,
    val telefono: String,
    val password: String?
)
data class TokenResponse(val token: String, val tipo: String?, val usuario: UserResponse)
data class CatalogItem(val id: Long, val nombre: String)
data class UserResponse(
    val id: Long,
    val nombre: String,
    val apellidos: String,
    val email: String,
    val telefono: String?,
    val activo: Boolean?,
    val rolId: Long,
    val rolNombre: String,
    val departamentoId: Long?,
    val departamentoNombre: String?,
    val fechaRegistro: String? = null
)
data class UserRequest(
    val nombre: String,
    val apellidos: String,
    val email: String,
    val password: String?,
    val telefono: String,
    val activo: Boolean,
    val rolId: Long,
    val departamentoId: Long?
)
data class IncidentResponse(
    val id: Long,
    val titulo: String,
    val descripcion: String,
    val solucion: String?,
    val fechaCreacion: String?,
    val fechaActualizacion: String? = null,
    val usuarioId: Long,
    val usuarioNombre: String,
    val departamentoNombre: String?,
    val tecnicoId: Long?,
    val tecnicoNombre: String?,
    val categoriaId: Long,
    val categoriaNombre: String,
    val prioridadId: Long,
    val prioridadNombre: String,
    val estadoId: Long,
    val estadoNombre: String
)
data class IncidentRequest(
    val titulo: String? = null,
    val descripcion: String? = null,
    val solucion: String? = null,
    val usuarioId: Long? = null,
    val categoriaId: Long? = null,
    val prioridadId: Long? = null,
    val estadoId: Long? = null
)
data class CommentRequest(
    val mensaje: String,
    val usuarioId: Long?,
    val incidenciaId: Long
)
data class CommentResponse(
    val mensaje: String,
    val fecha: String?,
    val usuarioId: Long? = null,
    val usuarioNombre: String
)
data class HistoryResponse(
    val accion: String,
    val fecha: String?,
    val usuarioId: Long? = null,
    val usuarioNombre: String? = null
)
data class ErrorResponse(val mensaje: String?, val error: String?)
