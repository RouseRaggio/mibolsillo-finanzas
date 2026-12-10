package co.edu.iub.mibolsillo.data.sms

import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Datos que se sacan de un SMS bancario. El texto completo del SMS nunca sale del teléfono.
data class DatosSms(
    val banco: String,
    val tipoMovimiento: String,   // COMPRA, RETIRO, TRANSFERENCIA o PAGO
    val monto: Long,
    val comercio: String,
    val fecha: String,            // "yyyy-MM-ddTHH:mm:ss"
    val ultimosDigitos: String?
)

// Analiza el texto de un SMS con expresiones regulares (Regex de Kotlin).
// Una expresión regular describe un patrón de texto; cada grupo ( ... ) captura un dato.
object SmsParser {

    // "Banco A le informa Compra por $85.400 en SUPERMERCADO CENTRAL 09/12/2026 12:41 T.Deb *4821"
    private val patronBanco = Regex(
        """^\s*(.+?)\s+le informa\s+(Compra|Retiro|Pago|Transferencia)\s+por\s+\$\s*([\d.,]+)\s+en\s+(.+?)\s+(\d{2}/\d{2}/\d{4})\s+(\d{2}:\d{2})(?:\s+T\.\w+)?\s*\*(\d{3,6})""",
        RegexOption.IGNORE_CASE
    )

    // "Billetera B: Pagaste $14.900 a APP DE TRANSPORTE el 09/12/2026 08:05. Tarjeta *1290"
    private val patronBilletera = Regex(
        """^\s*(.+?):\s*Pagaste\s+\$\s*([\d.,]+)\s+a\s+(.+?)\s+el\s+(\d{2}/\d{2}/\d{4})\s+(\d{2}:\d{2})\.?\s*Tarjeta\s*\*(\d{3,6})""",
        RegexOption.IGNORE_CASE
    )

    // "NEQUI: Pagaste 12.080,00 en TIENDAS ARA" (no trae fecha: se usa la hora en que llegó el SMS)
    private val patronSinFecha = Regex(
        """^\s*([^:]{2,30}):\s*Pagaste\s+\$?\s*([\d.,]+)\s+(?:en|a)\s+(.+?)\s*\.?\s*$""",
        RegexOption.IGNORE_CASE
    )

    // Devuelve los datos del movimiento, o null si el SMS no tiene ninguno de los formatos.
    // fechaSms = hora en que llegó el SMS (milisegundos); se usa cuando el texto no trae fecha.
    fun analizar(texto: String, fechaSms: Long = System.currentTimeMillis()): DatosSms? {
        val limpio = texto.replace('\n', ' ').trim()

        patronBanco.find(limpio)?.let { m ->
            val monto = convertirMonto(m.groupValues[3]) ?: return null
            return DatosSms(
                banco = m.groupValues[1].trim(),
                tipoMovimiento = convertirTipo(m.groupValues[2]),
                monto = monto,
                comercio = m.groupValues[4].trim(),
                fecha = convertirFecha(m.groupValues[5], m.groupValues[6]),
                ultimosDigitos = m.groupValues[7]
            )
        }

        patronBilletera.find(limpio)?.let { m ->
            val monto = convertirMonto(m.groupValues[2]) ?: return null
            return DatosSms(
                banco = m.groupValues[1].trim(),
                tipoMovimiento = "COMPRA",
                monto = monto,
                comercio = m.groupValues[3].trim(),
                fecha = convertirFecha(m.groupValues[4], m.groupValues[5]),
                ultimosDigitos = m.groupValues[6]
            )
        }

        patronSinFecha.find(limpio)?.let { m ->
            val monto = convertirMonto(m.groupValues[2]) ?: return null
            return DatosSms(
                banco = m.groupValues[1].trim(),
                tipoMovimiento = "COMPRA",
                monto = monto,
                comercio = m.groupValues[3].trim(),
                fecha = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date(fechaSms)),
                ultimosDigitos = null
            )
        }

        return null
    }

    // "85.400" -> 85400 (los puntos son separadores de miles; si traen centavos ",00" se descartan)
    private fun convertirMonto(texto: String): Long? {
        val sinCentavos = texto.trimEnd('.', ',').replace(Regex("""[.,]\d{1,2}$"""), "")
        return sinCentavos.filter { it.isDigit() }.toLongOrNull()
    }

    private fun convertirTipo(palabra: String): String = when (palabra.lowercase()) {
        "retiro" -> "RETIRO"
        "pago" -> "PAGO"
        "transferencia" -> "TRANSFERENCIA"
        else -> "COMPRA"
    }

    // "09/12/2026" + "12:41" -> "2026-12-09T12:41:00"
    private fun convertirFecha(dia: String, hora: String): String {
        val partes = dia.split("/")
        return "${partes[2]}-${partes[1]}-${partes[0]}T$hora:00"
    }

    // SHA-256 (huella de 64 caracteres) de "remitente|fecha|monto".
    // Sirve para que el mismo SMS no se registre dos veces aunque se lea de nuevo.
    fun calcularHash(remitente: String, fecha: String, monto: Long): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest("$remitente|$fecha|$monto".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // El número que muestra el teléfono puede traer prefijo del país (+57...), por eso se compara el final
    fun coincideRemitente(direccion: String, remitenteConfigurado: String): Boolean {
        val a = direccion.filter { it.isLetterOrDigit() }.lowercase()
        val b = remitenteConfigurado.filter { it.isLetterOrDigit() }.lowercase()
        return a.isNotEmpty() && b.isNotEmpty() && (a == b || a.endsWith(b))
    }
}
