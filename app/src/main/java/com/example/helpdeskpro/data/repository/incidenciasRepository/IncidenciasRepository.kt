package com.example.helpdeskpro.data.repository.incidenciasRepository

import com.example.helpdeskpro.modelo.ComentarioIncidenciaDTO
import com.example.helpdeskpro.modelo.DetalleIncidenciaEmpleadoDTO
import com.example.helpdeskpro.modelo.DetalleIncidenciaTecnicoDTO
import com.example.helpdeskpro.modelo.HomeTecnicoDTO
import com.example.helpdeskpro.modelo.IncidenciaDTO
import com.example.helpdeskpro.modelo.NuevaIncidenciaDTO

interface IncidenciasRepository {
    /**
     * Obtiene las incidencias creadas por un empleado.
     *
     * @param userId identificador del empleado.
     * @param busqueda texto opcional para filtrar por título.
     * @return incidencias del empleado que coinciden con la búsqueda.
     */
    suspend fun obtenerIncidenciasEmpleado(
        userId: String,
        busqueda: String = ""
    ): List<IncidenciaDTO>

    /**
     * Obtiene las incidencias asignadas a un técnico.
     *
     * @param userId identificador del técnico.
     * @param busqueda texto opcional para filtrar las incidencias.
     * @return incidencias asignadas que coinciden con la búsqueda.
     */
    suspend fun obtenerIncidenciasTecnico(
        userId: String,
        busqueda: String = ""
    ): List<HomeTecnicoDTO>

    /**
     * Obtiene el detalle completo para la vista de técnico o administración.
     *
     * @param incidenciaId identificador de la incidencia.
     * @return detalle de la incidencia solicitada.
     */
    suspend fun obtenerDetalle(incidenciaId: Long): DetalleIncidenciaTecnicoDTO

    /**
     * Obtiene el detalle de una incidencia para mostrarlo al empleado.
     *
     * @param incidenciaId identificador de la incidencia.
     * @param userId identificador del empleado autenticado, si está disponible.
     * @return detalle de la incidencia visible para el empleado.
     */
    suspend fun obtenerDetalleEmpleado(
        incidenciaId: Long,
        userId: String? = null
    ): DetalleIncidenciaEmpleadoDTO

    /**
     * Crea una incidencia a nombre de un usuario.
     *
     * @param userId identificador del usuario creador.
     * @param datos título, descripción, categoría y prioridad de la incidencia.
     * @return identificador de la incidencia creada.
     */
    suspend fun crearIncidencia(userId: String, datos: NuevaIncidenciaDTO): Long

    /**
     * Cambia el estado de una incidencia.
     *
     * @param incidenciaId identificador de la incidencia.
     * @param estado nuevo estado que se asignará.
     */
    suspend fun actualizarEstado(incidenciaId: Long, estado: String)

    /**
     * Asigna un técnico a una incidencia.
     *
     * @param incidenciaId identificador de la incidencia.
     * @param tecnicoId identificador del técnico que se asignará.
     */
    suspend fun asignarTecnico(incidenciaId: Long, tecnicoId: Long)

    /**
     * Registra la solución de una incidencia.
     *
     * @param incidenciaId identificador de la incidencia.
     * @param solucion texto con la solución aplicada.
     */
    suspend fun registrarSolucion(incidenciaId: Long, solucion: String)

    /**
     * Añade un comentario a una incidencia.
     *
     * @param incidenciaId identificador de la incidencia.
     * @param comentario datos del comentario que se va a añadir.
     * @param userId identificador del usuario autor, si está disponible.
     */
    suspend fun agregarComentario(
        incidenciaId: Long,
        comentario: ComentarioIncidenciaDTO,
        userId: String? = null
    )
}
