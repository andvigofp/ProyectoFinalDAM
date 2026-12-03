package com.example.helpdeskpro.modelo

/**
 * Datos de una incidencia tal y como se muestran al empleado que la creó.
 *
 * @param id identificador único de la incidencia.
 * @param titulo título de la incidencia.
 * @param descripcion descripción del problema comunicado.
 * @param estado estado actual de la incidencia.
 * @param comentarios comentarios visibles para el empleado.
 * @param historial movimientos de la incidencia mostrados al empleado.
 */
data class DetalleIncidenciaEmpleadoDTO(
    val id: Long,
    val titulo: String,
    val descripcion: String,
    val estado: String,
    val comentarios: List<ComentarioIncidenciaDTO> = emptyList(),
    val historial: List<HistorialIncidenciaDTO> = emptyList()
)
