package co.edu.iub.mibolsillo.data.sms

import android.content.Context
import android.provider.Telephony
import co.edu.iub.mibolsillo.domain.model.NuevoDetectado
import co.edu.iub.mibolsillo.domain.model.Remitente
import co.edu.iub.mibolsillo.domain.usecase.EnviarDetectadoUseCase
import co.edu.iub.mibolsillo.domain.usecase.ObtenerConfigSmsUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

// Lee la bandeja de entrada de SMS del teléfono (ContentResolver + Telephony, no visto en clase)
// y envía al servidor solo los datos de cada compra, nunca el texto del mensaje.
class LectorSms @Inject constructor(
    @ApplicationContext private val context: Context,
    private val obtenerConfigSmsUseCase: ObtenerConfigSmsUseCase,
    private val enviarDetectadoUseCase: EnviarDetectadoUseCase
) {

    // Importa los SMS de los últimos 30 días de los remitentes activos. Devuelve cuántas compras envió.
    suspend fun importarRecientes(): Int = withContext(Dispatchers.IO) {
        val config = obtenerConfigSmsUseCase()
        val activos = config.remitentes.filter { it.activo }
        if (activos.isEmpty()) return@withContext 0

        var enviados = 0
        var ultimoError: Exception? = null
        for ((direccion, texto, fecha) in leerBandeja()) {
            try {
                if (procesarSms(direccion, texto, activos, fecha)) enviados++
            } catch (e: Exception) {
                ultimoError = e
            }
        }
        // Si no se pudo enviar ninguno por un error, se avisa; si algunos pasaron, no
        if (enviados == 0 && ultimoError != null) throw ultimoError
        enviados
    }

    // Revisa un SMS: si viene de un remitente activo y es un movimiento, lo envía al servidor.
    // Devuelve true si se envió. También lo usa SmsReceiver para los SMS que llegan en vivo.
    suspend fun procesarSms(
        direccion: String,
        texto: String,
        remitentesActivos: List<Remitente>,
        fechaSms: Long = System.currentTimeMillis()
    ): Boolean {
        val remitente = remitentesActivos.firstOrNull {
            SmsParser.coincideRemitente(direccion, it.remitente)
        } ?: return false
        val datos = SmsParser.analizar(texto, fechaSms) ?: return false

        enviarDetectadoUseCase(
            NuevoDetectado(
                hash = SmsParser.calcularHash(remitente.remitente, datos.fecha, datos.monto),
                banco = datos.banco,
                tipoMovimiento = datos.tipoMovimiento,
                monto = datos.monto,
                comercio = datos.comercio,
                fecha = datos.fecha,
                ultimosDigitos = datos.ultimosDigitos
            )
        )
        return true
    }

    // Consulta la bandeja de entrada: devuelve (remitente, texto, fecha) de los SMS de los últimos 30 días
    private fun leerBandeja(): List<Triple<String, String, Long>> {
        val desde = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
        val resultado = mutableListOf<Triple<String, String, Long>>()

        val cursor = context.contentResolver.query(
            Telephony.Sms.Inbox.CONTENT_URI,
            arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE),
            "${Telephony.Sms.DATE} >= ?",
            arrayOf(desde.toString()),
            "${Telephony.Sms.DATE} DESC"
        )
        cursor?.use {
            val colDireccion = it.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            val colTexto = it.getColumnIndexOrThrow(Telephony.Sms.BODY)
            val colFecha = it.getColumnIndexOrThrow(Telephony.Sms.DATE)
            while (it.moveToNext()) {
                val direccion = it.getString(colDireccion) ?: continue
                val texto = it.getString(colTexto) ?: continue
                resultado.add(Triple(direccion, texto, it.getLong(colFecha)))
            }
        }
        return resultado
    }
}
