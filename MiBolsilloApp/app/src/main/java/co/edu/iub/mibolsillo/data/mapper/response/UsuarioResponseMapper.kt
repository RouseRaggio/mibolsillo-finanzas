package co.edu.iub.mibolsillo.data.mapper.response

import co.edu.iub.mibolsillo.data.remote.response.AuthResponse
import co.edu.iub.mibolsillo.data.remote.response.UsuarioResponse
import co.edu.iub.mibolsillo.domain.model.AuthResultado
import co.edu.iub.mibolsillo.domain.model.Usuario

fun UsuarioResponse.toDomain() = Usuario(
    id = id,
    nombre = nombre ?: "",
    correo = correo ?: "",
    moneda = moneda ?: "COP",
    notificaciones = notificaciones,
    modoOscuro = modoOscuro
)

fun AuthResponse.toDomain() = AuthResultado(
    token = token,
    usuario = usuario.toDomain()
)
