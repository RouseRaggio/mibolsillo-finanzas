package co.edu.iub.mibolsillo.data.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import co.edu.iub.mibolsillo.data.local.SesionManager
import co.edu.iub.mibolsillo.domain.usecase.ObtenerConfigSmsUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Puente para que Hilt entregue sus objetos a este receptor. Se usa EntryPoint en lugar de
// @AndroidEntryPoint porque en Kotlin llamar a super.onReceive() de un BroadcastReceiver
// (método abstracto) puede no compilar; el resultado para el usuario es el mismo.
@EntryPoint
@InstallIn(SingletonComponent::class)
interface SmsReceiverEntryPoint {
    fun sesionManager(): SesionManager
    fun obtenerConfigSms(): ObtenerConfigSmsUseCase
    fun lectorSms(): LectorSms
}

// BroadcastReceiver (no visto en clase): Android lo despierta cada vez que llega un SMS,
// aunque la app esté cerrada. Está declarado en el AndroidManifest con SMS_RECEIVED.
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val entrada = EntryPointAccessors.fromApplication(
            context.applicationContext,
            SmsReceiverEntryPoint::class.java
        )

        // Sin sesión iniciada no hay a quién registrarle el gasto
        if (entrada.sesionManager().token.isNullOrBlank()) return

        // Un SMS largo llega en varias partes: se juntan en un solo texto
        val partes = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (partes.isNullOrEmpty()) return
        val direccion = partes[0].originatingAddress ?: return
        val texto = partes.joinToString("") { it.messageBody ?: "" }
        val fecha = partes[0].timestampMillis

        // Si no parece un movimiento bancario, no se hace ninguna llamada de red
        if (SmsParser.analizar(texto, fecha) == null) return

        // goAsync() da unos segundos extra para terminar el trabajo de red antes de que Android cierre el receptor
        val pendiente = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val obtenerConfig = entrada.obtenerConfigSms()
                val config = obtenerConfig()
                if (config.activa) {
                    val activos = config.remitentes.filter { it.activo }
                    entrada.lectorSms().procesarSms(direccion, texto, activos, fecha)
                }
            } catch (e: Exception) {
                Log.e("SmsReceiver", "No se pudo registrar el SMS", e)
            } finally {
                pendiente.finish()
            }
        }
    }
}
