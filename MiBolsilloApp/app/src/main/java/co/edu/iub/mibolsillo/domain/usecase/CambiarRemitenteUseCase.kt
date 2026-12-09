package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.SmsRepository

class CambiarRemitenteUseCase(private val repository: SmsRepository) {
    suspend operator fun invoke(id: Long, activo: Boolean) = repository.cambiarRemitente(id, activo)
}
