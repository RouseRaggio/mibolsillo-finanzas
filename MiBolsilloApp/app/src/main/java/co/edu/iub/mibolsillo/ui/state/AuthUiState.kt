package co.edu.iub.mibolsillo.ui.state

// Estado de las pantallas de registro, inicio de sesión y recuperar contraseña
data class AuthUiState(
    val nombre: String = "",
    val correo: String = "",
    val contrasena: String = "",
    val confirmar: String = "",
    val terminos: Boolean = false,
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorContrasena: String? = null,
    val errorConfirmar: String? = null,
    val errorTerminos: String? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null
)
