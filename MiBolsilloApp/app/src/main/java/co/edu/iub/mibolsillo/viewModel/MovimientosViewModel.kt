package co.edu.iub.mibolsillo.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.mibolsillo.domain.model.Movimiento
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.domain.usecase.ListarMovimientosUseCase
import co.edu.iub.mibolsillo.ui.state.MovimientosUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovimientosViewModel @Inject constructor(
    private val listarMovimientosUseCase: ListarMovimientosUseCase
) : ViewModel() {

    var uiState by mutableStateOf(MovimientosUiState())
        private set

    // GET /movimientos?tipo=&mes=2026-12
    fun cargar() {
        uiState = uiState.copy(cargando = true, error = null)
        val tipo = uiState.tipo
        val mes = uiState.mes
        viewModelScope.launch {
            try {
                val lista = listarMovimientosUseCase(tipo, null, mes.toString())
                // Si el usuario cambió de pestaña o de mes mientras cargaba, se descarta esta respuesta
                if (tipo == uiState.tipo && mes == uiState.mes) {
                    uiState = uiState.copy(cargando = false, movimientos = lista)
                }
            } catch (e: Exception) {
                uiState = uiState.copy(cargando = false, error = mensajeError(e))
            }
        }
    }

    fun cambiarTipo(tipo: TipoMovimiento?) {
        uiState = uiState.copy(tipo = tipo)
        cargar()
    }

    fun cambiarBusqueda(texto: String) {
        uiState = uiState.copy(busqueda = texto)
    }

    fun mesAnterior() {
        uiState = uiState.copy(mes = uiState.mes.minusMonths(1))
        cargar()
    }

    fun mesSiguiente() {
        uiState = uiState.copy(mes = uiState.mes.plusMonths(1))
        cargar()
    }

    // La búsqueda se hace sobre los movimientos ya cargados del mes
    fun visibles(): List<Movimiento> {
        val filtro = uiState.busqueda.trim()
        if (filtro.isEmpty()) return uiState.movimientos
        return uiState.movimientos.filter {
            it.descripcion.contains(filtro, ignoreCase = true) ||
                it.categoriaNombre.contains(filtro, ignoreCase = true)
        }
    }
}
