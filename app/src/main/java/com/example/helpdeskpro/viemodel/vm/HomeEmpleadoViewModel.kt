package com.example.helpdeskpro.viemodel.vm


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.helpdeskpro.data.repository.incidenciasRepository.IncidenciasRepository
import com.example.helpdeskpro.data.repository.incidenciasRepository.inmemory.IncidenciasRepositoryInMemory
import com.example.helpdeskpro.data.repository.inmemoryRepository.InMemoryHelpdeskStore
import com.example.helpdeskpro.R
import com.example.helpdeskpro.viemodel.ustate.HomeEmpleadoUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Mantiene el estado y la carga de incidencias del empleado.
 *
 * @property uiState flujo observable del estado de la pantalla.
 * @param application aplicación Android usada para obtener recursos.
 * @param userId identificador del empleado.
 * @param incidenciasRepository repositorio que proporciona las incidencias.
 */
class HomeEmpleadoViewModel(
    application: Application,
    val userId: String,
    private val incidenciasRepository: IncidenciasRepository =
        IncidenciasRepositoryInMemory(InMemoryHelpdeskStore())
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(HomeEmpleadoUiState())
    val uiState: StateFlow<HomeEmpleadoUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    /**
     * Actualiza el texto de búsqueda y programa una carga con espera breve.
     *
     * @param query texto introducido para buscar incidencias.
     */
    fun onSearchQueryChange(query: String) {
        if (query == _uiState.value.searchQuery) return
        _uiState.update {
            it.copy(
                searchQuery = query,
                incidencias = emptyList(),
                isLoading = true,
                errorMessage = null
            )
        }
        cargarIncidencias(query, debounce = true)
    }

    /**
     * Carga las incidencias del empleado desde el repositorio.
     * Evita lanzar varias cargas simultáneas.
     */
    fun cargarIncidencias() {
        cargarIncidencias(_uiState.value.searchQuery, debounce = false)
    }

    /**
     * Cancela la carga anterior y solicita las incidencias al repositorio.
     *
     * @param busqueda texto usado para filtrar las incidencias.
     * @param debounce indica si se debe esperar antes de iniciar la carga.
     */
    private fun cargarIncidencias(busqueda: String, debounce: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (debounce) delay(300)
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val incidencias = incidenciasRepository.obtenerIncidenciasEmpleado(userId, busqueda)

                _uiState.update {
                    it.copy(
                        incidencias = incidencias,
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
                            ?: getApplication<Application>()
                                .getString(R.string.error_load_incidents)
                    )
                }
            }
        }
    }

    /**
     * Elimina el mensaje de error actual.
     */
    fun limpiarError() {
        _uiState.update {
            it.copy(errorMessage = null)
        }
    }
}

/**
 * Crea instancias de [HomeEmpleadoViewModel] asociadas a un usuario.
 *
 * @param application aplicación Android asociada al ViewModel.
 * @param userId identificador del empleado.
 * @param incidenciasRepository repositorio que proporciona las incidencias.
 */
class HomeEmpleadoViewModelFactory(
    private val application: Application,
    private val userId: String,
    private val incidenciasRepository: IncidenciasRepository =
        IncidenciasRepositoryInMemory(InMemoryHelpdeskStore())
) : ViewModelProvider.Factory {

    /**
     * Crea el ViewModel solicitado o falla si el tipo no está soportado.
     *
     * @param modelClass clase del ViewModel que se debe crear.
     * @return instancia del tipo solicitado.
     * @throws IllegalArgumentException si la clase no corresponde a este ViewModel.
     */
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeEmpleadoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeEmpleadoViewModel(
                application = application,
                userId = userId,
                incidenciasRepository = incidenciasRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}