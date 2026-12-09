package co.edu.iub.mibolsillo.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.mibolsillo.domain.model.ConfirmacionGasto
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.domain.usecase.ConfirmarDetectadoUseCase
import co.edu.iub.mibolsillo.domain.usecase.ListarCategoriasUseCase
import co.edu.iub.mibolsillo.domain.usecase.ObtenerDetectadoUseCase
import co.edu.iub.mibolsillo.ui.state.RevisarGastoUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RevisarGastoViewModel @Inject constructor(
    private val obtenerDetectadoUseCase: ObtenerDetectadoUseCase,
    private val listarCategoriasUseCase: ListarCategoriasUseCase,
    private val confirmarDetectadoUseCase: ConfirmarDetectadoUseCase
) : ViewModel() {

    var uiState by mutableStateOf(RevisarGastoUiState())
        private set

    // GET /sms/detectados/{id} y GET /categorias?tipo=GASTO
    fun cargar(detectadoId: Long) {
        uiState = RevisarGastoUiState(cargando = true)
        viewModelScope.launch {
            try {
                val detectado = obtenerDetectadoUseCase(detectadoId)
                val categorias = listarCategoriasUseCase(TipoMovimiento.GASTO)
                uiState = RevisarGastoUiState(
                    cargando = false,
                    detectado = detectado,
                    categorias = categorias,
                    categoriaId = detectado.categoriaId,
                    descripcion = formatoTitulo(detectado.comercio),
                    fecha = isoAFormulario(detectado.fecha)
                )
            } catch (e: Exception) {
                uiState = RevisarGastoUiState(cargando = false, error = textoErrorApi(e))
            }
        }
    }

    fun cambiarCategoria(id: Long) {
        uiState = uiState.copy(categoriaId = id, error = null)
    }

    fun cambiarDescripcion(texto: String) {
        uiState = uiState.copy(descripcion = texto, error = null)
    }

    fun cambiarFecha(texto: String) {
        uiState = uiState.copy(fecha = texto, error = null)
    }

    fun cambiarGuardarRegla(valor: Boolean) {
        uiState = uiState.copy(guardarRegla = valor)
    }

    // POST /sms/detectados/{id}/confirmar
    fun guardar(onGuardado: () -> Unit) {
        val detectado = uiState.detectado ?: return
        if (uiState.guardando) return

        val categoriaId = uiState.categoriaId
        if (categoriaId == null) {
            uiState = uiState.copy(error = "Elige una categoría")
            return
        }
        if (uiState.descripcion.isBlank()) {
            uiState = uiState.copy(error = "Escribe una descripción")
            return
        }
        val fechaIso = formularioAIso(uiState.fecha)
        if (fechaIso == null) {
            uiState = uiState.copy(error = "La fecha debe tener el formato dd/mm/aaaa hh:mm")
            return
        }

        uiState = uiState.copy(guardando = true, error = null)
        viewModelScope.launch {
            try {
                confirmarDetectadoUseCase(
                    detectado.id,
                    ConfirmacionGasto(
                        monto = detectado.monto,
                        descripcion = uiState.descripcion.trim(),
                        categoriaId = categoriaId,
                        fecha = fechaIso,
                        guardarRegla = uiState.guardarRegla
                    )
                )
                uiState = uiState.copy(guardando = false)
                onGuardado()
            } catch (e: Exception) {
                uiState = uiState.copy(guardando = false, error = textoErrorApi(e))
            }
        }
    }

    // "2026-12-09T12:41:00" -> "09/12/2026 12:41"
    private fun isoAFormulario(iso: String): String {
        val m = Regex("""(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})""").find(iso) ?: return iso
        val g = m.groupValues
        return "${g[3]}/${g[2]}/${g[1]} ${g[4]}:${g[5]}"
    }

    // "09/12/2026 12:41" -> "2026-12-09T12:41:00" (null si el texto no es una fecha válida)
    private fun formularioAIso(texto: String): String? {
        val m = Regex("""^\s*(\d{2})/(\d{2})/(\d{4})\s+(\d{2}):(\d{2})\s*$""").find(texto) ?: return null
        val g = m.groupValues
        val dia = g[1].toInt()
        val mes = g[2].toInt()
        val hora = g[4].toInt()
        val minuto = g[5].toInt()
        if (dia !in 1..31 || mes !in 1..12 || hora > 23 || minuto > 59) return null
        return "${g[3]}-${g[2]}-${g[1]}T${g[4]}:${g[5]}:00"
    }
}


// "SUPERMERCADO CENTRAL" -> "Supermercado Central"
private fun formatoTitulo(texto: String): String =
    texto.lowercase().split(" ").joinToString(" ") { palabra -> palabra.replaceFirstChar { it.uppercase() } }
