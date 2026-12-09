package co.edu.iub.mibolsillo.viewModel

import android.util.Log
import com.google.gson.JsonParser
import retrofit2.HttpException
import java.io.IOException

// Convierte una excepción en un mensaje para el usuario. Si el servidor respondió con un
// error, se muestra el campo "detail" del cuerpo: {"detail": "mensaje en español"}
fun mensajeError(e: Exception): String {
    Log.e("MiBolsillo", "Error al comunicarse con el servidor", e)

    return when (e) {
        is IOException -> "No se pudo conectar con el servidor"
        is HttpException -> detalleDelServidor(e) ?: "El servidor respondió con un error (${e.code()})."
        else -> "Ocurrió un error inesperado. Intenta de nuevo."
    }
}

private fun detalleDelServidor(e: HttpException): String? {
    return try {
        val cuerpo = e.response()?.errorBody()?.string()
        val detalle = JsonParser.parseString(cuerpo).asJsonObject.get("detail")
        when {
            detalle == null -> null
            detalle.isJsonPrimitive -> detalle.asString
            else -> "Revisa los datos enviados."
        }
    } catch (ex: Exception) {
        null
    }
}
