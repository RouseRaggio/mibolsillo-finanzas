package co.edu.iub.mibolsillo.domain.usecase

import co.edu.iub.mibolsillo.domain.repository.PerfilRepository

class ActualizarPreferenciasUseCase(private val repository: PerfilRepository) {
    suspend operator fun invoke(notificaciones: Boolean, modoOscuro: Boolean) =
        repository.actualizarPreferencias(notificaciones, modoOscuro)
}
