package co.edu.iub.mibolsillo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.edu.iub.mibolsillo.R

// Colores de los prediseños de SMS y asistente
val VerdeSms = Color(0xFF2E7D5B)
val RojoSms = Color(0xFFC0392B)
val GrisSms = Color(0xFFEDEDED)
val VerdeClaroSms = Color(0xFFE3F1EA)

// Barra de título propia (evita la TopAppBar, que todavía es experimental en Material3)
@Composable
fun BarraTituloSms(
    titulo: String,
    onVolver: (() -> Unit)?,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding() // deja libre la barra de estado del teléfono
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onVolver != null) {
            IconButton(onClick = onVolver) {
                Icon(painterResource(R.drawable.ic_sms_volver), contentDescription = "Volver")
            }
        } else {
            Box(modifier = Modifier.size(16.dp))
        }
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        acciones()
    }
}

// Etiqueta seleccionable, con un puntito de color opcional (color de la categoría)
@Composable
fun ChipSms(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    colorPunto: Color? = null
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (seleccionado) VerdeSms else GrisSms,
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (colorPunto != null) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(colorPunto, CircleShape)
                )
            }
            Text(
                text = texto,
                color = if (seleccionado) Color.White else Color(0xFF333333),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// Recuadro de aviso: rojo para errores, verde para mensajes de éxito
@Composable
fun AvisoSms(texto: String, esError: Boolean, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (esError) Color(0xFFFBE9E7) else VerdeClaroSms,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = texto,
            color = if (esError) RojoSms else VerdeSms,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp)
        )
    }
}
