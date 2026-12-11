# MiBolsillo — Control de finanzas personales

Proyecto del parcial final de COM29 (Diseño y Desarrollo de Aplicaciones para Dispositivos Móviles), hecho a partir de la propuesta `Propuesta_MiBolsillo_v2.pdf`.

> **Entrega en dos repositorios:** la app está en https://github.com/RouseRaggio/mibolsillo-app (con la cuenta de prueba, las capturas y el manual) y el backend en https://github.com/RouseRaggio/mibolsillo-backend. Este repositorio guarda las dos partes juntas.

MiBolsillo es una app Android para registrar ingresos y gastos, organizarlos por categorías y ver reportes. Tiene además dos funciones nuevas: registra gastos leyendo los SMS que envía el banco, y trae a **Bolsi**, un asistente con inteligencia artificial que responde preguntas sobre tus finanzas.

```
MiBolsillo/
├── mibolsillo-backend/   API REST en Python (FastAPI) + MySQL
├── MiBolsilloApp/        App Android (Kotlin + Jetpack Compose)
├── evidencias/           Capturas de la app funcionando en el emulador
└── PLAN.md               Contrato de la API (rutas, campos y códigos)
```

## Los 9 módulos

| # | Módulo | Pantallas |
|---|---|---|
| 1 | Registro e inicio de sesión | Bienvenida, Crear cuenta, Iniciar sesión, Recuperar contraseña |
| 2 | Panel principal | Inicio: saldo, ingresos y gastos del mes, aviso de SMS, alertas de metas, recientes |
| 3 | Ingresos | Formulario de ingreso, detalle (editar / eliminar) |
| 4 | Gastos | Formulario de gasto, detalle, historial con filtros por tipo, mes y búsqueda |
| 5 | Categorías | Lista por tipo, crear, editar, eliminar (no deja borrar si tiene movimientos) |
| 6 | Reportes | Semana / Mes / Año, barras ingresos vs gastos, gastos por categoría |
| 7 | Perfil | Editar datos, cambiar contraseña, notificaciones, modo oscuro, cerrar sesión |
| 8 | Lectura de SMS | Activar (permiso), configurar, **Mis remitentes** (agregar, activar y eliminar los números que envían los SMS), gastos detectados, revisar gasto |
| 9 | Asistente Bolsi | Chat con historial, sugerencias, deshacer y borrar historial |

## Tecnologías

**App Android** — el mismo esquema de capas de `MySuperApp` (proyecto de clase):

```
co.edu.iub.mibolsillo
├── domain/      model, repository (interfaces), usecase (operator fun invoke)
├── data/        remote (Retrofit), request/response, mapper, repository (Impl), local (sesión), sms
├── di/          NetworkModule, RepositoryModule, UseCaseModule, SmsModule (Hilt)
├── viewModel/   @HiltViewModel con uiState (mutableStateOf + private set)
├── ui/          screens, components, state (UiState), theme
└── navigation/  AppNavigation (NavHost + barra inferior)
```

Lo visto en clase: Jetpack Compose y Material3, Navigation Compose con argumentos, ViewModel con UiState, Retrofit con Gson y corrutinas (`suspend`), Hilt (`@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel`, `@Module`, `@Binds`, `@Provides`) y casos de uso.

**Backend** — Python con FastAPI, SQLAlchemy (ORM) y PyMySQL, sobre MySQL 8. Bolsi usa Google Gemini.

### Qué es extra (no visto en clase) y para qué sirve

Cada uno tiene un comentario corto en el código.

| Extra | Dónde | Para qué sirve |
|---|---|---|
| Permisos en tiempo de ejecución (`RECEIVE_SMS`, `READ_SMS`) con `rememberLauncherForActivityResult` | `ActivarSmsScreen` | Android exige que el usuario autorice leer SMS; si dice que no, la app sigue funcionando a mano |
| `BroadcastReceiver` (`SmsReceiver`) | `data/sms` | Android lo despierta cuando llega un SMS; así el gasto se detecta solo |
| `goAsync()` + corrutina en `Dispatchers.IO` | `SmsReceiver` | Da tiempo al receptor para enviar el gasto al servidor sin bloquear el teléfono |
| `@EntryPoint` de Hilt | `SmsReceiver` | Le entrega al receptor los objetos de Hilt (sesión, casos de uso) |
| `ContentResolver` sobre `Telephony.Sms.Inbox` | `LectorSms` | Lee la bandeja de SMS de los últimos 30 días para importar compras viejas |
| Expresiones regulares (`Regex`) | `SmsParser` | Sacan del texto del SMS el monto, el comercio, la fecha y la tarjeta |
| SHA-256 (`MessageDigest`) | `LectorSms` | Huella de remitente + fecha + monto para no registrar el mismo SMS dos veces |
| `statusBarsPadding` / `navigationBarsPadding` / `imePadding` | Pantallas de SMS y chat | Que la barra de estado, la barra de gestos y el teclado no tapen el contenido |
| `FlowRow` | `MovimientoFormScreen`, `RevisarGastoScreen` | Que los chips de categoría salten de renglón |
| `OkHttpClient` con `readTimeout(60 s)` | `di/NetworkModule.kt` | Retrofit espera 10 s por defecto; Bolsi (Gemini) puede tardar más |
| `LifecycleEventEffect(ON_RESUME)` | `ui/components/AlVolver.kt` | Recarga una pantalla (por ejemplo el panel) cada vez que el usuario vuelve a ella |
| Gemini con *function calling* | Backend, `app/servicios/asistente.py` | El modelo pide datos a funciones del backend (resumen, gastos por categoría, registrar, metas) en vez de inventar cifras |

