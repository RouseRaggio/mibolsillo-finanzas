package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.ui.components.BarraSuperior
import co.edu.iub.mibolsillo.ui.components.CampoTexto
import co.edu.iub.mibolsillo.viewModel.AuthViewModel

@Composable
fun RegistroScreen(
    onVolver: () -> Unit,
    onRegistrado: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val estado = viewModel.uiState

    Scaffold(topBar = { BarraSuperior("Crear cuenta", onVolver) }) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            CampoTexto(estado.nombre, viewModel::cambiarNombre, "Nombre completo", error = estado.errorNombre)
            CampoTexto(
                estado.correo, viewModel::cambiarCorreo, "Correo electrónico",
                error = estado.errorCorreo, teclado = KeyboardType.Email
            )
            CampoTexto(
                estado.contrasena, viewModel::cambiarContrasena, "Contraseña",
                error = estado.errorContrasena, esContrasena = true
            )
            CampoTexto(
                estado.confirmar, viewModel::cambiarConfirmar, "Confirmar contraseña",
                error = estado.errorConfirmar, esContrasena = true
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = estado.terminos, onCheckedChange = viewModel::cambiarTerminos)
                Text("Acepto los términos y condiciones")
            }
            if (estado.errorTerminos != null) {
                Text(
                    estado.errorTerminos,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (estado.error != null) {
                Text(estado.error, color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = { viewModel.registrar(onRegistrado) },
                enabled = !estado.cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                if (estado.cargando) {
                    CircularProgressIndicator(modifier = Modifier.padding(2.dp), strokeWidth = 2.dp)
                } else {
                    Text("Crear cuenta")
                }
            }
        }
    }
}
