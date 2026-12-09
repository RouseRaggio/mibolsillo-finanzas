package co.edu.iub.mibolsillo.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.mibolsillo.domain.usecase.ObtenerReporteUseCase
import co.edu.iub.mibolsillo.ui.state.ReportesUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportesViewModel @Inject constructor(
    private val obtenerReporteUseCase: ObtenerReporteUseCase
) : ViewModel() {

    var uiState by mutableStateOf(ReportesUiState())
        private set

    // GET /reportes?periodo=SEMANA|MES|ANIO
    fun cargar() {
        uiState = uiState.copy(cargando = uiState.reporte == null, error = null)
        val periodo = uiState.periodo
        viewModelScope.launch {
            try {
                val reporte = obtenerReporteUseCase(periodo)
                if (periodo == uiState.periodo) {
                    uiState = uiState.copy(cargando = false, reporte = reporte)
                }
            } catch (e: Exception) {
                uiState = uiState.copy(cargando = false, error = mensajeError(e))
            }
        }
    }

    fun cambiarPeriodo(periodo: String) {
        uiState = uiState.copy(periodo = periodo)
        cargar()
    }
}
