package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.SmsRepository

class ObtenerConfigSmsUseCase(private val repository: SmsRepository) {
    suspend operator fun invoke() = repository.obtenerConfig()
}
