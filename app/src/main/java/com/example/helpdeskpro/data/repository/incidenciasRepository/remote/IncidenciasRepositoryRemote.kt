package com.example.helpdeskpro.data.repository.incidenciasRepository.remote

import com.example.helpdeskpro.data.remote.CommentRequest
import com.example.helpdeskpro.data.remote.HelpdeskApi
import com.example.helpdeskpro.data.remote.IncidentRequest
import com.example.helpdeskpro.data.remote.apiCall
import com.example.helpdeskpro.data.remote.catalogKey
import com.example.helpdeskpro.data.remote.toDetail
import com.example.helpdeskpro.data.remote.toEmployeeDetail
import com.example.helpdeskpro.data.remote.toIncidentList
import com.example.helpdeskpro.data.remote.toRoleCode
import com.example.helpdeskpro.data.remote.toStateCode
import com.example.helpdeskpro.data.remote.toTechnicianList
import com.example.helpdeskpro.modelo.ComentarioIncidenciaDTO
import com.example.helpdeskpro.modelo.DetalleIncidenciaEmpleadoDTO
import com.example.helpdeskpro.modelo.DetalleIncidenciaTecnicoDTO
import com.example.helpdeskpro.modelo.HomeTecnicoDTO
import com.example.helpdeskpro.modelo.IncidenciaDTO
import com.example.helpdeskpro.modelo.NuevaIncidenciaDTO
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class IncidenciasRepositoryRemote(
    private val api: HelpdeskApi
) : com.example.helpdeskpro.data.repository.incidenciasRepository.IncidenciasRepository {
    /**
     * Obtiene del servidor las incidencias creadas por un empleado.
     *
     * @param userId identificador del empleado.
     * @param busqueda texto usado para filtrar los resultados.
     * @return incidencias del empleado convertidas al modelo de la aplicación.
     */
    override suspend fun obtenerIncidenciasEmpleado(
        userId: String,
        busqueda: String
    ): List<IncidenciaDTO> =
        apiCall {
            val employeeId = userId.toLongOrNull()
                ?: throw IllegalArgumentException("El identificador del empleado no es válido.")
            api.incidentsForUser(employeeId, busqueda).map { it.toIncidentList() }
        }

    /**
     * Obtiene del servidor las incidencias visibles para el técnico autenticado.
     *
     * @param userId identificador del técnico o administrador solicitante.
     * @param busqueda texto usado para filtrar los resultados.
     * @return incidencias convertidas al modelo mostrado en la lista del técnico.
     */
    override suspend fun obtenerIncidenciasTecnico(
        userId: String,
        busqueda: String
    ): List<HomeTecnicoDTO> =
        apiCall {
            val technicianId = userId.toLongOrNull()
                ?: throw IllegalArgumentException("El identificador del técnico no es válido.")
            val currentUser = api.currentUser()
            val incidents = if (currentUser.rolNombre.toRoleCode() == "ADMINISTRADOR") {
                api.incidents(busqueda)
            } else {
                if (currentUser.id != technicianId) {
                    throw IllegalArgumentException(
                        "El identificador no corresponde al técnico autenticado."
                    )
                }
                api.technicianIncidents(technicianId, busqueda)
            }
            incidents.map { it.toTechnicianList() }
        }

    /**
     * Obtiene en paralelo el detalle, los comentarios y el historial de la incidencia.
     *
     * @param incidenciaId identificador de la incidencia.
     * @return detalle completo para la vista de técnico o administración.
     */
    override suspend fun obtenerDetalle(incidenciaId: Long): DetalleIncidenciaTecnicoDTO =
        apiCall {
            coroutineScope {
                val detail = async { api.incident(incidenciaId) }
                val comments = async { api.comments(incidenciaId) }
                val history = async { api.history(incidenciaId) }
                detail.await().toDetail(comments.await(), history.await())
            }
        }

    /**
     * Obtiene el detalle, los comentarios y el historial para la vista del empleado.
     *
     * @param incidenciaId identificador de la incidencia.
     * @param userId identificador del empleado autenticado, si está disponible.
     * @return detalle adaptado a la vista del empleado.
     */
    override suspend fun obtenerDetalleEmpleado(
        incidenciaId: Long,
        userId: String?
    ): DetalleIncidenciaEmpleadoDTO = apiCall {
        coroutineScope {
            val detail = async { api.incident(incidenciaId) }
            val comments = async { api.comments(incidenciaId) }
            val history = async { api.history(incidenciaId) }
            detail.await().toEmployeeDetail(
                comments = comments.await(),
                history = history.await(),
                userId = userId?.toLongOrNull()
            )
        }
    }

    /**
     * Crea una incidencia en el servidor resolviendo los identificadores de catálogo.
     *
     * @param userId identificador del usuario creador.
     * @param datos datos introducidos para la nueva incidencia.
     * @return identificador asignado por el servidor.
     */
    override suspend fun crearIncidencia(userId: String, datos: NuevaIncidenciaDTO): Long =
        apiCall {
            val categories = api.catalog("categorias")
            val priorities = api.catalog("prioridades")
            val category = categories.firstOrNull {
                it.nombre.catalogKey() == datos.categoria.catalogKey()
            } ?: throw IllegalArgumentException("La categoría seleccionada no existe en el servidor.")
            val priority = priorities.firstOrNull {
                it.nombre.catalogKey() == datos.prioridad.catalogKey()
            } ?: throw IllegalArgumentException("La prioridad seleccionada no existe en el servidor.")
            api.createIncident(
                IncidentRequest(
                    titulo = datos.titulo,
                    descripcion = datos.descripcion,
                    usuarioId = userId.toLongOrNull(),
                    categoriaId = category.id,
                    prioridadId = priority.id
                )
            ).id
        }

    /**
     * Actualiza el estado de una incidencia usando el catálogo del servidor.
     *
     * @param incidenciaId identificador de la incidencia.
     * @param estado nombre del estado que se va a asignar.
     */
    override suspend fun actualizarEstado(incidenciaId: Long, estado: String) {
        apiCall {
            val normalizedState = estado.toStateCode()
            val state = api.catalog("estados").firstOrNull {
                it.nombre.toStateCode() == normalizedState
            } ?: throw IllegalArgumentException("El estado seleccionado no existe en el servidor.")
            api.updateIncidentState(incidenciaId, state.id)
        }
    }

    /**
     * Asigna un técnico a una incidencia en el servidor.
     *
     * @param incidenciaId identificador de la incidencia.
     * @param tecnicoId identificador del técnico.
     */
    override suspend fun asignarTecnico(incidenciaId: Long, tecnicoId: Long) {
        apiCall {
            api.assignTechnician(incidenciaId, tecnicoId)
        }
    }

    /**
     * Registra en el servidor la solución de una incidencia.
     *
     * @param incidenciaId identificador de la incidencia.
     * @param solucion texto de la solución aplicada.
     */
    override suspend fun registrarSolucion(incidenciaId: Long, solucion: String) {
        apiCall {
            api.registerSolution(
                incidenciaId,
                IncidentRequest(solucion = solucion)
            )
        }
    }

    /**
     * Envía un comentario al servidor y lo asocia a la incidencia.
     *
     * @param incidenciaId identificador de la incidencia.
     * @param comentario datos del comentario que se va a añadir.
     * @param userId identificador del usuario autor, si está disponible.
     */
    override suspend fun agregarComentario(
        incidenciaId: Long,
        comentario: ComentarioIncidenciaDTO,
        userId: String?
    ) {
        apiCall {
            val usuarioId = userId?.toLongOrNull()
                ?: if (userId == null) null else {
                    throw IllegalArgumentException("El identificador del usuario no es válido.")
                }
            api.addComment(
                CommentRequest(
                    mensaje = comentario.texto,
                    usuarioId = usuarioId,
                    incidenciaId = incidenciaId
                )
            )
        }
    }
}
