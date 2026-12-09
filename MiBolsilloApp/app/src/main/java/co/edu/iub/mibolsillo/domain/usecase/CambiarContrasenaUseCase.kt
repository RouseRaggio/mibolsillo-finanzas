package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.PerfilRepository

class CambiarContrasenaUseCase(private val repository: PerfilRepository) {
    suspend operator fun invoke(actual: String, nueva: String) =
        repository.cambiarContrasena(actual, nueva)
}