**Privacidad:** el texto completo del SMS nunca sale del teléfono. Al servidor solo llegan el banco, el tipo, el monto, el comercio, la fecha y los últimos dígitos de la tarjeta. La clave de Gemini vive solo en el servidor (variable de entorno), nunca en la app.

## Cómo ejecutar

### 1. Base de datos

Arranca MySQL de Laragon (usuario `root` sin contraseña, puerto 3306). El backend crea la base `mibolsillo` y sus tablas solo. Si tu MySQL usa otra clave, define `DB_URL`, por ejemplo `mysql+pymysql://root:clave@localhost:3306/mibolsillo`.

### 2. Backend

Desde `mibolsillo-backend`:

```powershell
pip install -r requirements.txt
```

```powershell
python seed.py
```

`seed.py` crea el usuario de prueba con datos de septiembre a diciembre de 2026 (el correo y la contraseña aparecen en el propio archivo y en la salida del comando).

Para que Bolsi responda, saca una clave gratuita en Google AI Studio (aistudio.google.com) y ponla en la misma terminal antes de arrancar:

```powershell
$env:GEMINI_API_KEY = "tu-clave"
```

```powershell
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

También puedes arrancarlo con `& .\iniciar_backend.ps1` (desde `mibolsillo-backend`): pide la clave sin mostrarla en pantalla y luego inicia uvicorn.

Para probar en un celular por cable USB: cambia `BASE_URL` en `di/NetworkModule.kt` a `http://localhost:8000/`, conecta el teléfono y ejecuta `adb reverse tcp:8000 tcp:8000`.

Sin la clave todo funciona menos Bolsi, que responde "El asistente no está configurado: falta GEMINI_API_KEY en el servidor". El modelo por defecto es `gemini-3.8-flash`; si Google lo cambia, define `GEMINI_MODEL` (por ejemplo `gemini-3.1-flash-lite`).

### 3. App

Abre `MiBolsilloApp` en Android Studio y ejecútala en el emulador. La app llama a `http://10.0.2.2:8000/`, que es el computador visto desde el emulador. En un teléfono real cambia `BASE_URL` en `di/NetworkModule.kt` por la IP del computador en la red.

### 4. Probar la lectura de SMS en el emulador

Con la lectura activada en la app, envía SMS de prueba al emulador:

```powershell
adb emu sms send 891333 'Banco A le informa Compra por $85.400 en SUPERMERCADO CENTRAL 09/12/2026 12:41 T.Deb *4821'
```

```powershell
adb emu sms send 85432 'Billetera B: Pagaste $14.900 a APP DE TRANSPORTE el 09/12/2026 08:05. Tarjeta *1290'
```

Los remitentes `891333` (Banco A) y `85432` (Billetera B) vienen activos por defecto; `87400` (Banco C) viene apagado.

La app entiende tres formatos de SMS:

| Formato | Ejemplo | Fecha |
|---|---|---|
| Banco | `Banco A le informa Compra por $85.400 en SUPERMERCADO CENTRAL 09/12/2026 12:41 T.Deb *4821` | La del texto |
| Billetera | `Billetera B: Pagaste $14.900 a APP DE TRANSPORTE el 09/12/2026 08:05. Tarjeta *1290` | La del texto |
| Sin fecha (Nequi) | `NEQUI: Pagaste 12.080,00 en TIENDAS ARA` | La hora en que llegó el SMS |

Para leer los SMS de otro banco o billetera, agrega su número en **Perfil → Lectura de SMS → + Agregar o eliminar remitentes** (Nequi: `890706`).
Prueba en el emulador: `adb emu sms send 890706 'NEQUI: Pagaste 12.080,00 en TIENDAS ARA'`.

## Pruebas realizadas

En el emulador Pixel 8 contra el backend local:

- Inicio de sesión con el usuario de prueba y panel con saldo, totales del mes, aviso de 3 gastos por SMS y alerta de la meta de Alimentación.
- Nuevo gasto: la validación avisa "Escribe un monto mayor a cero"; con datos válidos se guarda y aparece en el panel.
- Historial, detalle, categorías, nueva categoría, reportes y perfil.
- Modo oscuro: cambia el tema de toda la app al instante.
- Lectura de SMS: el diálogo de permiso de Android, la importación de un SMS que ya estaba en la bandeja (Restaurante El Sabor, sugerido en Alimentación) y un SMS que llegó en vivo con la app abierta (Farmacia La Salud, sugerido en Salud).
- Revisar gasto con "Usar siempre esta categoría": crea el movimiento con origen SMS.
- Bolsi sin clave: muestra el aviso del servidor en una burbuja roja.

En el backend, con curl y scripts: registro, login, 401 sin token, CRUD de movimientos y categorías, 409 al borrar una categoría con movimientos, reportes de los 3 periodos, SMS duplicados (no se repiten), reglas por comercio, modo automático, metas y las 5 herramientas de Bolsi llamadas directamente.

**No probado:** Bolsi respondiendo con Gemini de verdad, porque hace falta tu clave. El código llega hasta Google (con una clave falsa Google responde "API key not valid" y la app lo muestra como error).

## Limitaciones

- La sesión se guarda en memoria: si se cierra la app, hay que iniciar sesión otra vez, y los SMS que lleguen con la app cerrada no se registran (se pueden importar después con "Importar SMS de los últimos 30 días").
- Recuperar contraseña es simulado: responde el mensaje pero no envía correo.
- Las fechas se toman de la hora del teléfono; el emulador suele estar en hora UTC.
- No se publica en Google Play (exigiría declarar el uso de permisos de SMS, como dice la propuesta).
