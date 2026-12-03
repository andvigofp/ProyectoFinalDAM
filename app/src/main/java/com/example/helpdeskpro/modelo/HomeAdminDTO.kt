package com.example.helpdeskpro.modelo

import kotlinx.serialization.Serializable

/**
 * Recuento de incidencias por estado mostrado en el panel de administración.
 *
 * @param abiertas número de incidencias abiertas.
 * @param enProgreso número de incidencias en progreso.
 * @param resueltas número de incidencias resueltas.
 */
@Serializable
data class HomeAdminDTO(
    val abiertas: Int,
    val enProgreso: Int,
    val resueltas: Int
)
