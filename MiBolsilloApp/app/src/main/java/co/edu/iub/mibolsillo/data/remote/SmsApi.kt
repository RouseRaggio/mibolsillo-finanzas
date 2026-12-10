package co.edu.iub.mibolsillo.data.remote

import co.edu.iub.mibolsillo.data.remote.request.ConfigSmsRequest
import co.edu.iub.mibolsillo.data.remote.request.ConfirmarDetectadoRequest
import co.edu.iub.mibolsillo.data.remote.request.DetectadoRequest
import co.edu.iub.mibolsillo.data.remote.request.RemitenteActivoRequest
import co.edu.iub.mibolsillo.data.remote.request.RemitenteRequest
import co.edu.iub.mibolsillo.data.remote.response.ConfigSmsResponse
import co.edu.iub.mibolsillo.data.remote.response.ConfirmarTodosResponse
import co.edu.iub.mibolsillo.data.remote.response.DetectadoResponse
import co.edu.iub.mibolsillo.data.remote.response.MovimientoCreadoResponse
import co.edu.iub.mibolsillo.data.remote.response.RemitenteResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface SmsApi {

    @GET("sms/config")
    suspend fun obtenerConfig(@Header("Authorization") token: String): ConfigSmsResponse

    @PUT("sms/config")
    suspend fun guardarConfig(
        @Header("Authorization") token: String,
        @Body config: ConfigSmsRequest
    ): ConfigSmsResponse

    @POST("sms/remitentes")
    suspend fun agregarRemitente(
        @Header("Authorization") token: String,
        @Body remitente: RemitenteRequest
    ): RemitenteResponse

    @PUT("sms/remitentes/{id}")
    suspend fun cambiarRemitente(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body cambio: RemitenteActivoRequest
    ): RemitenteResponse

    @DELETE("sms/remitentes/{id}")
    suspend fun eliminarRemitente(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    )

    @POST("sms/detectados")
    suspend fun enviarDetectado(
        @Header("Authorization") token: String,
        @Body detectado: DetectadoRequest
    ): DetectadoResponse

    @GET("sms/detectados")
    suspend fun listarDetectados(
        @Header("Authorization") token: String,
        @Query("estado") estado: String?
    ): List<DetectadoResponse>

    @GET("sms/detectados/{id}")
    suspend fun obtenerDetectado(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): DetectadoResponse

    @POST("sms/detectados/{id}/confirmar")
    suspend fun confirmarDetectado(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body confirmacion: ConfirmarDetectadoRequest
    ): MovimientoCreadoResponse

    @POST("sms/detectados/{id}/ignorar")
    suspend fun ignorarDetectado(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    )

    @POST("sms/detectados/confirmar-todos")
    suspend fun confirmarTodos(@Header("Authorization") token: String): ConfirmarTodosResponse
}
