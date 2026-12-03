package com.example.helpdeskpro.viemodel.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.helpdeskpro.data.repository.adminRepository.AdministracionRepository
import com.example.helpdeskpro.data.repository.adminRepository.inmemory.AdministracionRepositoryInMemory
import com.example.helpdeskpro.data.repository.inmemoryRepository.InMemoryHelpdeskStore
import com.example.helpdeskpro.R
import com.example.helpdeskpro.modelo.AdminUsuarioDTO
import com.example.helpdeskpro.viemodel.ustate.AdminUsuariosUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Gestiona la búsqueda, carga y guardado de usuarios de administración.
 *
 * @property uiState flujo observable del estado de la pantalla.
 * @param application aplicación Android usada para obtener recursos.
 * @param administracionRepository repositorio que proporciona y guarda usuarios.
 */
class AdminUsuariosViewModel(
    application: Application,
    private val administracionRepository: AdministracionRepository =
        AdministracionRepositoryInMemory(InMemoryHelpdeskStore())
) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(AdminUsuariosUiState())
    val uiState: StateFlow<AdminUsuariosUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    /**
     * Actualiza el texto de búsqueda y programa una carga con espera breve.
     *
     * @param query texto introducido para buscar usuarios.
     */
    fun onSearchQueryChange(query: String) {
        if (query == _uiState.value.searchQuery) return
        _uiState.update {
            it.copy(
                searchQuery = query,
                usuarios = emptyList(),
                isLoading = true,
                errorMessage = null
            )
        }
        cargarUsuarios(query, debounce = true)
    }

    /**
     * Carga los usuarios usando el texto de búsqueda actual.
     */
    fun cargarUsuarios() {
        cargarUsuarios(_uiState.value.searchQuery, debounce = false)
    }

    /**
     * Cancela la carga anterior y solicita usuarios al repositorio.
     *
     * @param busqueda texto usado para filtrar los usuarios.
     * @param debounce indica si se debe esperar antes de iniciar la carga.
     */
    private fun cargarUsuarios(busqueda: String, debounce: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (debounce) delay(300)
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                _uiState.update {
                    it.copy(
                        // Los administradores no se muestran: no se pueden editar desde aquí
                        usuarios = administracionRepository.obtenerUsuarios(busqueda)
                            .sinAdministradores(),
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: getApplication<Application>().getString(R.string.error_load_admin_users)
                    )
                }
            }
        }
    }

    /**
     * Guarda un usuario, actualiza el estado y ejecuta la acción de confirmación.
     *
     * @param usuario datos administrativos del usuario.
     * @param password contraseña para crear la cuenta o cambiarla, si se proporciona.
     * @param onGuardado acción ejecutada cuando el guardado termina correctamente.
     */
    fun guardarUsuario(
        usuario: AdminUsuarioDTO,
        password: String? = null,
        onGuardado: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                val usuarioGuardado = administracionRepository.guardarUsuario(usuario, password)
                _uiState.update { state ->
                    val existe = state.usuarios.any { it.id == usuarioGuardado.id }
                    val usuarios = if (existe) {
                        state.usuarios.map {
                            if (it.id == usuarioGuardado.id) usuarioGuardado else it
                        }
                    } else {
                        state.usuarios + usuarioGuardado
                    }
                    state.copy(usuarios = usuarios.sinAdministradores(), errorMessage = null)
                }
                onGuardado()
                cargarUsuarios()
            } catch (exception: kotlinx.coroutines.CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = exception.message
                            ?: getApplication<Application>().getString(R.string.error_save_admin_user)
                    )
                }
            }
        }
    }

    /**
     * Obtiene del repositorio el siguiente identificador disponible.
     *
     * @return siguiente identificador de usuario.
     */
    fun siguienteId(): Long = administracionRepository.siguienteUsuarioId()

    /**
     * Quita de la lista a los usuarios con rol de administrador.
     *
     * @return lista que contiene únicamente usuarios que no son administradores.
     */
    private fun List<AdminUsuarioDTO>.sinAdministradores(): List<AdminUsuarioDTO> =
        filter { it.rol != "ADMINISTRADOR" }
}

/**
 * Crea instancias de [AdminUsuariosViewModel].
 *
 * @param application aplicación Android asociada al ViewModel.
 * @param administracionRepository repositorio que proporciona y guarda usuarios.
 */
class AdminUsuariosViewModelFactory(
    private val application: Application,
    private val administracionRepository: AdministracionRepository =
        AdministracionRepositoryInMemory(InMemoryHelpdeskStore())
) : ViewModelProvider.Factory {
    /**
     * Crea el ViewModel solicitado o falla si el tipo no está soportado.
     *
     * @param modelClass clase del ViewModel que se debe crear.
     * @return instancia del tipo solicitado.
     * @throws IllegalArgumentException si la clase no corresponde a este ViewModel.
     */
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminUsuariosViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AdminUsuariosViewModel(application, administracionRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
