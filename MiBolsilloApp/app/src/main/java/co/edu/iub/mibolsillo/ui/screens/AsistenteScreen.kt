package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.R
import co.edu.iub.mibolsillo.domain.model.MensajeChat
import co.edu.iub.mibolsillo.ui.components.BarraTituloSms
import co.edu.iub.mibolsillo.ui.components.ChipSms
import co.edu.iub.mibolsillo.ui.components.GrisSms
import co.edu.iub.mibolsillo.ui.components.RojoSms
import co.edu.iub.mibolsillo.ui.components.VerdeSms
import co.edu.iub.mibolsillo.viewModel.AsistenteViewModel

@Composable
fun AsistenteScreen(onVolver: () -> Unit) {
    val viewModel: AsistenteViewModel = hiltViewModel()
    val state = viewModel.uiState
    val listState = rememberLazyListState()
    var confirmarBorrado by remember { mutableStateOf(false) }

    // Al entrar se carga el historial de la conversación
    LaunchedEffect(Unit) { viewModel.cargarHistorial() }

    // Cada vez que hay un mensaje nuevo (o aparece "escribiendo") la lista baja al último
    val totalItems = state.mensajes.size + if (state.enviando) 1 else 0
    LaunchedEffect(totalItems) {
        if (totalItems > 0) listState.animateScrollToItem(totalItems - 1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        BarraTituloSms(
            titulo = "Bolsi · Asistente",
            onVolver = onVolver,
            acciones = {
                IconButton(onClick = { confirmarBorrado = true }) {
                    Icon(painterResource(R.drawable.ic_bolsi_borrar), contentDescription = "Borrar historial")
                }
            }
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state.mensajes.isEmpty()) {
                item {
                    Burbuja(
                        mensaje = MensajeChat(
                            0,
                            "asistente",
                            "¡Hola! Soy Bolsi. Puedo registrar un gasto o ingreso si me lo cuentas, y responder preguntas sobre tus finanzas.",
                            "",
                            null
                        ),
                        onDeshacer = {}
                    )
                }
            }
            items(state.mensajes, key = { it.id }) { mensaje ->
                Burbuja(mensaje = mensaje, onDeshacer = { viewModel.deshacer(mensaje) })
            }
            if (state.enviando) {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = GrisSms) {
                        Text(
                            text = "Bolsi está escribiendo...",
                            fontStyle = FontStyle.Italic,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Sugerencias rápidas: al tocarlas se envían como si el usuario las hubiera escrito
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            state.sugerencias.forEach { sugerencia ->
                ChipSms(
                    texto = sugerencia,
                    seleccionado = false,
                    onClick = { viewModel.enviar(sugerencia) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.entrada,
                onValueChange = { viewModel.cambiarEntrada(it) },
                placeholder = { Text("Escribe tu pregunta...") },
                shape = RoundedCornerShape(24.dp),
                maxLines = 3,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { viewModel.enviar(state.entrada) },
                enabled = state.entrada.isNotBlank() && !state.enviando,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = VerdeSms,
                    contentColor = Color.White,
                    disabledContainerColor = GrisSms,
                    disabledContentColor = Color.Gray
                )
            ) {
                Icon(painterResource(R.drawable.ic_bolsi_enviar), contentDescription = "Enviar")
            }
        }
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text("Borrar historial") },
            text = { Text("Se borrará toda la conversación con Bolsi. Los movimientos que ya registró se conservan.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarBorrado = false
                    viewModel.borrarHistorial()
                }) { Text("Borrar", color = RojoSms) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrado = false }) { Text("Cancelar") }
            }
        )
    }
}

// Burbuja de chat: usuario a la derecha (verde), asistente a la izquierda (gris), error en rojo suave
@Composable
private fun Burbuja(mensaje: MensajeChat, onDeshacer: () -> Unit) {
    val esUsuario = mensaje.rol == "usuario"
    val esError = mensaje.rol == "error"
    val fondo = when {
        esUsuario -> VerdeSms
        esError -> Color(0xFFFBE9E7)
        else -> GrisSms
    }
    val colorTexto = when {
        esUsuario -> Color.White
        esError -> RojoSms
        else -> Color(0xFF222222)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (esUsuario) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = fondo,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = mensaje.texto,
                    color = colorTexto,
                    style = MaterialTheme.typography.bodyMedium
                )
                if (mensaje.movimientoId != null) {
                    TextButton(onClick = onDeshacer) {
                        Text("Deshacer", color = RojoSms, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
