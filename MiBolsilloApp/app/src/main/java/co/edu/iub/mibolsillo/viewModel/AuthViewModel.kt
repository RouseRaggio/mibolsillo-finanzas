package co.edu.iub.mibolsillo.viewModel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.mibolsillo.data.local.SesionManager
import co.edu.iub.mibolsillo.domain.usecase.IniciarSesionUseCase
import co.edu.iub.mibolsillo.domain.usecase.RecuperarContrasenaUseCase
import co.edu.iub.mibolsillo.domain.usecase.RegistrarUseCase
import co.edu.iub.mibolsillo.ui.state.AuthUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val registrarUseCase: RegistrarUseCase,
    private val iniciarSesionUseCase: IniciarSesionUseCase,
    private val recuperarContrasenaUseCase: RecuperarContrasenaUseCase,
    private val sesion: SesionManager
) : ViewModel() {

    var uiState by mutableStateOf(AuthUiState())
        private set

    fun cambiarNombre(valor: String) {
        uiState = uiState.copy(nombre = valor, errorNombre = null, error = null)
    }

    fun cambiarCorreo(valor: String) {
        uiState = uiState.copy(correo = valor, errorCorreo = null, error = null, mensaje = null)
    }

    fun cambiarContrasena(valor: String) {
        uiState = uiState.copy(contrasena = valor, errorContrasena = null, error = null)
    }

    fun cambiarConfirmar(valor: String) {
        uiState = uiState.copy(confirmar = valor, errorConfirmar = null, error = null)
    }

    fun cambiarTerminos(valor: Boolean) {
        uiState = uiState.copy(terminos = valor, errorTerminos = null)
    }

    private fun correoValido(correo: String) =
        Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()

    // POST /auth/registro
    fun registrar(onExito: () -> Unit) {
        val s = uiState
        val errorNombre = if (s.nombre.isBlank()) "Escribe tu nombre" else null
        val errorCorreo = when {
            s.correo.isBlank() -> "Escribe tu correo"
            !correoValido(s.correo) -> "El correo no es válido"
            else -> null
        }
        val errorContrasena = when {
            s.contrasena.isEmpty() -> "Escribe una contraseña"
            s.contrasena.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
            else -> null
        }
        val errorConfirmar = if (s.confirmar != s.contrasena) "Las contraseñas no coinciden" else null
        val errorTerminos = if (!s.terminos) "Debes aceptar los términos y condiciones" else null

        if (listOf(errorNombre, errorCorreo, errorContrasena, errorConfirmar, errorTerminos).any { it != null }) {
            uiState = s.copy(
                errorNombre = errorNombre,
                errorCorreo = errorCorreo,
                errorContrasena = errorContrasena,
                errorConfirmar = errorConfirmar,
                errorTerminos = errorTerminos
            )
            return
        }

        uiState = s.copy(cargando = true, error = null)
        viewModelScope.launch {
            try {
                val resultado = registrarUseCase(s.nombre.trim(), s.correo.trim(), s.contrasena)
                sesion.iniciar(resultado.token, resultado.usuario)
                uiState = uiState.copy(cargando = false)
                onExito()
            } catch (e: Exception) {
                uiState = uiState.copy(cargando = false, error = mensajeError(e))
            }
        }
    }

    // POST /auth/login
    fun iniciarSesion(onExito: () -> Unit) {
        val s = uiState
        val errorCorreo = when {
            s.correo.isBlank() -> "Escribe tu correo"
            !correoValido(s.correo) -> "El correo no es válido"
            else -> null
        }
        val errorContrasena = if (s.contrasena.isEmpty()) "Escribe tu contraseña" else null
        if (errorCorreo != null || errorContrasena != null) {
            uiState = s.copy(errorCorreo = errorCorreo, errorContrasena = errorContrasena)
            return
        }

        uiState = s.copy(cargando = true, error = null)
        viewModelScope.launch {
            try {
                val resultado = iniciarSesionUseCase(s.correo.trim(), s.contrasena)
                sesion.iniciar(resultado.token, resultado.usuario)
                uiState = uiState.copy(cargando = false, contrasena = "")
                onExito()
            } catch (e: Exception) {
                uiState = uiState.copy(cargando = false, error = mensajeError(e))
            }
        }
    }

    // POST /auth/recuperar (simulado: el servidor no envía correo, solo responde un mensaje)
    fun recuperar() {
        val s = uiState
        val errorCorreo = when {
            s.correo.isBlank() -> "Escribe tu correo"
            !correoValido(s.correo) -> "El correo no es válido"
            else -> null
        }
        if (errorCorreo != null) {
            uiState = s.copy(errorCorreo = errorCorreo)
            return
        }

        uiState = s.copy(cargando = true, error = null, mensaje = null)
        viewModelScope.launch {
            try {
                val mensaje = recuperarContrasenaUseCase(s.correo.trim())
                uiState = uiState.copy(cargando = false, mensaje = mensaje)
            } catch (e: Exception) {
                uiState = uiState.copy(cargando = false, error = mensajeError(e))
            }
        }
    }
}
