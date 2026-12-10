# MiBolsillo — plan de ejecución y contrato

Fuente: `C:\Users\User\Downloads\Propuesta_MiBolsillo_v2.pdf` (9 módulos, 18 prediseños).
Fecha de referencia: diciembre de 2026. Moneda COP, montos enteros (`Long` / `int`, sin decimales).

## Carpetas

```
MiBolsillo/
├── mibolsillo-backend/     Python 3 + FastAPI + SQLAlchemy 2 + PyMySQL + MySQL (Laragon, root sin clave, puerto 3306)
├── MiBolsilloApp/          Android (Kotlin + Compose), paquete co.edu.iub.mibolsillo
└── _staging_sms_asistente/ (temporal) código del agente C antes de unirlo a la app
```

## Reglas para todos

- Esquema de clase: el mismo de `MySuperApp/` (capas `domain/model`, `domain/repository`, `domain/usecase` con `operator fun invoke`,
  `data/remote` (Retrofit), `data/remote/request|response`, `data/mapper/request|response`, `data/repository`, `di/` (Hilt `@Module`, `@Binds`, `@Provides`),
  `viewModel/` (`@HiltViewModel`, `var uiState by mutableStateOf(...)` con `private set`), `ui/state`, `ui/screens`, `ui/components`, `ui/theme`, `navigation/`).
  Referencia ya funcionando con Hilt y el mismo esquema: `Galeria/GaleriaApp/`.
- Sencillo. Nada de Room, DataStore, OkHttp interceptors, Coil, librerías de gráficos ni material-icons. Íconos = vector drawables propios en `res/drawable`.
- Todo texto visible en español.
- Si algo no se vio en clase (permisos SMS, BroadcastReceiver, etc.), comentario corto en el código diciendo para qué sirve.

## Contrato de la API REST (backend en `http://localhost:8000`, desde el emulador `http://10.0.2.2:8000/`)

JSON en snake_case. Fechas como texto `"2026-12-09T12:41:00"` (hora local, sin zona). Errores: `{"detail": "mensaje en español"}` con 400/401/404/409.
Todo lo que no es `/auth/registro`, `/auth/login` ni `/auth/recuperar` exige el encabezado `Authorization: Bearer <token>` (401 si falta o es inválido).

Objetos:
- Usuario: `{id, nombre, correo, fecha_registro, moneda, notificaciones, modo_oscuro}`
- Categoria: `{id, nombre, tipo, descripcion, color, movimientos}` — `tipo` = `"INGRESO"|"GASTO"`, `color` = `"#E67E22"`, `movimientos` = cantidad asociada
- Movimiento: `{id, tipo, monto, descripcion, fecha, categoria_id, categoria_nombre, categoria_color, observaciones, origen}` — `origen` = `"MANUAL"|"SMS"|"ASISTENTE"`
- Detectado: `{id, banco, tipo_movimiento, monto, comercio, fecha, ultimos_digitos, estado, categoria_id, categoria_nombre, categoria_color}` — `estado` = `"POR_REVISAR"|"REGISTRADO"|"IGNORADO"`, `tipo_movimiento` = `"COMPRA"|"RETIRO"|"TRANSFERENCIA"|"PAGO"`
- Remitente: `{id, nombre, remitente, activo}`
- Meta: `{id, categoria_id, categoria_nombre, limite, gastado, porcentaje}`
- MensajeChat: `{id, rol, texto, fecha, movimiento_id}` — `rol` = `"usuario"|"asistente"`, `movimiento_id` puede ser null

| Método | Ruta | Cuerpo | Respuesta |
|---|---|---|---|
| POST | /auth/registro | `{nombre, correo, contrasena}` | 201 `{token, usuario}` |
| POST | /auth/login | `{correo, contrasena}` | `{token, usuario}` |
| POST | /auth/recuperar | `{correo}` | `{mensaje}` (simulado, no envía correo) |
| POST | /auth/logout | — | 204 |
| GET | /perfil | — | Usuario |
| PUT | /perfil | `{nombre, correo}` | Usuario |
| PUT | /perfil/contrasena | `{actual, nueva}` | `{mensaje}` |
| PUT | /perfil/preferencias | `{notificaciones, modo_oscuro}` | Usuario |
| GET | /resumen | — | `{saldo, total_ingresos, total_gastos, mes, recientes:[Movimiento x5], detectados_pendientes, alertas:[texto]}` |
| GET | /movimientos?tipo=&buscar=&mes=2026-12 | — | [Movimiento] (fecha desc) |
| GET | /movimientos/{id} | — | Movimiento |
| POST | /movimientos | `{tipo, monto, descripcion, fecha, categoria_id, observaciones}` | 201 Movimiento |
| PUT | /movimientos/{id} | igual | Movimiento |
| DELETE | /movimientos/{id} | — | 204 |
| GET | /categorias?tipo= | — | [Categoria] |
| POST | /categorias | `{nombre, tipo, descripcion, color}` | 201 Categoria |
| PUT | /categorias/{id} | igual | Categoria |
| DELETE | /categorias/{id} | — | 204, o 409 si tiene movimientos |
| GET | /reportes?periodo=SEMANA\|MES\|ANIO | — | `{ingresos, gastos, saldo, barras:[{etiqueta, ingresos, gastos}] (4 últimos periodos), por_categoria:[{categoria, color, total, porcentaje}]}` |
| GET | /sms/config | — | `{activa, modo, remitentes:[Remitente]}` — `modo` = `"CONFIRMAR"|"AUTOMATICO"` |
| PUT | /sms/config | `{activa, modo}` | config |
| POST | /sms/remitentes | `{nombre, remitente}` | 201 Remitente |
| PUT | /sms/remitentes/{id} | `{activo}` | Remitente |
| DELETE | /sms/remitentes/{id} | — | 204 |
| POST | /sms/detectados | `{hash, banco, tipo_movimiento, monto, comercio, fecha, ultimos_digitos}` | 201 Detectado (si el hash ya existe: 200 con el existente; si modo AUTOMATICO queda REGISTRADO y crea el movimiento) |
| GET | /sms/detectados?estado= | — | [Detectado] |
| GET | /sms/detectados/{id} | — | Detectado |
| POST | /sms/detectados/{id}/confirmar | `{monto, descripcion, categoria_id, fecha, guardar_regla}` | Movimiento (origen SMS) |
| POST | /sms/detectados/{id}/ignorar | — | 204 |
| POST | /sms/detectados/confirmar-todos | — | `{registrados}` |
| POST | /asistente/mensaje | `{mensaje}` | `{respuesta, movimiento_id, sugerencias:[texto]}` (503 `{detail}` si falta `GEMINI_API_KEY`) |
| GET | /asistente/historial | — | [MensajeChat] |
| DELETE | /asistente/historial | — | 204 |
| POST | /asistente/deshacer/{movimiento_id} | — | 204 (solo movimientos con origen ASISTENTE) |
| GET | /metas | — | [Meta] |
| POST | /metas | `{categoria_id, limite}` | 201 Meta |
| DELETE | /metas/{id} | — | 204 |

