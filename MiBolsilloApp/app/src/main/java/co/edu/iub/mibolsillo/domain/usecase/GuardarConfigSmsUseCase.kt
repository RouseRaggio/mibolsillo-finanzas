package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.SmsRepository

class GuardarConfigSmsUseCase(private val repository: SmsRepository) {
    suspend operator fun invoke(activa: Boolean, modo: String) = repository.guardarConfig(activa, modo)
}
