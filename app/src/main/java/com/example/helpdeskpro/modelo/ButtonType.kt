package com.example.helpdeskpro.modelo

/**
 * Enumeración que define los distintos tipos de botón
 * utilizados en la interfaz de usuario.
 *
 *
 * Tipos disponibles:
 * - PRIMARY   → Botón principal de acción.
 * - SECONDARY → Acción alternativa.
 * - DANGER    → Acción destructiva o crítica (ej: eliminar).
 * - OUTLINE   → Botón con estilo contorneado.
 *
 * @Author Andrés
 */
enum class ButtonType { PRIMARY, SECONDARY, DANGER, OUTLINE }

/**
 * Modelo de datos que representa la configuración
 * de un botón en la interfaz de usuario.
 *
 * Se utiliza para construir componentes reutilizables
 * en Jetpack Compose, permitiendo definir:
 * - Texto del botón
 * - Tipo visual
 * - Estado habilitado o deshabilitado
 *
 * @Author Andrés
 * @param nombre identificador del recurso string que proporciona el texto del botón.
 *
 * @param type tipo de botón definido por [ButtonType], que determina su estilo visual.
 * @param enabled indica si el botón está habilitado para recibir interacciones.
 */
data class ButtonData(
    val nombre: Int,
    val type: ButtonType = ButtonType.PRIMARY,
    val enabled: Boolean = true
)
