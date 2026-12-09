package co.edu.iub.mibolsillo.ui.state

// Estado de las tres pantallas del perfil: principal, editar información y cambiar contraseña
data class PerfilUiState(
    val nombre: String = "",
    val correo: String = "",
    val actual: String = "",
    val nueva: String = "",
    val confirmar: String = "",
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorActual: String? = null,
    val errorNueva: String? = null,
    val errorConfirmar: String? = null,
    val guardando: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null
)
