package co.edu.iub.mibolsillo.data.remote.response

import com.google.gson.annotations.SerializedName

data class MensajeChatResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("rol") val rol: String,
    @SerializedName("texto") val texto: String,
    @SerializedName("fecha") val fecha: String?,
    @SerializedName("movimiento_id") val movimientoId: Long?
)

data class RespuestaAsistenteResponse(
    @SerializedName("respuesta") val respuesta: String,
    @SerializedName("movimiento_id") val movimientoId: Long?,
    @SerializedName("sugerencias") val sugerencias: List<String>?
)
