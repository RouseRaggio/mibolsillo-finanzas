package co.edu.iub.mibolsillo.data.mapper.request

import co.edu.iub.mibolsillo.data.remote.request.CategoriaRequest
import co.edu.iub.mibolsillo.domain.model.CategoriaInput

fun CategoriaInput.toRequest() = CategoriaRequest(
    nombre = nombre,
    tipo = tipo.name,
    descripcion = descripcion,
    color = color
)
