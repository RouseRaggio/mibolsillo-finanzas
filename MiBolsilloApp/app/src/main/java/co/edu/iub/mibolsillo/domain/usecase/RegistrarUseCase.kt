package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.AuthRepository

class RegistrarUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(nombre: String, correo: String, contrasena: String) =
        repository.registrar(nombre, correo, contrasena)
}
