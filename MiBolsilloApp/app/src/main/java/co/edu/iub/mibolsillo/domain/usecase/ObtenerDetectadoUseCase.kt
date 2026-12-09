package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.SmsRepository

class ObtenerDetectadoUseCase(private val repository: SmsRepository) {
    suspend operator fun invoke(id: Long) = repository.obtenerDetectado(id)
}
