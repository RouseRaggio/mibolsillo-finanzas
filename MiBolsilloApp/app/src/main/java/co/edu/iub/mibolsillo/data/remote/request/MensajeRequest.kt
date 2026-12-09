package co.edu.iub.mibolsillo.data.remote.request

import com.google.gson.annotations.SerializedName

data class MensajeRequest(
    @SerializedName("mensaje") val mensaje: String
)
