package co.edu.iub.mibolsillo.viewModel

import android.util.Log
import com.google.gson.JsonParser
import retrofit2.HttpException
import java.io.IOException

// Convierte un error de red en un texto para el usuario.
// Si el servidor respondió con {"detail": "..."} se muestra ese detalle.
fun textoErrorApi(e: Exception): String {
    Log.e("MiBolsillo", "Error al comunicarse con el servidor", e)
    return when (e) {
        is HttpException -> detalleDelServidor(e) ?: "El servidor respondió con un error (${e.code()})"
        is IOException -> "No se pudo conectar con el servidor"
        is SecurityException -> "Falta el permiso para leer los SMS"
        else -> "Ocurrió un error inesperado. Intenta de nuevo."
    }
}

private fun detalleDelServidor(e: HttpException): String? {
    return try {
        val cuerpo = e.response()?.errorBody()?.string()
        if (cuerpo.isNullOrBlank()) {
            null
        } else {
            val detalle = JsonParser.parseString(cuerpo).asJsonObject.get("detail")
            if (detalle != null && detalle.isJsonPrimitive) detalle.asString else null
        }
    } catch (ex: Exception) {
        null
    }
}
