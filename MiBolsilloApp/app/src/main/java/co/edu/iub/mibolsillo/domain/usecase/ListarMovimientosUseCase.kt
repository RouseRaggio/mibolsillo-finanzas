package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import co.edu.iub.mibolsillo.domain.repository.MovimientoRepository

class ListarMovimientosUseCase(private val repository: MovimientoRepository) {
    suspend operator fun invoke(tipo: TipoMovimiento?, buscar: String?, mes: String?) =
        repository.listar(tipo, buscar, mes)
}
