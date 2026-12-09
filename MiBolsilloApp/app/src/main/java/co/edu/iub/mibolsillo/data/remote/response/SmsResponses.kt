package co.edu.iub.mibolsillo.data.remote.response

import com.google.gson.annotations.SerializedName

data class RemitenteResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("remitente") val remitente: String,
    @SerializedName("activo") val activo: Boolean
)

data class ConfigSmsResponse(
    @SerializedName("activa") val activa: Boolean,
    @SerializedName("modo") val modo: String,
    @SerializedName("remitentes") val remitentes: List<RemitenteResponse>?
)

data class DetectadoResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("banco") val banco: String?,
    @SerializedName("tipo_movimiento") val tipoMovimiento: String?,
    @SerializedName("monto") val monto: Long,
    @SerializedName("comercio") val comercio: String?,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("ultimos_digitos") val ultimosDigitos: String?,
    @SerializedName("estado") val estado: String,
    @SerializedName("categoria_id") val categoriaId: Long?,
    @SerializedName("categoria_nombre") val categoriaNombre: String?,
    @SerializedName("categoria_color") val categoriaColor: String?
)

// Solo interesa saber que se creó el movimiento; el resto de campos se ignora
data class MovimientoCreadoResponse(
    @SerializedName("id") val id: Long
)

data class ConfirmarTodosResponse(
    @SerializedName("registrados") val registrados: Int
)
