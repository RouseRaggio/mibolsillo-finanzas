package co.edu.iub.mibolsillo.data.remote.request

import com.google.gson.annotations.SerializedName

data class ConfigSmsRequest(
    @SerializedName("activa") val activa: Boolean,
    @SerializedName("modo") val modo: String
)

data class RemitenteRequest(
    @SerializedName("nombre") val nombre: String,
    @SerializedName("remitente") val remitente: String
)

data class RemitenteActivoRequest(
    @SerializedName("activo") val activo: Boolean
)

data class DetectadoRequest(
    @SerializedName("hash") val hash: String,
    @SerializedName("banco") val banco: String,
    @SerializedName("tipo_movimiento") val tipoMovimiento: String,
    @SerializedName("monto") val monto: Long,
    @SerializedName("comercio") val comercio: String,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("ultimos_digitos") val ultimosDigitos: String?
)

data class ConfirmarDetectadoRequest(
    @SerializedName("monto") val monto: Long,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("categoria_id") val categoriaId: Long?,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("guardar_regla") val guardarRegla: Boolean
)
