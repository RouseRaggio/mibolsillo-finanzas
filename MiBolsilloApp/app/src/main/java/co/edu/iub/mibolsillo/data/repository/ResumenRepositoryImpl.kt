package co.edu.iub.mibolsillo.data.repository

import co.edu.iub.mibolsillo.data.local.SesionManager
import co.edu.iub.mibolsillo.data.mapper.response.toDomain
import co.edu.iub.mibolsillo.data.remote.MiBolsilloApi
import co.edu.iub.mibolsillo.domain.model.Resumen
import co.edu.iub.mibolsillo.domain.repository.ResumenRepository
import javax.inject.Inject

class ResumenRepositoryImpl @Inject constructor(
    private val api: MiBolsilloApi,
    private val sesion: SesionManager
) : ResumenRepository {

    override suspend fun obtener(): Resumen {
        return api.resumen(sesion.encabezado()).toDomain()
    }
}
