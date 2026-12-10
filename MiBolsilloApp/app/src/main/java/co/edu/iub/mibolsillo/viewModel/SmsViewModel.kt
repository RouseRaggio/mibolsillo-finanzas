package co.edu.iub.mibolsillo.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.mibolsillo.data.sms.LectorSms
import co.edu.iub.mibolsillo.domain.model.Remitente
import co.edu.iub.mibolsillo.domain.usecase.AgregarRemitenteUseCase
import co.edu.iub.mibolsillo.domain.usecase.CambiarRemitenteUseCase
import co.edu.iub.mibolsillo.domain.usecase.EliminarRemitenteUseCase
import co.edu.iub.mibolsillo.domain.usecase.GuardarConfigSmsUseCase
import co.edu.iub.mibolsillo.domain.usecase.ObtenerConfigSmsUseCase
import co.edu.iub.mibolsillo.ui.state.SmsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SmsViewModel @Inject constructor(
    private val obtenerConfigSmsUseCase: ObtenerConfigSmsUseCase,
    private val guardarConfigSmsUseCase: GuardarConfigSmsUseCase,
    private val cambiarRemitenteUseCase: CambiarRemitenteUseCase,
    private val agregarRemitenteUseCase: AgregarRemitenteUseCase,
    private val eliminarRemitenteUseCase: EliminarRemitenteUseCase,
    private val lectorSms: LectorSms
) : ViewModel() {

    var uiState by mutableStateOf(SmsUiState())
        private set

    // GET /sms/config
    fun cargarConfig() {
        uiState = uiState.copy(cargando = true, error = null)
        viewModelScope.launch {
            try {
                val config = obtenerConfigSmsUseCase()
                uiState = uiState.copy(cargando = false, config = config)
            } catch (e: Exception) {
                uiState = uiState.copy(cargando = false, error = textoErrorApi(e))
            }
        }
    }

    // PUT /sms/config con el interruptor "Lectura automática"
    fun cambiarActiva(activa: Boolean) {
        val config = uiState.config ?: return
        guardarConfig(activa, config.modo)
    }

    // PUT /sms/config con la opción "Pedirme confirmación" / "Registrar automáticamente"
    fun cambiarModo(modo: String) {
        val config = uiState.config ?: return
        if (config.modo == modo) return
        guardarConfig(config.activa, modo)
    }

    private fun guardarConfig(activa: Boolean, modo: String) {
        uiState = uiState.copy(error = null)
        viewModelScope.launch {
            try {
                val nueva = guardarConfigSmsUseCase(activa, modo)
                uiState = uiState.copy(config = nueva)
            } catch (e: Exception) {
                uiState = uiState.copy(error = textoErrorApi(e))
            }
        }
    }

    // PUT /sms/remitentes/{id}
    fun cambiarRemitente(remitente: Remitente, activo: Boolean) {
        uiState = uiState.copy(error = null)
        viewModelScope.launch {
            try {
                val nuevo = cambiarRemitenteUseCase(remitente.id, activo)
                val config = uiState.config
                if (config != null) {
                    val lista = config.remitentes.map { if (it.id == nuevo.id) nuevo else it }
                    uiState = uiState.copy(config = config.copy(remitentes = lista))
                }
            } catch (e: Exception) {
                uiState = uiState.copy(error = textoErrorApi(e))
            }
        }
    }

    // POST /sms/remitentes
    // onAgregado se llama solo si el servidor lo guardó (la pantalla limpia el formulario)
    fun agregarRemitente(nombre: String, numero: String, onAgregado: () -> Unit = {}) {
        val numeroLimpio = numero.replace(" ", "")
        if (nombre.isBlank() || numeroLimpio.isBlank()) {
            uiState = uiState.copy(error = "Escribe el nombre y el número del remitente", mensaje = null)
            return
        }
        uiState = uiState.copy(error = null, mensaje = null)
        viewModelScope.launch {
            try {
                val nuevo = agregarRemitenteUseCase(nombre.trim(), numeroLimpio)
                val config = uiState.config
                if (config != null) {
                    uiState = uiState.copy(
                        config = config.copy(remitentes = config.remitentes + nuevo),
                        mensaje = "Se agregó ${nuevo.nombre} (${nuevo.remitente})"
                    )
                }
                onAgregado()
            } catch (e: Exception) {
                uiState = uiState.copy(error = textoErrorApi(e))
            }
        }
    }

    // DELETE /sms/remitentes/{id}
    fun eliminarRemitente(remitente: Remitente) {
        uiState = uiState.copy(error = null, mensaje = null)
        viewModelScope.launch {
            try {
                eliminarRemitenteUseCase(remitente.id)
                val config = uiState.config
                if (config != null) {
                    uiState = uiState.copy(
                        config = config.copy(remitentes = config.remitentes.filter { it.id != remitente.id }),
                        mensaje = "Se eliminó ${remitente.nombre}"
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(error = textoErrorApi(e))
            }
        }
    }

    // Lee los SMS de los últimos 30 días y envía las compras al servidor
    fun importar() {
        uiState = uiState.copy(importando = true, error = null, mensaje = null)
        viewModelScope.launch {
            try {
                val cantidad = lectorSms.importarRecientes()
                val texto = if (cantidad == 0) {
                    "No encontramos compras nuevas en tus SMS"
                } else {
                    "Se revisaron $cantidad compras. Míralas en Gastos detectados"
                }
                uiState = uiState.copy(importando = false, mensaje = texto)
            } catch (e: Exception) {
                uiState = uiState.copy(importando = false, error = textoErrorApi(e))
            }
        }
    }

    // Se llama cuando el usuario concedió los permisos: activa la lectura, importa y avisa a la pantalla
    fun activarYImportar(onActivado: () -> Unit) {
        uiState = uiState.copy(activando = true, error = null, permisoDenegado = false)
        viewModelScope.launch {
            try {
                val actual = obtenerConfigSmsUseCase()
                val nueva = guardarConfigSmsUseCase(true, actual.modo)
                uiState = uiState.copy(config = nueva)
                try {
                    lectorSms.importarRecientes()
                } catch (e: Exception) {
                    // Si la importación falla, la lectura automática igual queda activa
                }
                uiState = uiState.copy(activando = false)
                onActivado()
            } catch (e: Exception) {
                uiState = uiState.copy(activando = false, error = textoErrorApi(e))
            }
        }
    }

    // El usuario negó los permisos: la app sigue funcionando con registro manual
    fun permisoDenegado() {
        uiState = uiState.copy(permisoDenegado = true)
    }

    fun limpiarAvisos() {
        uiState = uiState.copy(error = null, mensaje = null)
    }
}
