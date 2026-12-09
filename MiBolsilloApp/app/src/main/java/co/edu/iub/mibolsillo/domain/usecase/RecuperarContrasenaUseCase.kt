package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.AuthRepository

class RecuperarContrasenaUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(correo: String) = repository.recuperar(correo)
}
