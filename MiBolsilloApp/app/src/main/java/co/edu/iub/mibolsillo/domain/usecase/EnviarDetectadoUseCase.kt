package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.model.NuevoDetectado
import co.edu.iub.mibolsillo.domain.repository.SmsRepository

class EnviarDetectadoUseCase(private val repository: SmsRepository) {
    suspend operator fun invoke(detectado: NuevoDetectado) = repository.enviarDetectado(detectado)
}
