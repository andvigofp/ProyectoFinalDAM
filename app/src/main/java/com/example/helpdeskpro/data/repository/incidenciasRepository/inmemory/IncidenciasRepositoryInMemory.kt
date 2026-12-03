package com.example.helpdeskpro.data.repository.incidenciasRepository.inmemory

import com.example.helpdeskpro.data.repository.incidenciasRepository.IncidenciasRepository
import com.example.helpdeskpro.data.repository.inmemoryRepository.InMemoryHelpdeskStore
import com.example.helpdeskpro.modelo.ComentarioIncidenciaDTO
import com.example.helpdeskpro.modelo.DetalleIncidenciaEmpleadoDTO
import com.example.helpdeskpro.modelo.DetalleIncidenciaTecnicoDTO
import com.example.helpdeskpro.modelo.HomeTecnicoDTO
import com.example.helpdeskpro.modelo.IncidenciaDTO
import com.example.helpdeskpro.modelo.NuevaIncidenciaDTO
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class IncidenciasRepositoryInMemory(
    private val store: InMemoryHelpdeskStore
) : IncidenciasRepository {
    /**
     * Obtiene y filtra por título las incidencias creadas por un empleado.
     *
     * @param userId identificador del empleado.
     * @param busqueda texto usado para filtrar los títulos.
     * @return incidencias coincidentes ordenadas por título.
     */
    override suspend fun obtenerIncidenciasEmpleado(
        userId: String,
        busqueda: String
    ): List<IncidenciaDTO> {
        val id = userId.toLongOrNull() ?: return emptyList()
        return store.incidencias.values
            .filter { it.creadorId == id }
            .map { incidencia ->
                incidencia.detalle.toIncidenciaDTO()
            }
            .filter { normalizar(it.titulo).contains(normalizar(busqueda)) }
            .sortedBy { normalizar(it.titulo) }
    }

    /**
     * Obtiene y filtra por título las incidencias disponibles en el almacén.
     *
     * @param userId identificador del técnico solicitante.
     * @param busqueda texto usado para filtrar los títulos.
     * @return incidencias coincidentes ordenadas por título.
     */
    override suspend fun obtenerIncidenciasTecnico(
        userId: String,
        busqueda: String
    ): List<HomeTecnicoDTO> =
        store.incidencias.values
            .map { incidencia -> incidencia.detalle.toHomeTecnicoDTO() }
            .filter { normalizar(it.titulo).contains(normalizar(busqueda)) }
            .sortedBy { normalizar(it.titulo) }

    /**
     * Busca el detalle de una incidencia en el almacén.
     *
     * @param incidenciaId identificador de la incidencia.
     * @return detalle de la incidencia encontrada.
     * @throws NoSuchElementException si no existe la incidencia solicitada.
     */
    override suspend fun obtenerDetalle(incidenciaId: Long): DetalleIncidenciaTecnicoDTO =
        store.incidencias[incidenciaId]?.detalle
            ?: throw NoSuchElementException("No se encontró la incidencia solicitada.")

    /**
     * Obtiene los datos del detalle que se muestran al empleado.
     *
     * @param incidenciaId identificador de la incidencia.
     * @param userId identificador del empleado, si está disponible.
     * @return detalle adaptado a la vista del empleado.
     */
    override suspend fun obtenerDetalleEmpleado(
        incidenciaId: Long,
        userId: String?
    ): DetalleIncidenciaEmpleadoDTO {
        val detalle = obtenerDetalle(incidenciaId)
        return DetalleIncidenciaEmpleadoDTO(
            id = detalle.id,
            titulo = detalle.titulo,
            descripcion = detalle.descripcion,
            estado = detalle.estado,
            comentarios = detalle.comentarios,
            historial = detalle.historial
        )
    }

    /**
     * Crea una incidencia a partir de los datos del empleado y la guarda en memoria.
     *
     * @param userId identificador del usuario creador.
     * @param datos datos introducidos para la nueva incidencia.
     * @return identificador asignado a la incidencia.
     * @throws IllegalArgumentException si el identificador de usuario no es válido.
     * @throws NoSuchElementException si no existe el usuario creador.
     */
    override suspend fun crearIncidencia(userId: String, datos: NuevaIncidenciaDTO): Long {
        val creadorId = userId.toLongOrNull()
            ?: throw IllegalArgumentException("El identificador del usuario no es válido.")
        val creador = store.usuarios[creadorId]?.perfil
            ?: throw NoSuchElementException("No se encontró el usuario que crea la incidencia.")
        val id = store.siguienteIncidenciaId()
        val detalle = DetalleIncidenciaTecnicoDTO(
            id = id,
            titulo = datos.titulo.trim(),
            descripcion = datos.descripcion.trim(),
            estado = "ABIERTA",
            creador = "${creador.nombre} ${creador.apellidos}".trim(),
            departamento = creador.departamento,
            categoria = datos.categoria.trim(),
            prioridad = datos.prioridad.trim(),
            fechaCreacion = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        )
        store.agregarIncidencia(detalle, creadorId)
        store.agregarHistorial(id, "Incidencia creada.")
        return id
    }

    /**
     * Actualiza el estado de una incidencia y registra el cambio en su historial.
     *
     * @param incidenciaId identificador de la incidencia.
     * @param estado nuevo estado de la incidencia.
     * @throws NoSuchElementException si no existe la incidencia solicitada.
     */
    override suspend fun actualizarEstado(incidenciaId: Long, estado: String) {
        val incidencia = store.incidencias[incidenciaId]
            ?: throw NoSuchElementException("No se encontró la incidencia solicitada.")
        val nuevoEstado = estado.trim().uppercase(Locale.ROOT)
        incidencia.detalle = incidencia.detalle.copy(estado = nuevoEstado)
        store.agregarHistorial(incidenciaId, "Estado actualizado a $nuevoEstado.")
    }

    /**
     * Asigna el técnico indicado y registra la asignación en el historial.
     *
     * @param incidenciaId identificador de la incidencia.
     * @param tecnicoId identificador del técnico.
     * @throws NoSuchElementException si no existe la incidencia o el usuario indicado.
     */
    override suspend fun asignarTecnico(incidenciaId: Long, tecnicoId: Long) {
        val incidencia = store.incidencias[incidenciaId]
            ?: throw NoSuchElementException("No se encontró la incidencia solicitada.")
        val tecnico = store.usuarios[tecnicoId]?.perfil
            ?: throw NoSuchElementException("No se encontró el técnico seleccionado.")
        val nombre = "${tecnico.nombre} ${tecnico.apellidos}".trim()
        incidencia.detalle = incidencia.detalle.copy(tecnico = nombre)
        store.agregarHistorial(incidenciaId, "Incidencia asignada a $nombre")
    }

    /**
     * Marca la incidencia como resuelta y registra la solución en el historial.
     *
     * @param incidenciaId identificador de la incidencia.
     * @param solucion texto de la solución aplicada.
     * @throws NoSuchElementException si no existe la incidencia solicitada.
     */
    override suspend fun registrarSolucion(incidenciaId: Long, solucion: String) {
        val incidencia = store.incidencias[incidenciaId]
            ?: throw NoSuchElementException("No se encontró la incidencia solicitada.")
        incidencia.detalle = incidencia.detalle.copy(estado = "RESUELTA")
        store.agregarHistorial(incidenciaId, "Solución registrada: ${solucion.trim()}")
    }

    /**
     * Añade un comentario al detalle de la incidencia.
     *
     * @param incidenciaId identificador de la incidencia.
     * @param comentario comentario que se va a añadir.
     * @param userId identificador del usuario autor, si está disponible.
     */
    override suspend fun agregarComentario(
        incidenciaId: Long,
        comentario: ComentarioIncidenciaDTO,
        userId: String?
    ) {
        store.agregarComentario(incidenciaId, comentario)
    }

    /**
     * Convierte el detalle técnico al modelo de incidencia usado por el empleado.
     *
     * @return incidencia con los datos necesarios para la lista del empleado.
     */
    private fun DetalleIncidenciaTecnicoDTO.toIncidenciaDTO() = IncidenciaDTO(
        id = id,
        titulo = titulo,
        categoria = categoria,
        prioridad = prioridad,
        fecha = fechaCreacion,
        estado = estado
    )

    /**
     * Convierte el detalle al modelo de incidencia mostrado al técnico.
     *
     * @return incidencia con los datos necesarios para la lista del técnico.
     */
    private fun DetalleIncidenciaTecnicoDTO.toHomeTecnicoDTO() = HomeTecnicoDTO(
        id = id,
        titulo = titulo,
        categoria = categoria,
        prioridad = prioridad,
        fecha = fechaCreacion,
        estado = estado,
        creador = creador
    )

    /**
     * Normaliza texto para búsquedas sin distinguir mayúsculas ni tildes.
     *
     * @param texto texto que se va a normalizar.
     * @return texto en minúsculas, sin marcas diacríticas ni espacios extremos.
     */
    private fun normalizar(texto: String): String =
        java.text.Normalizer.normalize(texto.lowercase(Locale.ROOT), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .trim()
}
