package co.edu.iub.mibolsillo.domain.repository

import co.edu.iub.mibolsillo.domain.model.AuthResultado

interface AuthRepository {
    suspend fun registrar(nombre: String, correo: String, contrasena: String): AuthResultado
    suspend fun iniciarSesion(correo: String, contrasena: String): AuthResultado
    suspend fun recuperar(correo: String): String
    suspend fun cerrarSesion()
}
