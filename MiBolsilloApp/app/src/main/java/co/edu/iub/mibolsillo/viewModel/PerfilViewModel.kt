package co.edu.iub.mibolsillo.viewModel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.mibolsillo.data.local.SesionManager
import co.edu.iub.mibolsillo.domain.model.Usuario
import co.edu.iub.mibolsillo.domain.usecase.ActualizarPerfilUseCase
import co.edu.iub.mibolsillo.domain.usecase.ActualizarPreferenciasUseCase
import co.edu.iub.mibolsillo.domain.usecase.CambiarContrasenaUseCase
import co.edu.iub.mibolsillo.domain.usecase.CerrarSesionUseCase
import co.edu.iub.mibolsillo.ui.state.PerfilUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val actualizarPerfilUseCase: ActualizarPerfilUseCase,
    private val cambiarContrasenaUseCase: CambiarContrasenaUseCase,
    private val actualizarPreferenciasUseCase: ActualizarPreferenciasUseCase,
    private val cerrarSesionUseCase: CerrarSesionUseCase,
    private val sesion: SesionManager
) : ViewModel() {

    var uiState by mutableStateOf(PerfilUiState())
        private set

    // El usuario vive en SesionManager; al leerlo desde la pantalla ésta se actualiza sola
    val usuario: Usuario? get() = sesion.usuario

    // ---- Editar información personal
    fun iniciarEdicion() {
        uiState = PerfilUiState(nombre = usuario?.nombre ?: "", correo = usuario?.correo ?: "")
    }

    fun cambiarNombre(valor: String) {
        uiState = uiState.copy(nombre = valor, errorNombre = null, mensaje = null)
    }

    fun cambiarCorreo(valor: String) {
        uiState = uiState.copy(correo = valor, errorCorreo = null, mensaje = null)
    }

    // PUT /perfil
    fun guardarPerfil() {
        val s = uiState
        val errorNombre = if (s.nombre.isBlank()) "Escribe tu nombre" else null
        val errorCorreo = when {
            s.correo.isBlank() -> "Escribe tu correo"
            !Patterns.EMAIL_ADDRESS.matcher(s.correo.trim()).matches() -> "El correo no es válido"
            else -> null
        }
        if (errorNombre != null || errorCorreo != null) {
            uiState = s.copy(errorNombre = errorNombre, errorCorreo = errorCorreo)
            return
        }
        uiState = s.copy(guardando = true, error = null, mensaje = null)
        viewModelScope.launch {
            try {
                sesion.usuario = actualizarPerfilUseCase(s.nombre.trim(), s.correo.trim())
                uiState = uiState.copy(guardando = false, mensaje = "Información actualizada")
            } catch (e: Exception) {
                uiState = uiState.copy(guardando = false, error = mensajeError(e))
            }
        }
    }

    // ---- Cambiar contraseña
    fun iniciarCambioContrasena() {
        uiState = PerfilUiState()
    }

    fun cambiarActual(valor: String) {
        uiState = uiState.copy(actual = valor, errorActual = null, mensaje = null)
    }

    fun cambiarNueva(valor: String) {
        uiState = uiState.copy(nueva = valor, errorNueva = null, mensaje = null)
    }

    fun cambiarConfirmar(valor: String) {
        uiState = uiState.copy(confirmar = valor, errorConfirmar = null, mensaje = null)
    }

    // PUT /perfil/contrasena
    fun guardarContrasena() {
        val s = uiState
        val errorActual = if (s.actual.isEmpty()) "Escribe tu contraseña actual" else null
        val errorNueva = when {
            s.nueva.isEmpty() -> "Escribe la nueva contraseña"
            s.nueva.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
            else -> null
        }
        val errorConfirmar = if (s.confirmar != s.nueva) "Las contraseñas no coinciden" else null
        if (errorActual != null || errorNueva != null || errorConfirmar != null) {
            uiState = s.copy(errorActual = errorActual, errorNueva = errorNueva, errorConfirmar = errorConfirmar)
            return
        }
        uiState = s.copy(guardando = true, error = null, mensaje = null)
        viewModelScope.launch {
            try {
                val mensaje = cambiarContrasenaUseCase(s.actual, s.nueva)
                uiState = PerfilUiState(mensaje = mensaje.ifBlank { "Contraseña actualizada" })
            } catch (e: Exception) {
                uiState = uiState.copy(guardando = false, error = mensajeError(e))
            }
        }
    }

    // ---- Preferencias: PUT /perfil/preferencias
    fun cambiarNotificaciones(valor: Boolean) {
        val actual = usuario ?: return
        guardarPreferencias(actual, actual.copy(notificaciones = valor))
    }

    fun cambiarModoOscuro(valor: Boolean) {
        val actual = usuario ?: return
        guardarPreferencias(actual, actual.copy(modoOscuro = valor))
    }

    private fun guardarPreferencias(anterior: Usuario, nuevo: Usuario) {
        // Se muestra el cambio de inmediato; si el servidor falla se devuelve al valor anterior
        sesion.usuario = nuevo
        uiState = uiState.copy(error = null)
        viewModelScope.launch {
            try {
                sesion.usuario = actualizarPreferenciasUseCase(nuevo.notificaciones, nuevo.modoOscuro)
            } catch (e: Exception) {
                sesion.usuario = anterior
                uiState = uiState.copy(error = mensajeError(e))
            }
        }
    }

    // ---- Cerrar sesión: POST /auth/logout y se borra la sesión local
    fun cerrarSesion(onCerrada: () -> Unit) {
        viewModelScope.launch {
            try {
                cerrarSesionUseCase()
            } catch (e: Exception) {
                // Aunque el servidor no responda, la sesión local se cierra igual
            }
            sesion.cerrar()
            onCerrada()
        }
    }
}
