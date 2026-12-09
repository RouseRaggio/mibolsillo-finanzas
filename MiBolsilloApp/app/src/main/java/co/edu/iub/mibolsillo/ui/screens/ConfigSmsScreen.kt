package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.ui.components.AvisoSms
import co.edu.iub.mibolsillo.ui.components.BarraTituloSms
import co.edu.iub.mibolsillo.ui.components.VerdeSms
import co.edu.iub.mibolsillo.viewModel.SmsViewModel

@Composable
fun ConfigSmsScreen(onVolver: () -> Unit, onVerDetectados: () -> Unit) {
    val viewModel: SmsViewModel = hiltViewModel()
    val state = viewModel.uiState
    val config = state.config
    var mostrarDialogo by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.cargarConfig() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding() // deja libre la barra de gestos del teléfono
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BarraTituloSms(titulo = "Configurar lectura de SMS", onVolver = onVolver)

        if (state.error != null) AvisoSms(texto = state.error, esError = true)
        if (state.mensaje != null) AvisoSms(texto = state.mensaje, esError = false)

        if (config == null) {
            if (state.cargando) {
                CircularProgressIndicator(
                    color = VerdeSms,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                OutlinedButton(onClick = { viewModel.cargarConfig() }) { Text("Reintentar") }
            }
        } else {
            // Interruptor general
            TarjetaSms {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Lectura automática", fontWeight = FontWeight.Bold)
                        Text(
                            "Detecta los gastos de los SMS que te llegan",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = config.activa,
                        onCheckedChange = { viewModel.cambiarActiva(it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = VerdeSms)
                    )
                }
            }

            // Remitentes
            TarjetaSms {
                Text("Remitentes", fontWeight = FontWeight.Bold)
                config.remitentes.forEach { remitente ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(remitente.nombre)
                            Text(remitente.remitente, style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = remitente.activo,
                            onCheckedChange = { viewModel.cambiarRemitente(remitente, it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = VerdeSms)
                        )
                    }
                }
                TextButton(onClick = { mostrarDialogo = true }) {
                    Text("+ Agregar remitente", color = VerdeSms)
                }
            }

            // Modo de registro
            TarjetaSms {
                Text("Cuando llegue un gasto", fontWeight = FontWeight.Bold)
                OpcionModo(
                    texto = "Pedirme confirmación",
                    seleccionada = config.modo == "CONFIRMAR",
                    onClick = { viewModel.cambiarModo("CONFIRMAR") }
                )
                OpcionModo(
                    texto = "Registrar el gasto automáticamente",
                    seleccionada = config.modo == "AUTOMATICO",
                    onClick = { viewModel.cambiarModo("AUTOMATICO") }
                )
                Text(
                    "La categoría se sugiere según el comercio y se acuerda de lo que elegiste antes.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = { viewModel.importar() },
                enabled = !state.importando,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VerdeSms),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (state.importando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Importar SMS de los últimos 30 días")
                }
            }
            OutlinedButton(
                onClick = onVerDetectados,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Ver gastos detectados", color = VerdeSms)
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (mostrarDialogo) {
        DialogoRemitente(
            onCancelar = { mostrarDialogo = false },
            onAgregar = { nombre, numero ->
                mostrarDialogo = false
                viewModel.agregarRemitente(nombre, numero)
            }
        )
    }
}

@Composable
private fun TarjetaSms(contenido: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF5F7F6),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            contenido()
        }
    }
}

@Composable
private fun OpcionModo(texto: String, seleccionada: Boolean, onClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(
            selected = seleccionada,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = VerdeSms)
        )
        Text(texto)
    }
}

@Composable
private fun DialogoRemitente(onCancelar: () -> Unit, onAgregar: (String, String) -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var numero by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Agregar remitente") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del banco") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = numero,
                    onValueChange = { numero = it },
                    label = { Text("Número que envía los SMS") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAgregar(nombre, numero) },
                enabled = nombre.isNotBlank() && numero.isNotBlank()
            ) { Text("Agregar", color = VerdeSms) }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}
