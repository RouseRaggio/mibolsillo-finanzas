package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.model.MovimientoInput
import co.edu.iub.mibolsillo.domain.repository.MovimientoRepository

class ActualizarMovimientoUseCase(private val repository: MovimientoRepository) {
    suspend operator fun invoke(id: Long, movimiento: MovimientoInput) =
        repository.actualizar(id, movimiento)
}
