package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.domain.model.Remitente
import co.edu.iub.mibolsillo.ui.components.AvisoSms
import co.edu.iub.mibolsillo.ui.components.BarraTituloSms
import co.edu.iub.mibolsillo.ui.components.RojoSms
import co.edu.iub.mibolsillo.ui.components.VerdeSms
import co.edu.iub.mibolsillo.viewModel.SmsViewModel

// Pantalla donde el usuario arma su propia lista de remitentes (bancos o billeteras)
// de los que la app lee los SMS: agregar, activar/desactivar y eliminar.
@Composable
fun RemitentesScreen(onVolver: () -> Unit) {
    val viewModel: SmsViewModel = hiltViewModel()
    val state = viewModel.uiState
    val config = state.config

    var nombre by remember { mutableStateOf("") }
    var numero by remember { mutableStateOf("") }
    var porEliminar by remember { mutableStateOf<Remitente?>(null) }

    LaunchedEffect(Unit) { viewModel.cargarConfig() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BarraTituloSms(titulo = "Mis remitentes", onVolver = onVolver)

        Text(
            "Agrega el número o nombre que aparece como remitente de los SMS de tu banco " +
                "o billetera. Por ejemplo, los mensajes de Nequi llegan del 890706.",
            style = MaterialTheme.typography.bodyMedium
        )

        if (state.error != null) AvisoSms(texto = state.error, esError = true)
        if (state.mensaje != null) AvisoSms(texto = state.mensaje, esError = false)

        // Formulario para agregar
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Agregar remitente", fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre (ej. Nequi)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = numero,
                    onValueChange = { numero = it },
                    label = { Text("Número que envía los SMS (ej. 890706)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        viewModel.agregarRemitente(nombre, numero) {
                            nombre = ""
                            numero = ""
                        }
                    },
                    enabled = config != null && nombre.isNotBlank() && numero.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VerdeSms),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Agregar")
                }
            }
        }

        // Lista
        Text("Remitentes guardados", fontWeight = FontWeight.Bold)
        when {
            config == null && state.cargando -> CircularProgressIndicator(
                color = VerdeSms,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            config == null -> OutlinedButton(onClick = { viewModel.cargarConfig() }) { Text("Reintentar") }
            config.remitentes.isEmpty() -> Text(
                "Todavía no tienes remitentes. Agrega el primero arriba.",
                style = MaterialTheme.typography.bodySmall
            )
            else -> config.remitentes.forEach { remitente ->
                FilaRemitente(
                    remitente = remitente,
                    onCambiar = { viewModel.cambiarRemitente(remitente, it) },
                    onEliminar = { porEliminar = remitente }
                )
            }
        }
        Text(
            "Solo se leen los SMS de los remitentes activos.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(8.dp))
    }

    // Confirmación antes de eliminar
    porEliminar?.let { remitente ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar remitente") },
            text = { Text("¿Quieres dejar de leer los SMS de ${remitente.nombre} (${remitente.remitente})?") },
            confirmButton = {
                TextButton(onClick = {
                    porEliminar = null
                    viewModel.eliminarRemitente(remitente)
                }) { Text("Eliminar", color = RojoSms) }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun FilaRemitente(remitente: Remitente, onCambiar: (Boolean) -> Unit, onEliminar: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(remitente.nombre, fontWeight = FontWeight.Bold)
                Text(remitente.remitente, style = MaterialTheme.typography.bodySmall)
            }
            Switch(
                checked = remitente.activo,
                onCheckedChange = onCambiar,
                colors = SwitchDefaults.colors(checkedTrackColor = VerdeSms)
            )
            TextButton(onClick = onEliminar) { Text("Eliminar", color = RojoSms) }
        }
    }
}
