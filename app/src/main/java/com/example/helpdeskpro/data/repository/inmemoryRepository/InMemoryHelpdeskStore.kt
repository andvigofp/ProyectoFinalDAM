package com.example.helpdeskpro.data.repository.inmemoryRepository

import com.example.helpdeskpro.modelo.AdminUsuarioDTO
import com.example.helpdeskpro.modelo.ComentarioIncidenciaDTO
import com.example.helpdeskpro.modelo.DetalleIncidenciaTecnicoDTO
import com.example.helpdeskpro.modelo.HistorialIncidenciaDTO
import com.example.helpdeskpro.modelo.PerfilDTO

/**
 * Almacén compartido para que las implementaciones en memoria mantengan
 * coherentes los usuarios, perfiles e incidencias durante la ejecución.
 */
class InMemoryHelpdeskStore {
    data class Usuario(
        var perfil: PerfilDTO,
        var admin: AdminUsuarioDTO,
        var password: String
    )

    data class Incidencia(
        var detalle: DetalleIncidenciaTecnicoDTO,
        val creadorId: Long
    )

    val usuarios = linkedMapOf<Long, Usuario>()
    val incidencias = linkedMapOf<Long, Incidencia>()

    /**
     * Inicializa el almacén con cuentas e incidencias de ejemplo.
     */
    init {
        agregarUsuario(
            id = 1L,
            nombre = "Ana",
            apellidos = "Pérez",
            email = "ana@empresa.com",
            telefono = "600 123 456",
            rol = "EMPLEADO",
            departamento = "Ventas",
            password = "123456",
            miembroDesde = "01/09/2026",
            activo = true
        )
        agregarUsuario(
            id = 2L,
            nombre = "Luis",
            apellidos = "Gómez",
            email = "luis@empresa.com",
            telefono = "600 234 567",
            rol = "TECNICO",
            departamento = "Sistemas",
            password = "123456",
            miembroDesde = "01/09/2026",
            activo = true
        )
        agregarUsuario(
            id = 3L,
            nombre = "Marta",
            apellidos = "Díaz",
            email = "marta@empresa.com",
            telefono = "600 345 678",
            rol = "ADMINISTRADOR",
            departamento = "Dirección",
            password = "123456",
            miembroDesde = "01/09/2026",
            activo = true
        )
        agregarUsuario(
            id = 4L,
            nombre = "Pedro",
            apellidos = "Sanz",
            email = "pedro@empresa.com",
            telefono = "600 456 789",
            rol = "EMPLEADO",
            departamento = "RRHH",
            password = "123456",
            miembroDesde = "01/09/2026",
            activo = false
        )

        agregarIncidencia(
            DetalleIncidenciaTecnicoDTO(
                id = 1L,
                titulo = "No enciende el ordenador",
                descripcion = "El ordenador no arranca al pulsar el botón de encendido.",
                estado = "ABIERTA",
                creador = "Ana Pérez",
                departamento = "Ventas",
                categoria = "Hardware",
                prioridad = "Alta",
                fechaCreacion = "15/10/2026"
            ),
            creadorId = 1L
        )
        agregarIncidencia(
            DetalleIncidenciaTecnicoDTO(
                id = 2L,
                titulo = "VPN no conecta en casa",
                descripcion = "No se puede establecer la conexión VPN desde casa.",
                estado = "EN PROGRESO",
                creador = "Carlos Ruiz",
                departamento = "Sistemas",
                categoria = "Red",
                prioridad = "Media",
                fechaCreacion = "16/10/2026"
            ),
            creadorId = 2L
        )
    }

    /**
     * Añade un usuario al almacén y crea sus representaciones de perfil y administración.
     *
     * @param id identificador del usuario.
     * @param nombre nombre del usuario.
     * @param apellidos apellidos del usuario.
     * @param email correo electrónico del usuario.
     * @param telefono teléfono de contacto.
     * @param rol rol asignado al usuario.
     * @param departamento departamento al que pertenece.
     * @param password contraseña de la cuenta.
     * @param miembroDesde fecha de incorporación que se muestra en el perfil.
     * @param activo indica si la cuenta está activa.
     */
    fun agregarUsuario(
        id: Long,
        nombre: String,
        apellidos: String,
        email: String,
        telefono: String,
        rol: String,
        departamento: String,
        password: String,
        miembroDesde: String,
        activo: Boolean
    ) {
        val perfil = PerfilDTO(
            id = id,
            nombre = nombre,
            apellidos = apellidos,
            email = email,
            telefono = telefono,
            departamento = departamento,
            miembroDesde = miembroDesde,
            rol = rol
        )
        val admin = AdminUsuarioDTO(
            id = id,
            nombre = nombre,
            apellidos = apellidos,
            email = email,
            telefono = telefono,
            rol = rol,
            departamento = departamento,
            activo = activo
        )
        usuarios[id] = Usuario(perfil, admin, password)
    }

    /**
     * Añade una incidencia al almacén con el identificador de su creador.
     *
     * @param detalle datos de la incidencia.
     * @param creadorId identificador del usuario que creó la incidencia.
     */
    fun agregarIncidencia(detalle: DetalleIncidenciaTecnicoDTO, creadorId: Long) {
        incidencias[detalle.id] = Incidencia(detalle, creadorId)
    }

    /**
     * Calcula el siguiente identificador libre para un usuario.
     *
     * @return mayor identificador actual más uno, o uno si el almacén está vacío.
     */
    fun siguienteUsuarioId(): Long = (usuarios.keys.maxOrNull() ?: 0L) + 1L

    /**
     * Calcula el siguiente identificador libre para una incidencia.
     *
     * @return mayor identificador actual más uno, o uno si el almacén está vacío.
     */
    fun siguienteIncidenciaId(): Long = (incidencias.keys.maxOrNull() ?: 0L) + 1L

    /**
     * Añade un comentario al detalle de una incidencia existente.
     *
     * @param id identificador de la incidencia.
     * @param comentario comentario que se va a añadir.
     * @throws NoSuchElementException si no existe la incidencia.
     */
    fun agregarComentario(id: Long, comentario: ComentarioIncidenciaDTO) {
        val incidencia = incidencias[id]
            ?: throw NoSuchElementException("No se encontró la incidencia.")
        val detalle = incidencia.detalle
        incidencia.detalle = detalle.copy(comentarios = detalle.comentarios + comentario)
    }

    /**
     * Añade un movimiento fechado al historial de una incidencia existente.
     *
     * @param id identificador de la incidencia.
     * @param descripcion texto del movimiento que se va a registrar.
     * @throws NoSuchElementException si no existe la incidencia.
     */
    fun agregarHistorial(id: Long, descripcion: String) {
        val incidencia = incidencias[id]
            ?: throw NoSuchElementException("No se encontró la incidencia.")
        val detalle = incidencia.detalle
        incidencia.detalle = detalle.copy(
            historial = detalle.historial + HistorialIncidenciaDTO(
                fecha = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                    .format(java.util.Date()),
                descripcion = descripcion
            )
        )
    }
}
