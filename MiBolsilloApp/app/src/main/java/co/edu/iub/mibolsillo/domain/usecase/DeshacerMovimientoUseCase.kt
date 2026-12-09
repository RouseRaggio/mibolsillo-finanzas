package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.AsistenteRepository

class DeshacerMovimientoUseCase(private val repository: AsistenteRepository) {
    suspend operator fun invoke(movimientoId: Long) = repository.deshacerMovimiento(movimientoId)
}
