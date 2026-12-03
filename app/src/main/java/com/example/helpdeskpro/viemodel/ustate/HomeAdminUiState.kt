package com.example.helpdeskpro.viemodel.ustate

import com.example.helpdeskpro.modelo.HomeAdminDTO

/**
 * Estado observable del panel de administración.
 *
 * @param resumen recuento de incidencias por estado, si ya se ha cargado.
 * @param isLoading indica si se está cargando el resumen.
 * @param errorMessage error producido al cargar el resumen.
 */
data class HomeAdminUiState(
    val resumen: HomeAdminDTO? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
