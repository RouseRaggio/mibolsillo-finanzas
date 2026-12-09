package co.edu.iub.mibolsillo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.ui.components.BarraSuperior
import co.edu.iub.mibolsillo.ui.components.CampoTexto
import co.edu.iub.mibolsillo.viewModel.AuthViewModel

@Composable
fun LoginScreen(
    onVolver: () -> Unit,
    onIngresado: () -> Unit,
    onRecuperar: () -> Unit,
    onRegistro: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val estado = viewModel.uiState

    Scaffold(topBar = { BarraSuperior("Iniciar sesión", onVolver) }) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            CampoTexto(
                estado.correo, viewModel::cambiarCorreo, "Correo electrónico",
                error = estado.errorCorreo, teclado = KeyboardType.Email
            )
            CampoTexto(
                estado.contrasena, viewModel::cambiarContrasena, "Contraseña",
                error = estado.errorContrasena, esContrasena = true
            )
            if (estado.error != null) {
                Text(estado.error, color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = { viewModel.iniciarSesion(onIngresado) },
                enabled = !estado.cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                if (estado.cargando) {
                    CircularProgressIndicator(modifier = Modifier.padding(2.dp), strokeWidth = 2.dp)
                } else {
                    Text("Iniciar sesión")
                }
            }
            TextButton(onClick = onRecuperar, modifier = Modifier.fillMaxWidth()) {
                Text("¿Olvidaste tu contraseña?")
            }
            TextButton(onClick = onRegistro, modifier = Modifier.fillMaxWidth()) {
                Text("¿No tienes cuenta? Crear cuenta")
            }
        }
    }
}
