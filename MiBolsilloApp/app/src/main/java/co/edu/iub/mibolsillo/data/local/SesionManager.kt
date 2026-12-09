package co.edu.iub.mibolsillo.data.local

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import co.edu.iub.mibolsillo.domain.model.Usuario
import javax.inject.Inject
import javax.inject.Singleton

// Guarda la sesión solo en memoria: al cerrar la app hay que iniciar sesión otra vez
@Singleton
class SesionManager @Inject constructor() {

    var token: String? = null

    // Es estado de Compose para que el tema (modo oscuro) reaccione cuando cambia el usuario
    var usuario by mutableStateOf<Usuario?>(null)

    fun encabezado(): String = "Bearer $token"

    fun iniciar(token: String, usuario: Usuario) {
        this.token = token
        this.usuario = usuario
    }

    fun cerrar() {
        token = null
        usuario = null
    }
}
