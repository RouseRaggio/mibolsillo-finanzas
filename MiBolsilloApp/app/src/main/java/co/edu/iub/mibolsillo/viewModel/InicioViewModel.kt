package co.edu.iub.mibolsillo.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.mibolsillo.data.local.SesionManager
import co.edu.iub.mibolsillo.domain.usecase.ObtenerResumenUseCase
import co.edu.iub.mibolsillo.ui.state.InicioUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InicioViewModel @Inject constructor(
    private val obtenerResumenUseCase: ObtenerResumenUseCase,
    private val sesion: SesionManager
) : ViewModel() {

    var uiState by mutableStateOf(InicioUiState())
        private set

    // GET /resumen. Se llama cada vez que la pantalla se muestra para tener datos al día
    fun cargar() {
        // Si ya hay datos se conservan en pantalla mientras se recargan
        uiState = uiState.copy(
            nombre = sesion.usuario?.nombre ?: "",
            cargando = uiState.resumen == null,
            error = null
        )
        viewModelScope.launch {
            try {
                val resumen = obtenerResumenUseCase()
                uiState = uiState.copy(cargando = false, resumen = resumen)
            } catch (e: Exception) {
                uiState = uiState.copy(cargando = false, error = mensajeError(e))
            }
        }
    }
}
