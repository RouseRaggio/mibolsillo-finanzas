package co.edu.iub.mibolsillo.data.remote.request


data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val contrasena: String
)

data class LoginRequest(
    val correo: String,
    val contrasena: String
)

data class RecuperarRequest(
    val correo: String
)
