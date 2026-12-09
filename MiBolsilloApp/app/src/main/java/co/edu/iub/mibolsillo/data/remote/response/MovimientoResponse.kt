package co.edu.iub.mibolsillo.data.remote.response

import com.google.gson.annotations.SerializedName

data class MovimientoResponse(
    val id: Long,
    val tipo: String?,
    val monto: Long,
    val descripcion: String?,
    val fecha: String?,
    @SerializedName("categoria_id") val categoriaId: Long,
    @SerializedName("categoria_nombre") val categoriaNombre: String?,
    @SerializedName("categoria_color") val categoriaColor: String?,
    val observaciones: String?,
    val origen: String?
)
