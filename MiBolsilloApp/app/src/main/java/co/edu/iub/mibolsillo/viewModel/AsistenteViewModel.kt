package co.edu.iub.mibolsillo.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.mibolsillo.domain.model.MensajeChat
import co.edu.iub.mibolsillo.domain.usecase.BorrarHistorialUseCase
import co.edu.iub.mibolsillo.domain.usecase.DeshacerMovimientoUseCase
import co.edu.iub.mibolsillo.domain.usecase.EnviarMensajeUseCase
import co.edu.iub.mibolsillo.domain.usecase.ObtenerHistorialUseCase
import co.edu.iub.mibolsillo.ui.state.AsistenteUiState
import co.edu.iub.mibolsillo.ui.state.SUGERENCIAS_INICIALES
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AsistenteViewModel @Inject constructor(
    private val enviarMensajeUseCase: EnviarMensajeUseCase,
    private val obtenerHistorialUseCase: ObtenerHistorialUseCase,
    private val borrarHistorialUseCase: BorrarHistorialUseCase,
    private val deshacerMovimientoUseCase: DeshacerMovimientoUseCase
) : ViewModel() {

    var uiState by mutableStateOf(AsistenteUiState())
        private set

    // Los mensajes que solo existen en el teléfono (el que acaba de escribir el usuario, avisos de error)
    // usan ids negativos para no chocar con los del servidor
    private var siguienteIdLocal = -1L

    private fun mensajeLocal(rol: String, texto: String, movimientoId: Long? = null) =
        MensajeChat(siguienteIdLocal--, rol, texto, "", movimientoId)

    // GET /asistente/historial
    fun cargarHistorial() {
        if (uiState.enviando) return
        uiState = uiState.copy(cargandoHistorial = true)
        viewModelScope.launch {
            try {
                val historial = obtenerHistorialUseCase()
                uiState = uiState.copy(cargandoHistorial = false, mensajes = historial)
            } catch (e: Exception) {
                uiState = uiState.copy(
                    cargandoHistorial = false,
                    mensajes = uiState.mensajes + mensajeLocal("error", textoErrorApi(e))
                )
            }
        }
    }

    fun cambiarEntrada(texto: String) {
        uiState = uiState.copy(entrada = texto)
    }

    // POST /asistente/mensaje
    fun enviar(texto: String) {
        val mensaje = texto.trim()
        if (mensaje.isEmpty() || uiState.enviando) return

        uiState = uiState.copy(
            mensajes = uiState.mensajes + mensajeLocal("usuario", mensaje),
            entrada = "",
            enviando = true
        )
        viewModelScope.launch {
            try {
                val respuesta = enviarMensajeUseCase(mensaje)
                uiState = uiState.copy(
                    enviando = false,
                    mensajes = uiState.mensajes + mensajeLocal("asistente", respuesta.respuesta, respuesta.movimientoId),
                    sugerencias = respuesta.sugerencias.ifEmpty { SUGERENCIAS_INICIALES }
                )
            } catch (e: Exception) {
                // Si el servidor responde 503, textoErrorApi devuelve su "detail" (por ejemplo, falta la clave de Gemini)
                uiState = uiState.copy(
                    enviando = false,
                    mensajes = uiState.mensajes + mensajeLocal("error", textoErrorApi(e))
                )
            }
        }
    }

    // POST /asistente/deshacer/{movimiento_id}
    fun deshacer(mensaje: MensajeChat) {
        val movimientoId = mensaje.movimientoId ?: return
        viewModelScope.launch {
            try {
                deshacerMovimientoUseCase(movimientoId)
                val actualizados = uiState.mensajes.map {
                    if (it.id == mensaje.id) it.copy(movimientoId = null) else it
                }
                uiState = uiState.copy(
                    mensajes = actualizados + mensajeLocal("asistente", "Listo, deshice ese movimiento.")
                )
            } catch (e: Exception) {
                uiState = uiState.copy(mensajes = uiState.mensajes + mensajeLocal("error", textoErrorApi(e)))
            }
        }
    }

    // DELETE /asistente/historial
    fun borrarHistorial() {
        viewModelScope.launch {
            try {
                borrarHistorialUseCase()
                uiState = uiState.copy(mensajes = emptyList(), sugerencias = SUGERENCIAS_INICIALES)
            } catch (e: Exception) {
                uiState = uiState.copy(mensajes = uiState.mensajes + mensajeLocal("error", textoErrorApi(e)))
            }
        }
    }
}
