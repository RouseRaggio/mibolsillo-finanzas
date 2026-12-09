package co.edu.iub.mibolsillo.data.remote.request

import com.google.gson.annotations.SerializedName

data class MovimientoRequest(
    val tipo: String,
    val monto: Long,
    val descripcion: String,
    val fecha: String,
    @SerializedName("categoria_id") val categoriaId: Long,
    val observaciones: String
)
