package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.AsistenteRepository

class EnviarMensajeUseCase(private val repository: AsistenteRepository) {
    suspend operator fun invoke(mensaje: String) = repository.enviarMensaje(mensaje)
}
