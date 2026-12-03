package com.example.helpdeskpro.viemodel.vm

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.helpdeskpro.data.repository.inmemoryRepository.InMemoryHelpdeskStore
import com.example.helpdeskpro.data.repository.perfilRepository.PerfilRepository
import com.example.helpdeskpro.data.repository.perfilRepository.inmemory.PerfilRepositoryInMemory
import com.example.helpdeskpro.R
import com.example.helpdeskpro.modelo.EditarPerfilDTO
import com.example.helpdeskpro.modelo.PerfilDTO
import com.example.helpdeskpro.viemodel.ustate.EditarPerfilUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Mantiene y valida los cambios del formulario de edición del perfil.
 *
 * @property uiState flujo observable del estado del formulario.
 * @param application aplicación Android usada para obtener recursos.
 * @param userId identificador del usuario cuyo perfil se edita.
 * @param perfilRepository repositorio que actualiza el perfil.
 */
class EditarPerfilViewModel(
    application: Application,
    val userId: String,
    private val perfilRepository: PerfilRepository =
        PerfilRepositoryInMemory(InMemoryHelpdeskStore())
) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(EditarPerfilUiState())
    val uiState: StateFlow<EditarPerfilUiState> = _uiState.asStateFlow()

    /**
     * Inicializa el formulario con el perfil seleccionado.
     *
     * @param perfil datos del perfil que se va a editar.
     */
    fun inicializar(perfil: PerfilDTO) {
        if (_uiState.value.perfil?.id != perfil.id) {
            _uiState.value = EditarPerfilUiState(perfil = perfil)
        }
    }

    /**
     * Actualiza el nombre del perfil.
     *
     * @param value nuevo nombre introducido.
     */
    fun onNombreChange(value: String) = actualizarPerfil { it.copy(nombre = value) }

    /**
     * Actualiza los apellidos del perfil.
     *
     * @param value nuevos apellidos introducidos.
     */
    fun onApellidosChange(value: String) = actualizarPerfil { it.copy(apellidos = value) }

    /**
     * Actualiza el correo electrónico del perfil.
     *
     * @param value nuevo correo introducido.
     */
    fun onEmailChange(value: String) = actualizarPerfil { it.copy(email = value) }

    /**
     * Actualiza el teléfono del perfil.
     *
     * @param value nuevo teléfono introducido.
     */
    fun onTelefonoChange(value: String) = actualizarPerfil { it.copy(telefono = value) }

    /**
     * Actualiza la contraseña y limpia los errores anteriores.
     *
     * @param value nueva contraseña introducida.
     */
    fun onContrasenaChange(value: String) {
        _uiState.update { it.copy(contrasena = value, contrasenaError = null, errorMessage = null) }
    }

    /**
     * Valida los campos y guarda el perfil si los datos son correctos.
     *
     * @param onDatosValidos acción ejecutada con los datos guardados correctamente.
     */
    fun guardarPerfil(onDatosValidos: (EditarPerfilDTO) -> Unit) {
        val state = _uiState.value
        val perfil = state.perfil ?: return
        val nombre = perfil.nombre.trim()
        val apellidos = perfil.apellidos.trim()
        val email = perfil.email.trim()
        val telefono = perfil.telefono.trim()
        val contrasena = state.contrasena

        val nombreError = if (nombre.isEmpty()) {
            getApplication<Application>().getString(R.string.error_name_required)
        } else null
        val apellidosError = if (apellidos.isEmpty()) {
            getApplication<Application>().getString(R.string.error_surnames_required)
        } else null
        val emailError = when {
            email.isEmpty() -> getApplication<Application>().getString(R.string.error_email_required)
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                getApplication<Application>().getString(R.string.error_email_invalid)
            else -> null
        }
        val telefonoError = if (telefono.isEmpty()) {
            getApplication<Application>().getString(R.string.error_phone_required)
        } else null
        val contrasenaError = if (contrasena.isNotEmpty() && contrasena.length < 6) {
            getApplication<Application>().getString(R.string.error_password_length)
        } else null

        _uiState.update {
            it.copy(
                perfil = perfil.copy(
                    nombre = nombre,
                    apellidos = apellidos,
                    email = email,
                    telefono = telefono
                ),
                nombreError = nombreError,
                apellidosError = apellidosError,
                emailError = emailError,
                telefonoError = telefonoError,
                contrasenaError = contrasenaError,
                errorMessage = null
            )
        }

        if (listOf(nombreError, apellidosError, emailError, telefonoError, contrasenaError)
                .all { it == null }
        ) {
            val datos = EditarPerfilDTO(
                    id = perfil.id,
                    nombre = nombre,
                    apellidos = apellidos,
                    email = email,
                    telefono = telefono,
                    contrasena = contrasena.takeIf { it.isNotBlank() }
                )
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                try {
                    val perfilActualizado = perfilRepository.actualizarPerfil(datos)
                    _uiState.update {
                        it.copy(perfil = perfilActualizado, isLoading = false, errorMessage = null)
                    }
                    onDatosValidos(datos)
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.message
                                ?: getApplication<Application>().getString(R.string.error_save_profile)
                        )
                    }
                }
            }
        }
    }

    /**
     * Aplica una transformación al perfil actual y limpia los errores de campo.
     *
     * @param transform transformación que produce el perfil actualizado.
     */
    private fun actualizarPerfil(transform: (PerfilDTO) -> PerfilDTO) {
        _uiState.update { state ->
            state.perfil?.let { perfil ->
                state.copy(
                    perfil = transform(perfil),
                    nombreError = null,
                    apellidosError = null,
                    emailError = null,
                    telefonoError = null,
                    errorMessage = null
                )
            } ?: state
        }
    }
}

/**
 * Crea instancias de [EditarPerfilViewModel] asociadas a un usuario.
 *
 * @param application aplicación Android asociada al ViewModel.
 * @param userId identificador del usuario cuyo perfil se edita.
 * @param perfilRepository repositorio que actualiza el perfil.
 */
class EditarPerfilViewModelFactory(
    private val application: Application,
    private val userId: String,
    private val perfilRepository: PerfilRepository =
        PerfilRepositoryInMemory(InMemoryHelpdeskStore())
) : ViewModelProvider.Factory {
    /**
     * Crea el ViewModel solicitado o falla si el tipo no está soportado.
     *
     * @param modelClass clase del ViewModel que se debe crear.
     * @return instancia del tipo solicitado.
     * @throws IllegalArgumentException si la clase no corresponde a este ViewModel.
     */
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EditarPerfilViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EditarPerfilViewModel(application, userId, perfilRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
