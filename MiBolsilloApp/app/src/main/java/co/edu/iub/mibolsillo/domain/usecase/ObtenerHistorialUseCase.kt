package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.AsistenteRepository

class ObtenerHistorialUseCase(private val repository: AsistenteRepository) {
    suspend operator fun invoke() = repository.obtenerHistorial()
}
