package co.edu.iub.mibolsillo.data.repository

import co.edu.iub.mibolsillo.data.local.SesionManager
import co.edu.iub.mibolsillo.data.mapper.request.toRequest
import co.edu.iub.mibolsillo.data.mapper.response.toDomain
import co.edu.iub.mibolsillo.data.remote.MiBolsilloApi
import co.edu.iub.mibolsillo.domain.model.Movimiento
import co.edu.iub.mibolsillo.domain.model.MovimientoInput
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.domain.repository.MovimientoRepository
import javax.inject.Inject

class MovimientoRepositoryImpl @Inject constructor(
    private val api: MiBolsilloApi,
    private val sesion: SesionManager
) : MovimientoRepository {

    override suspend fun listar(tipo: TipoMovimiento?, buscar: String?, mes: String?): List<Movimiento> {
        return api.listarMovimientos(sesion.encabezado(), tipo?.name, buscar, mes).map {
            it.toDomain()
        }
    }

    override suspend fun obtener(id: Long): Movimiento {
        return api.obtenerMovimiento(sesion.encabezado(), id).toDomain()
    }

    override suspend fun crear(movimiento: MovimientoInput): Movimiento {
        return api.crearMovimiento(sesion.encabezado(), movimiento.toRequest()).toDomain()
    }

    override suspend fun actualizar(id: Long, movimiento: MovimientoInput): Movimiento {
        return api.actualizarMovimiento(sesion.encabezado(), id, movimiento.toRequest()).toDomain()
    }

    override suspend fun eliminar(id: Long) {
        api.eliminarMovimiento(sesion.encabezado(), id)
    }
}
