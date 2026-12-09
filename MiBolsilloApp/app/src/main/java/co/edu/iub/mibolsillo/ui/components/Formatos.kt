package co.edu.iub.mibolsillo.ui.components

import android.graphics.Color as ColorAndroid
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import co.edu.iub.mibolsillo.domain.model.TipoMovimiento
import java.time.LocalDate
import kotlin.math.abs

private val MESES = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
)

// 1250000 -> "$ 1.250.000"
fun formatoPesos(valor: Long): String {
    val digitos = abs(valor).toString().reversed().chunked(3).joinToString(".").reversed()
    return (if (valor < 0) "-" else "") + "$ " + digitos
}

// Ingresos con "+" y gastos con "-": "+$ 1.250.000" / "-$ 85.400"
fun montoConSigno(tipo: TipoMovimiento, monto: Long): String {
    val signo = if (tipo == TipoMovimiento.INGRESO) "+" else "-"
    return signo + formatoPesos(monto)
}

// "#E67E22" -> Color
fun colorDesdeHex(hex: String): Color {
    return try {
        Color(ColorAndroid.parseColor(hex))
    } catch (e: IllegalArgumentException) {
        Color(0xFF95A5A6)
    }
}

// "2026-12-09T12:41:00" -> "09/12/2026 12:41"
fun fechaCorta(fecha: String): String {
    val partes = fecha.split("T", " ")
    val dia = soloFecha(partes[0])
    val hora = partes.getOrNull(1)?.take(5) ?: return dia
    return "$dia $hora"
}

// "2026-12-09..." -> "09/12/2026"
fun soloFecha(fecha: String): String {
    val d = fecha.take(10).split("-")
    if (d.size != 3) return fecha
    return "${d[2]}/${d[1]}/${d[0]}"
}

// "2026-12-09..." -> "HOY" o "09 DIC"
fun etiquetaDia(fecha: String): String {
    val d = fecha.take(10)
    if (d == LocalDate.now().toString()) return "HOY"
    val partes = d.split("-")
    if (partes.size != 3) return d
    val mes = MESES.getOrNull((partes[1].toIntOrNull() ?: 0) - 1)?.take(3)?.uppercase() ?: partes[1]
    return "${partes[2]} $mes"
}

// "2026-12" -> "Diciembre 2026" (si ya viene como texto se deja igual)
fun nombreMes(mes: String): String {
    val partes = mes.split("-")
    if (partes.size < 2) return mes
    val nombre = MESES.getOrNull((partes[1].toIntOrNull() ?: 0) - 1) ?: return mes
    return "$nombre ${partes[0]}"
}

// 12 -> "Dic"
fun mesAbreviado(numero: Int): String = MESES.getOrNull(numero - 1)?.take(3) ?: ""

// "Laura Pérez" -> "LP"
fun iniciales(nombre: String): String {
    return nombre.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
}

// Verde para ingresos y rojo para gastos
@Composable
fun colorDeTipo(tipo: TipoMovimiento): Color {
    return if (tipo == TipoMovimiento.INGRESO) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.error
}
