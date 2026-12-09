package co.edu.iub.mibolsillo.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.mibolsillo.R
import co.edu.iub.mibolsillo.ui.components.AvisoSms
import co.edu.iub.mibolsillo.ui.components.BarraTituloSms
import co.edu.iub.mibolsillo.ui.components.RojoSms
import co.edu.iub.mibolsillo.ui.components.VerdeClaroSms
import co.edu.iub.mibolsillo.ui.components.VerdeSms
import co.edu.iub.mibolsillo.viewModel.SmsViewModel

// Permisos peligrosos de SMS (no vistos en clase): RECEIVE_SMS avisa cuando llega un mensaje
// y READ_SMS permite leer los que ya están en la bandeja.
private val PERMISOS_SMS = arrayOf(
    Manifest.permission.RECEIVE_SMS,
    Manifest.permission.READ_SMS
)

@Composable
fun ActivarSmsScreen(onVolver: () -> Unit, onActivado: () -> Unit) {
    val viewModel: SmsViewModel = hiltViewModel()
    val state = viewModel.uiState
    val context = LocalContext.current

    // Diálogo del sistema que pide los dos permisos juntos
    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        if (resultado.values.all { it }) {
            viewModel.activarYImportar(onActivado)
        } else {
            viewModel.permisoDenegado()
        }
    }

    // Si ya estaban concedidos no hay nada que pedir
    LaunchedEffect(Unit) {
        val concedidos = PERMISOS_SMS.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (concedidos) onActivado()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding() // deja libre la barra de gestos del teléfono
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        BarraTituloSms(titulo = "Lectura de SMS", onVolver = onVolver)
        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(96.dp)
                .background(VerdeClaroSms, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_sms_sobre),
                contentDescription = null,
                tint = VerdeSms,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(Modifier.height(20.dp))

        Text(
            text = "Registra tus gastos sin escribir nada",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "MiBolsillo puede leer los SMS de tu banco y convertirlos en gastos para que solo tengas que confirmarlos.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF5F7F6),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Qué hacemos", fontWeight = FontWeight.Bold, color = VerdeSms)
                ItemLista(R.drawable.ic_sms_check, VerdeSms, "Leemos solo los SMS de los bancos que elijas")
                ItemLista(R.drawable.ic_sms_check, VerdeSms, "Detectamos el monto, el comercio y la fecha")
                ItemLista(R.drawable.ic_sms_check, VerdeSms, "Te pedimos confirmar antes de registrar")
                Spacer(Modifier.height(4.dp))
                Text("Qué no hacemos", fontWeight = FontWeight.Bold, color = RojoSms)
                ItemLista(R.drawable.ic_sms_cerrar, RojoSms, "No enviamos el texto de tus mensajes al servidor")
                ItemLista(R.drawable.ic_sms_cerrar, RojoSms, "No leemos chats ni mensajes personales")
                ItemLista(R.drawable.ic_sms_cerrar, RojoSms, "No compartimos tus datos con terceros")
            }
        }
        Spacer(Modifier.height(20.dp))

        if (state.permisoDenegado) {
            AvisoSms(
                texto = "Sin el permiso no podemos leer tus SMS, pero puedes seguir usando la app y registrar tus gastos a mano.",
                esError = true
            )
            Spacer(Modifier.height(12.dp))
        }
        if (state.error != null) {
            AvisoSms(texto = state.error, esError = true)
            Spacer(Modifier.height(12.dp))
        }

        Button(
            onClick = { permisoLauncher.launch(PERMISOS_SMS) },
            enabled = !state.activando,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VerdeSms),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (state.activando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Permitir acceso a SMS")
            }
        }
        TextButton(
            onClick = onVolver,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Ahora no, prefiero registrar a mano", color = VerdeSms)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ItemLista(icono: Int, color: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            painter = painterResource(icono),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Text(texto, style = MaterialTheme.typography.bodyMedium)
    }
}
