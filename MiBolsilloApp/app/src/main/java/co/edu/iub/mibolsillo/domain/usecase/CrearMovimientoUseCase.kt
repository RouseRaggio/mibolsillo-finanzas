package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.model.MovimientoInput
import co.edu.iub.mibolsillo.domain.repository.MovimientoRepository

class CrearMovimientoUseCase(private val repository: MovimientoRepository) {
    suspend operator fun invoke(movimiento: MovimientoInput) = repository.crear(movimiento)
}
