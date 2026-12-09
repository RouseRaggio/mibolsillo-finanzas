package co.edu.iub.mibolsillo.data.remote

import co.edu.iub.mibolsillo.data.remote.request.CategoriaRequest
import co.edu.iub.mibolsillo.data.remote.request.ContrasenaRequest
import co.edu.iub.mibolsillo.data.remote.request.LoginRequest
import co.edu.iub.mibolsillo.data.remote.request.MovimientoRequest
import co.edu.iub.mibolsillo.data.remote.request.PerfilRequest
import co.edu.iub.mibolsillo.data.remote.request.PreferenciasRequest
import co.edu.iub.mibolsillo.data.remote.request.RecuperarRequest
import co.edu.iub.mibolsillo.data.remote.request.RegistroRequest
import co.edu.iub.mibolsillo.data.remote.response.AuthResponse
import co.edu.iub.mibolsillo.data.remote.response.CategoriaResponse
import co.edu.iub.mibolsillo.data.remote.response.MensajeResponse
import co.edu.iub.mibolsillo.data.remote.response.MovimientoResponse
import co.edu.iub.mibolsillo.data.remote.response.ReporteResponse
import co.edu.iub.mibolsillo.data.remote.response.ResumenResponse
import co.edu.iub.mibolsillo.data.remote.response.UsuarioResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// El token va como parámetro en cada método que lo necesita (sin interceptores)
interface MiBolsilloApi {

    // ---- Autenticación
    @POST("auth/registro")
    suspend fun registrar(@Body request: RegistroRequest): AuthResponse

    @POST("auth/login")
    suspend fun iniciarSesion(@Body request: LoginRequest): AuthResponse

    @POST("auth/recuperar")
    suspend fun recuperar(@Body request: RecuperarRequest): MensajeResponse

    @POST("auth/logout")
    suspend fun cerrarSesion(@Header("Authorization") token: String)

    // ---- Perfil
    @PUT("perfil")
    suspend fun actualizarPerfil(
        @Header("Authorization") token: String,
        @Body request: PerfilRequest
    ): UsuarioResponse

    @PUT("perfil/contrasena")
    suspend fun cambiarContrasena(
        @Header("Authorization") token: String,
        @Body request: ContrasenaRequest
    ): MensajeResponse

    @PUT("perfil/preferencias")
    suspend fun actualizarPreferencias(
        @Header("Authorization") token: String,
        @Body request: PreferenciasRequest
    ): UsuarioResponse

    // ---- Resumen del panel principal
    @GET("resumen")
    suspend fun resumen(@Header("Authorization") token: String): ResumenResponse

    // ---- Movimientos
    @GET("movimientos")
    suspend fun listarMovimientos(
        @Header("Authorization") token: String,
        @Query("tipo") tipo: String?,
        @Query("buscar") buscar: String?,
        @Query("mes") mes: String?
    ): List<MovimientoResponse>

    @GET("movimientos/{id}")
    suspend fun obtenerMovimiento(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): MovimientoResponse

    @POST("movimientos")
    suspend fun crearMovimiento(
        @Header("Authorization") token: String,
        @Body request: MovimientoRequest
    ): MovimientoResponse

    @PUT("movimientos/{id}")
    suspend fun actualizarMovimiento(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body request: MovimientoRequest
    ): MovimientoResponse

    @DELETE("movimientos/{id}")
    suspend fun eliminarMovimiento(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    )

    // ---- Categorías
    @GET("categorias")
    suspend fun listarCategorias(
        @Header("Authorization") token: String,
        @Query("tipo") tipo: String?
    ): List<CategoriaResponse>

    @POST("categorias")
    suspend fun crearCategoria(
        @Header("Authorization") token: String,
        @Body request: CategoriaRequest
    ): CategoriaResponse

    @PUT("categorias/{id}")
    suspend fun actualizarCategoria(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body request: CategoriaRequest
    ): CategoriaResponse

    @DELETE("categorias/{id}")
    suspend fun eliminarCategoria(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    )

    // ---- Reportes
    @GET("reportes")
    suspend fun reporte(
        @Header("Authorization") token: String,
        @Query("periodo") periodo: String
    ): ReporteResponse
}
