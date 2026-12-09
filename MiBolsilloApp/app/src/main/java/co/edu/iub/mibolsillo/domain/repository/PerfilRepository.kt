package co.edu.iub.mibolsillo.domain.repository

import co.edu.iub.mibolsillo.domain.model.Usuario

interface PerfilRepository {
    suspend fun actualizar(nombre: String, correo: String): Usuario
    suspend fun cambiarContrasena(actual: String, nueva: String): String
    suspend fun actualizarPreferencias(notificaciones: Boolean, modoOscuro: Boolean): Usuario
}
