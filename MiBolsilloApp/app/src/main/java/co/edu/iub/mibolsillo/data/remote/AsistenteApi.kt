package co.edu.iub.mibolsillo.data.remote

import co.edu.iub.mibolsillo.data.remote.request.MensajeRequest
import co.edu.iub.mibolsillo.data.remote.response.MensajeChatResponse
import co.edu.iub.mibolsillo.data.remote.response.RespuestaAsistenteResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface AsistenteApi {

    @POST("asistente/mensaje")
    suspend fun enviarMensaje(
        @Header("Authorization") token: String,
        @Body mensaje: MensajeRequest
    ): RespuestaAsistenteResponse

    @GET("asistente/historial")
    suspend fun obtenerHistorial(@Header("Authorization") token: String): List<MensajeChatResponse>

    @DELETE("asistente/historial")
    suspend fun borrarHistorial(@Header("Authorization") token: String)

    @POST("asistente/deshacer/{movimientoId}")
    suspend fun deshacerMovimiento(
        @Header("Authorization") token: String,
        @Path("movimientoId") movimientoId: Long
    )
}
