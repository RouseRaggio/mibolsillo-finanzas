package co.edu.iub.mibolsillo.domain.repository

import co.edu.iub.mibolsillo.domain.model.Movimiento
import co.edu.iub.mibolsillo.domain.model.MovimientoInput
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento

interface MovimientoRepository {
    suspend fun listar(tipo: TipoMovimiento?, buscar: String?, mes: String?): List<Movimiento>
    suspend fun obtener(id: Long): Movimiento
    suspend fun crear(movimiento: MovimientoInput): Movimiento
    suspend fun actualizar(id: Long, movimiento: MovimientoInput): Movimiento
    suspend fun eliminar(id: Long)
}