Categorías por defecto al registrarse — INGRESO: Salario, Bonificaciones, Ventas, Otros ingresos. GASTO: Alimentación, Transporte, Educación, Servicios públicos, Entretenimiento, Salud, Otros gastos.
Remitentes por defecto: Banco A `891333` (activo), Billetera B `85432` (activo), Banco C `87400` (inactivo).

## Formatos de SMS (se analizan en el teléfono, nunca se envía el texto completo)

- Banco A: `Banco A le informa Compra por $85.400 en SUPERMERCADO CENTRAL 09/12/2026 12:41 T.Deb *4821` (también `Retiro por`, `Pago por`, `Transferencia por`)
- Billetera B: `Billetera B: Pagaste $14.900 a APP DE TRANSPORTE el 09/12/2026 08:05. Tarjeta *1290`
- `hash` = SHA-256 de `remitente|fecha|monto` (para no duplicar).

## Firmas compartidas en la app (las crea el agente B; el agente C solo las usa)

```kotlin
// co.edu.iub.mibolsillo.domain.model
enum class TipoMovimiento { INGRESO, GASTO }
data class Categoria(val id: Long, val nombre: String, val tipo: TipoMovimiento, val descripcion: String, val color: String, val movimientos: Int)

// co.edu.iub.mibolsillo.domain.usecase
class ListarCategoriasUseCase { suspend operator fun invoke(tipo: TipoMovimiento?): List<Categoria> }

// co.edu.iub.mibolsillo.data.local  (@Singleton, @Inject constructor())
class SesionManager { var token: String?; fun encabezado(): String /* "Bearer $token" */ }

// co.edu.iub.mibolsillo.ui.components  (Formatos.kt)
fun formatoPesos(valor: Long): String          // "$ 1.250.000"
fun colorDesdeHex(hex: String): Color
fun fechaCorta(fecha: String): String          // "09/12/2026 12:41"

// co.edu.iub.mibolsillo.di.NetworkModule  provee @Singleton Retrofit (BASE_URL "http://10.0.2.2:8000/") y Gson
```

Pantallas del agente C (`co.edu.iub.mibolsillo.ui.screens`), cada una con su `hiltViewModel()` adentro:

```kotlin
@Composable fun ActivarSmsScreen(onVolver: () -> Unit, onActivado: () -> Unit)          // ruta "sms_activar"
@Composable fun ConfigSmsScreen(onVolver: () -> Unit, onVerDetectados: () -> Unit)      // ruta "sms_config"
@Composable fun GastosDetectadosScreen(onVolver: () -> Unit, onRevisar: (Long) -> Unit) // ruta "sms_detectados"
@Composable fun RevisarGastoScreen(detectadoId: Long, onVolver: () -> Unit, onGuardado: () -> Unit) // ruta "sms_revisar/{detectadoId}"
@Composable fun AsistenteScreen(onVolver: () -> Unit)                                    // ruta "asistente" (pestaña inferior)
```

Manifest (agente B): permisos `INTERNET`, `RECEIVE_SMS`, `READ_SMS`; receptor `.data.sms.SmsReceiver` con
`android.provider.Telephony.SMS_RECEIVED` y `android:permission="android.permission.BROADCAST_SMS"`.

## Reparto

- **Agente A** — backend completo + datos de prueba + `pytest`/curl de humo.
- **Agente B** — proyecto Android, módulos 1 a 7, navegación con barra inferior (Inicio, Movimientos, Asistente, Reportes, Perfil), stubs temporales de las 5 pantallas de C.
- **Agente C** — módulos 8 (SMS) y 9 (Bolsi) del lado Android, en `_staging_sms_asistente/` con la misma estructura de paquetes.
- **Principal (Opus)** — revisa, une C en la app, compila, prueba en el emulador, README.
