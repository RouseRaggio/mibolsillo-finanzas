package co.edu.iub.mibolsillo.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.mibolsillo.domain.usecase.EliminarMovimientoUseCase
import co.edu.iub.mibolsillo.domain.usecase.ObtenerMovimientoUseCase
import co.edu.iub.mibolsillo.ui.state.MovimientoDetalleUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovimientoDetalleViewModel @Inject constructor(
    private val obtenerMovimientoUseCase: ObtenerMovimientoUseCase,
    private val eliminarMovimientoUseCase: EliminarMovimientoUseCase
) : ViewModel() {

    var uiState by mutableStateOf(MovimientoDetalleUiState())
        private set

    // GET /movimientos/{id}
    fun cargar(id: Long) {
        uiState = uiState.copy(cargando = uiState.movimiento == null, error = null)
        viewModelScope.launch {
            try {
                val movimiento = obtenerMovimientoUseCase(id)
                uiState = uiState.copy(cargando = false, movimiento = movimiento)
            } catch (e: Exception) {
                uiState = uiState.copy(cargando = false, error = mensajeError(e))
            }
        }
    }

    // DELETE /movimientos/{id}
    fun eliminar(id: Long, onEliminado: () -> Unit) {
        uiState = uiState.copy(eliminando = true, error = null)
        viewModelScope.launch {
            try {
                eliminarMovimientoUseCase(id)
                uiState = uiState.copy(eliminando = false)
                onEliminado()
            } catch (e: Exception) {
                uiState = uiState.copy(eliminando = false, error = mensajeError(e))
            }
        }
    }
}
