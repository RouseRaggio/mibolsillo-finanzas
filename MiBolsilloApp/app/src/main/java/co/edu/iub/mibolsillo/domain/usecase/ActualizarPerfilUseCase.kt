package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.PerfilRepository

class ActualizarPerfilUseCase(private val repository: PerfilRepository) {
    suspend operator fun invoke(nombre: String, correo: String) =
        repository.actualizar(nombre, correo)
}
