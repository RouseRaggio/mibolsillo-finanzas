package co.edu.iub.mibolsillo.data.remote.request

import com.google.gson.annotations.SerializedName

data class PerfilRequest(
    val nombre: String,
    val correo: String
)

data class ContrasenaRequest(
    val actual: String,
    val nueva: String
)

data class PreferenciasRequest(
    val notificaciones: Boolean,
    @SerializedName("modo_oscuro") val modoOscuro: Boolean
)
