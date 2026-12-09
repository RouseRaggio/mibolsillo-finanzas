package co.edu.iub.mibolsillo.domain.repository

import co.edu.iub.mibolsillo.domain.model.Resumen

interface ResumenRepository {
    suspend fun obtener(): Resumen
}
