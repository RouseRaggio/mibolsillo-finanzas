package co.edu.iub.mibolsillo.data.repository

import co.edu.iub.mibolsillo.data.local.SesionManager
import co.edu.iub.mibolsillo.data.mapper.response.toDomain
import co.edu.iub.mibolsillo.data.remote.MiBolsilloApi
import co.edu.iub.mibolsillo.data.remote.request.ContrasenaRequest
import co.edu.iub.mibolsillo.data.remote.request.PerfilRequest
import co.edu.iub.mibolsillo.data.remote.request.PreferenciasRequest
import co.edu.iub.mibolsillo.domain.model.Usuario
import co.edu.iub.mibolsillo.domain.repository.PerfilRepository
import javax.inject.Inject

class PerfilRepositoryImpl @Inject constructor(
    private val api: MiBolsilloApi,
    private val sesion: SesionManager
) : PerfilRepository {

    override suspend fun actualizar(nombre: String, correo: String): Usuario {
        return api.actualizarPerfil(sesion.encabezado(), PerfilRequest(nombre, correo)).toDomain()
    }

    override suspend fun cambiarContrasena(actual: String, nueva: String): String {
        return api.cambiarContrasena(sesion.encabezado(), ContrasenaRequest(actual, nueva)).mensaje ?: ""
    }

    override suspend fun actualizarPreferencias(notificaciones: Boolean, modoOscuro: Boolean): Usuario {
        return api.actualizarPreferencias(
            sesion.encabezado(),
            PreferenciasRequest(notificaciones, modoOscuro)
        ).toDomain()
    }
}
