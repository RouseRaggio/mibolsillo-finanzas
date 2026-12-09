package co.edu.iub.mibolsillo.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.mibolsillo.domain.model.ConfirmacionGasto
import co.edu.iub.mibolsillo.domain.model.GastoDetectado
import co.edu.iub.mibolsillo.domain.usecase.ConfirmarDetectadoUseCase
import co.edu.iub.mibolsillo.domain.usecase.ConfirmarTodosUseCase
import co.edu.iub.mibolsillo.domain.usecase.IgnorarDetectadoUseCase
import co.edu.iub.mibolsillo.domain.usecase.ListarDetectadosUseCase
import co.edu.iub.mibolsillo.ui.state.DetectadosUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetectadosViewModel @Inject constructor(
    private val listarDetectadosUseCase: ListarDetectadosUseCase,
    private val confirmarDetectadoUseCase: ConfirmarDetectadoUseCase,
    private val ignorarDetectadoUseCase: IgnorarDetectadoUseCase,
    private val confirmarTodosUseCase: ConfirmarTodosUseCase
) : ViewModel() {

    var uiState by mutableStateOf(DetectadosUiState())
        private set

    // GET /sms/detectados (se traen todos y se filtran por estado en la pantalla)
    fun cargar() {
        uiState = uiState.copy(cargando = uiState.todos.isEmpty(), error = null)
        viewModelScope.launch {
            try {
                val lista = listarDetectadosUseCase(null)
                uiState = uiState.copy(cargando = false, todos = lista)
            } catch (e: Exception) {
                uiState = uiState.copy(cargando = false, error = textoErrorApi(e))
            }
        }
    }

    fun seleccionarEstado(estado: String) {
        uiState = uiState.copy(estado = estado, error = null, mensaje = null)
    }

    // POST /sms/detectados/{id}/confirmar con la categoría sugerida
    fun confirmar(gasto: GastoDetectado) {
        if (gasto.categoriaId == null) {
            uiState = uiState.copy(error = "Este gasto no tiene categoría sugerida. Toca Editar para elegirla", mensaje = null)
            return
        }
        ejecutar {
            confirmarDetectadoUseCase(
                gasto.id,
                ConfirmacionGasto(
                    monto = gasto.monto,
                    descripcion = gasto.comercio,
                    categoriaId = gasto.categoriaId,
                    fecha = gasto.fecha,
                    guardarRegla = false
                )
            )
            null
        }
    }

    // POST /sms/detectados/{id}/ignorar
    fun ignorar(gasto: GastoDetectado) {
        ejecutar {
            ignorarDetectadoUseCase(gasto.id)
            null
        }
    }

    // POST /sms/detectados/confirmar-todos
    fun confirmarTodos() {
        ejecutar {
            val cantidad = confirmarTodosUseCase()
            "Se registraron $cantidad gastos"
        }
    }

    // Ejecuta una acción, muestra su resultado y vuelve a cargar la lista
    private fun ejecutar(accion: suspend () -> String?) {
        if (uiState.procesando) return
        uiState = uiState.copy(procesando = true, error = null, mensaje = null)
        viewModelScope.launch {
            try {
                val mensaje = accion()
                val lista = listarDetectadosUseCase(null)
                uiState = uiState.copy(procesando = false, todos = lista, mensaje = mensaje)
            } catch (e: Exception) {
                uiState = uiState.copy(procesando = false, error = textoErrorApi(e))
            }
        }
    }
}
