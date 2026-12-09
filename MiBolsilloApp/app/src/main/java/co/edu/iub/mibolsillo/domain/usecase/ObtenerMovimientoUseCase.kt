package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.MovimientoRepository

class ObtenerMovimientoUseCase(private val repository: MovimientoRepository) {
    suspend operator fun invoke(id: Long) = repository.obtener(id)
}
