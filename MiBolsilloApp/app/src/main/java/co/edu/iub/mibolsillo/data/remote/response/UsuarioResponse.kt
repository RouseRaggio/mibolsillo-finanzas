package co.edu.iub.mibolsillo.data.remote.response

import com.google.gson.annotations.SerializedName

data class UsuarioResponse(
    val id: Long,
    val nombre: String?,
    val correo: String?,
    val moneda: String?,
    val notificaciones: Boolean,
    @SerializedName("modo_oscuro") val modoOscuro: Boolean
)

data class AuthResponse(
    val token: String,
    val usuario: UsuarioResponse
)

data class MensajeResponse(
    val mensaje: String?
)
