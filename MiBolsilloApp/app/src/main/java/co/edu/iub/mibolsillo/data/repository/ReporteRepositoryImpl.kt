package co.edu.iub.mibolsillo.data.repository

import co.edu.iub.mibolsillo.data.local.SesionManager
import co.edu.iub.mibolsillo.data.mapper.response.toDomain
import co.edu.iub.mibolsillo.data.remote.MiBolsilloApi
import co.edu.iub.mibolsillo.domain.model.Reporte
import co.edu.iub.mibolsillo.domain.repository.ReporteRepository
import javax.inject.Inject

class ReporteRepositoryImpl @Inject constructor(
    private val api: MiBolsilloApi,
    private val sesion: SesionManager
) : ReporteRepository {

    override suspend fun obtener(periodo: String): Reporte {
        return api.reporte(sesion.encabezado(), periodo).toDomain()
    }
}
