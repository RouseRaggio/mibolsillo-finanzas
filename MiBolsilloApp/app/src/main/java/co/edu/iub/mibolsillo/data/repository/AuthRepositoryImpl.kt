package co.edu.iub.mibolsillo.data.repository

import co.edu.iub.mibolsillo.data.local.SesionManager
import co.edu.iub.mibolsillo.data.mapper.response.toDomain
import co.edu.iub.mibolsillo.data.remote.MiBolsilloApi
import co.edu.iub.mibolsillo.data.remote.request.LoginRequest
import co.edu.iub.mibolsillo.data.remote.request.RecuperarRequest
import co.edu.iub.mibolsillo.data.remote.request.RegistroRequest
import co.edu.iub.mibolsillo.domain.model.AuthResultado
import co.edu.iub.mibolsillo.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: MiBolsilloApi,
    private val sesion: SesionManager
) : AuthRepository {

    override suspend fun registrar(nombre: String, correo: String, contrasena: String): AuthResultado {
        return api.registrar(RegistroRequest(nombre, correo, contrasena)).toDomain()
    }

    override suspend fun iniciarSesion(correo: String, contrasena: String): AuthResultado {
        return api.iniciarSesion(LoginRequest(correo, contrasena)).toDomain()
    }

    override suspend fun recuperar(correo: String): String {
        return api.recuperar(RecuperarRequest(correo)).mensaje ?: ""
    }

    override suspend fun cerrarSesion() {
        api.cerrarSesion(sesion.encabezado())
    }
}
