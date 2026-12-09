package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.SmsRepository

class AgregarRemitenteUseCase(private val repository: SmsRepository) {
    suspend operator fun invoke(nombre: String, remitente: String) = repository.agregarRemitente(nombre, remitente)
}
