package com.dujani.artex

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.zip.ZipFile

// Tokens medidos de las imágenes aprobadas (fondo #F8F8FA en 0002, morado #6B34DB)
val Fondo = Color(0xFFF8F7FA); val Tarjeta = Color.White; val Borde = Color(0xFFE3E0EA)
val Morado = Color(0xFF6B34DB); val MoradoOscuro = Color(0xFF2B1454)
val Texto = Color(0xFF1C1A24); val Suave = Color(0xFF6E6A7E); val Rojo = Color(0xFFC62828)
val Verde = Color(0xFF1B7A43); val Ambar = Color(0xFF9A6A00)

val GRUPOS: List<Pair<String, List<String>>> = listOf(
    "Resumen" to listOf("Panel", "Chat"),
    "Trabajos" to listOf("Tareas", "Hallazgos", "Activos", "Sincronización de activos", "Espacio de trabajo"),
    "Evidencia" to listOf("Tráfico", "Navegador", "Ejecución de herramientas", "Grabación LLM"),
    "IA y herramientas" to listOf("Modelos LLM", "Agentes", "Habilidades", "Herramientas", "MCP"),
    "Protecciones" to listOf("Reglas de intercepción", "Intercepción de activos", "Registros de aprobación"),
    "Administración" to listOf("Notificaciones", "Bot de chat", "Registros", "Ajustes del sistema"),
)
val PESTANAS = listOf("Sesiones", "Resumen general", "Grafo de exploración", "Difusión", "Dreamer",
    "Hallazgos", "Reverificaciones", "Activos de prueba", "Credenciales", "Cobertura de activos",
    "Aprobación de intercepción", "Informe")
val BARRA = listOf("Panel", "Tareas", "Hallazgos", "Activos", "Más")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Morado, background = Fondo, surface = Tarjeta)) { App() } }
    }
}

@Composable
fun Logo(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val bmp = remember {
        runCatching {
            val b64 = ctx.assets.open("logo.b64").bufferedReader().readText()
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
    if (bmp != null) Image(bmp, "ARTEX", modifier) else Text("ARTEX", fontWeight = FontWeight.Black, color = Morado)
}

@Composable
fun Cabecera() {
    Row(Modifier.fillMaxWidth().background(Tarjeta).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Logo(Modifier.size(38.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text("ARTEX", fontWeight = FontWeight.Black, fontSize = 19.sp, color = Texto)
            Text("SEGURIDAD OFENSIVA", fontSize = 10.sp, letterSpacing = 2.sp, color = Morado, fontWeight = FontWeight.Bold)
        }
    }
    HorizontalDivider(color = Borde)
}

@Composable
fun TarjetaRelieve(modifier: Modifier = Modifier, contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.shadow(6.dp, RoundedCornerShape(16.dp), ambientColor = Morado.copy(alpha = .25f))
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFF3F0FA))))
            .border(1.dp, Borde, RoundedCornerShape(16.dp)).padding(16.dp),
        content = contenido
    )
}

@Composable
fun Proximamente(motivo: String) {
    Text("PRÓXIMAMENTE", color = Rojo, fontWeight = FontWeight.Black, fontSize = 12.sp)
    Text(motivo, color = Suave, fontSize = 13.sp)
}

@Composable
fun App() {
    val ctx = LocalContext.current
    var entorno by remember { mutableStateOf<String?>(null) } // Local / Remoto
    var base by remember { mutableStateOf("") }
    var token by remember { mutableStateOf<String?>(null) }
    var destino by remember { mutableStateOf("Panel") }
    var rutaAbierta by remember { mutableStateOf<Ruta?>(null) }
    LaunchedEffect(Unit) { Sesion.leer(ctx)?.let { base = it.first; token = it.second; entorno = "Remoto" } }

    Column(Modifier.fillMaxSize().background(Fondo)) {
        Cabecera()
        Box(Modifier.weight(1f)) {
            when {
                entorno == null -> PantallaEntorno { entorno = it }
                entorno == "Remoto" && token == null -> PantallaAcceso(
                    alEntrar = { b, t -> base = b; token = t; Sesion.guardar(ctx, b, t) },
                    alLocal = { entorno = "Local" })
                rutaAbierta != null -> PantallaOperacion(rutaAbierta!!, base, token, entorno == "Local") { rutaAbierta = null }
                destino == "Más" -> PantallaMas { destino = it }
                destino == "Panel" -> PantallaPanel(base, token, entorno == "Local") { destino = it }
                destino == "Tareas" -> PantallaTareas(base, token, entorno == "Local") { rutaAbierta = it }
                else -> PantallaDestino(destino, base, token, entorno == "Local") { rutaAbierta = it }
            }
        }
        if (entorno != null && (entorno == "Local" || token != null)) {
            HorizontalDivider(color = Borde)
            Row(Modifier.fillMaxWidth().background(Tarjeta).padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround) {
                BARRA.forEach { nombre ->
                    val activo = destino == nombre || (nombre == "Más" && destino !in BARRA)
                    Column(Modifier.clickable { destino = nombre; rutaAbierta = null }.padding(horizontal = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (activo) "●" else "○", color = if (activo) Morado else Suave, fontSize = 12.sp)
                        Text(nombre, color = if (activo) Morado else Suave,
                            fontWeight = if (activo) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaEntorno(alElegir: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center) {
        Text("Elegir entorno", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Texto)
        Text("Un solo APK. Local honesto en el teléfono o Remoto directo a tu servidor ARTEX, sin intermediarios.",
            color = Suave, modifier = Modifier.padding(vertical = 8.dp))
        TarjetaRelieve(Modifier.fillMaxWidth().clickable { alElegir("Local") }) {
            Text("Local", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Texto)
            Text("Caché y cola cifradas, extractor de superficie APK sin ejecutar, LLM por API. " +
                "Lo que exige servidor Linux, Docker o aislamiento se declara PRÓXIMAMENTE en rojo.", color = Suave)
        }
        Spacer(Modifier.height(14.dp))
        TarjetaRelieve(Modifier.fillMaxWidth().clickable { alElegir("Remoto") }) {
            Text("Remoto", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Texto)
            Text("Conexión directa a la dirección de tu servidor, TLS validado, sesión cifrada en Keystore. " +
                "Paridad completa con el servidor.", color = Suave)
        }
    }
}

@Composable
fun PantallaAcceso(alEntrar: (String, String) -> Unit, alLocal: () -> Unit) {
    var servidor by remember { mutableStateOf("https://") }
    var usuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var estado by remember { mutableStateOf("") }
    var ocupado by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center) {
        Text("Acceso", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Texto)
        Text("La contraseña nunca se guarda; la sesión queda cifrada en Keystore.", color = Suave,
            modifier = Modifier.padding(vertical = 8.dp))
        OutlinedTextField(servidor, { servidor = it }, label = { Text("Dirección del servidor") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(usuario, { usuario = it }, label = { Text("Usuario") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(clave, { clave = it }, label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(14.dp))
        Button(onClick = {
            ocupado = true; estado = "Conectando directo…"
            scope.launch {
                try {
                    val r = withContext(Dispatchers.IO) {
                        Red.pedir(servidor, Ruta("POST", "/api/auth/login", "Acceso"), null,
                            mapOf("username" to usuario, "password" to clave))
                    }
                    val t = Red.extraerToken(r.cuerpo)
                    if (r.codigo in 200..299 && t != null) { clave = ""; alEntrar(servidor.trimEnd('/'), t) }
                    else estado = "ERROR ${r.codigo}: ${r.cuerpo.take(300)}"
                } catch (e: Exception) { estado = "ERROR: ${e.message}" }
                ocupado = false
            }
        }, enabled = !ocupado, modifier = Modifier.fillMaxWidth()) { Text("Entrar") }
        TextButton(onClick = alLocal, modifier = Modifier.fillMaxWidth()) { Text("Usar Local sin servidor") }
        if (estado.isNotEmpty()) Text(estado, color = if (estado.startsWith("ERROR")) Rojo else Suave)
    }
}

@Composable
fun PantallaPanel(base: String, token: String?, local: Boolean, ir: (String) -> Unit) {
    var datos by remember { mutableStateOf(if (local) "" else "Cargando datos reales del servidor…") }
    LaunchedEffect(base, token, local) {
        if (!local) datos = try {
            val r = withContext(Dispatchers.IO) { Red.pedir(base, Ruta("GET", "/api/stats", "Panel"), token, emptyMap()) }
            if (r.codigo in 200..299) r.cuerpo.take(1200) else "ERROR ${r.codigo}: ${r.cuerpo.take(300)}"
        } catch (e: Exception) { "Sin conexión: ${e.message}" }
    }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Panel", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Texto) }
        item {
            TarjetaRelieve(Modifier.fillMaxWidth()) {
                Text("Relieve 3D de activos", fontWeight = FontWeight.Bold, color = Texto)
                Text("Motor OpenGL ES 2.0 dentro de la aplicación. Arrastra para girar.", color = Suave, fontSize = 12.sp)
                val vista = remember { mutableStateOf<Vista3D?>(null) }
                AndroidView(factory = { c -> Vista3D(c).also { vista.value = it } },
                    modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp))
                        .pointerInput(Unit) {
                            detectDragGestures { cambio, arrastre ->
                                cambio.consume(); vista.value?.girar(arrastre.x, arrastre.y)
                            }
                        })
                TextButton(onClick = { vista.value?.vistaInicial() }) { Text("Vista inicial") }
            }
        }
        item {
            TarjetaRelieve(Modifier.fillMaxWidth()) {
                Text(if (local) "Modo Local" else "Datos del servidor", fontWeight = FontWeight.Bold, color = Texto)
                if (local) Proximamente("Sin servidor no hay métricas reales; no se inventan cifras. " +
                    "Conecta en Remoto o usa las funciones Local de Más.")
                else Text(datos, color = Suave, fontSize = 13.sp)
            }
        }
        item {
            TarjetaRelieve(Modifier.fillMaxWidth()) {
                Text("Catálogo del servidor", fontWeight = FontWeight.Bold, color = Texto)
                Text("${Catalogo.total} rutas del código original, cada una en su apartado real, " +
                    "con formulario campo a campo y confirmación antes de escritura o borrado.", color = Suave)
                TextButton(onClick = { ir("Más") }) { Text("Ver los 23 destinos") }
            }
        }
    }
}

@Composable
fun PantallaMas(ir: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Más", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Texto) }
        GRUPOS.forEach { (grupo, destinos) ->
            item { Text(grupo.uppercase(), color = Morado, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp) }
            items(destinos) { d ->
                TarjetaRelieve(Modifier.fillMaxWidth().clickable { ir(d) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(d, fontWeight = FontWeight.SemiBold, color = Texto, modifier = Modifier.weight(1f))
                        Text("${Catalogo.porDestino(mapearDestino(d)).size} operaciones", color = Suave, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

fun mapearDestino(d: String): String = when (d) {
    "Sincronización de activos" -> "Sincronización"
    "Ejecución de herramientas" -> "Herramientas"
    "Grabación LLM" -> "Modelos LLM"
    "Reglas de intercepción", "Intercepción de activos" -> "Intercepción"
    "Registros de aprobación" -> "Aprobaciones"
    "Bot de chat" -> "Chat"
    "Ajustes del sistema" -> "Ajustes"
    else -> d
}

@Composable
fun PantallaTareas(base: String, token: String?, local: Boolean, abrir: (Ruta) -> Unit) {
    var pestana by remember { mutableStateOf(PESTANAS[1]) }
    Column(Modifier.fillMaxSize()) {
        Text("Tareas", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Texto,
            modifier = Modifier.padding(16.dp))
        LazyColumn(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text("Detalle de tarea — 12 pestañas", fontWeight = FontWeight.Bold, color = Morado)
            }
            items(PESTANAS.chunked(3)) { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    fila.forEach { p ->
                        FilterChip(selected = pestana == p, onClick = { pestana = p },
                            label = { Text(p, fontSize = 11.sp) })
                    }
                }
            }
            item {
                TarjetaRelieve(Modifier.fillMaxWidth()) {
                    Text(pestana, fontWeight = FontWeight.Bold, color = Texto)
                    if (local) Proximamente("El detalle de tarea vive en el servidor Linux; en Local se conserva " +
                        "la pestaña en su sitio y se declara la dependencia.")
                    else Text("Operaciones de Tareas abajo; cada una con su formulario y confirmación.", color = Suave)
                }
            }
            items(Catalogo.porDestino("Tareas")) { r -> FilaRuta(r) { abrir(r) } }
        }
    }
}

@Composable
fun PantallaDestino(destino: String, base: String, token: String?, local: Boolean, abrir: (Ruta) -> Unit) {
    val rutas = Catalogo.porDestino(mapearDestino(destino))
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text(destino, fontSize = 24.sp, fontWeight = FontWeight.Black, color = Texto) }
        if (local) item {
            TarjetaRelieve(Modifier.fillMaxWidth()) {
                Proximamente("Este apartado exige el servidor ARTEX (Linux, Docker, PostgreSQL o aislamiento) " +
                    "o conexión Remoto. La opción se conserva en su sitio, sin simular resultados.")
            }
        }
        if (rutas.isEmpty()) item {
            TarjetaRelieve(Modifier.fillMaxWidth()) {
                Text("Sin rutas directas en el catálogo; su función vive dentro de su apartado padre " +
                    "según la organización de las imágenes.", color = Suave)
            }
        }
        items(rutas) { r -> FilaRuta(r) { abrir(r) } }
    }
}

@Composable
fun FilaRuta(r: Ruta, alPulsar: () -> Unit) {
    TarjetaRelieve(Modifier.fillMaxWidth().clickable { alPulsar() }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(r.metodo, color = when (r.metodo) {
                "GET" -> Verde; "DELETE" -> Rojo; "POST" -> Morado; else -> Ambar
            }, fontWeight = FontWeight.Black, fontSize = 12.sp, modifier = Modifier.width(58.dp))
            Text(r.plantilla, color = Texto, fontSize = 13.sp)
        }
    }
}

@Composable
fun PantallaOperacion(r: Ruta, base: String, token: String?, local: Boolean, volver: () -> Unit) {
    val parametros = remember(r) { Regex("\\{([^}]+)}").findAll(r.plantilla).map { it.groupValues[1] }.toList() }
    val campos = remember(r) { mutableStateMapOf<String, String>() }
    var extra by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf(false) }
    var ocupado by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun ejecutar() {
        ocupado = true; resultado = "Ejecutando contra el servidor…"
        scope.launch {
            resultado = try {
                val mapa = campos.toMap() + extra.lineSequence().mapNotNull { linea ->
                    val i = linea.indexOf('='); if (i > 0) linea.take(i).trim() to linea.drop(i + 1).trim() else null
                }.toMap()
                val resp = withContext(Dispatchers.IO) { Red.pedir(base, r, token, mapa) }
                "HTTP ${resp.codigo}\n${resp.cuerpo.take(4000)}"
            } catch (e: Exception) { "ERROR: ${e.message}" }
            ocupado = false
        }
    }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            TextButton(onClick = volver) { Text("← Volver a ${r.destino}") }
            Text("${r.metodo} ${r.plantilla}", fontWeight = FontWeight.Black, fontSize = 17.sp, color = Texto)
            Text("Apartado: ${r.destino}. Conexión directa, secretos redactados en el resultado.", color = Suave, fontSize = 12.sp)
        }
        if (local) item {
            TarjetaRelieve(Modifier.fillMaxWidth()) {
                Proximamente("Operación del servidor; en Local no se ejecuta ni se simula. Cambia a Remoto para ejecutarla de verdad.")
            }
        }
        items(parametros) { p ->
            OutlinedTextField(campos[p] ?: "", { campos[p] = it }, label = { Text("$p (obligatorio)") },
                modifier = Modifier.fillMaxWidth())
        }
        if (r.escritura) item {
            OutlinedTextField(extra, { extra = it },
                label = { Text("Campos del cuerpo, uno por línea: nombre=valor") },
                modifier = Modifier.fillMaxWidth().height(120.dp))
            Text("Sin clave de idempotencia en el servidor: repetir una creación puede duplicar. " +
                "Por eso la escritura nunca se reintenta sola.", color = Ambar, fontSize = 12.sp)
        }
        item {
            Button(onClick = { if (r.escritura) confirmar = true else ejecutar() },
                enabled = !ocupado && !local, modifier = Modifier.fillMaxWidth()) {
                Text(if (r.escritura) "Revisar y ejecutar" else "Consultar")
            }
        }
        if (resultado.isNotEmpty()) item {
            TarjetaRelieve(Modifier.fillMaxWidth()) { Text(resultado, fontSize = 12.sp, color = Texto) }
        }
    }
    if (confirmar) {
        AlertDialog(onDismissRequest = { confirmar = false },
            title = { Text("Confirmar ${r.metodo}") },
            text = { Text("Se ejecutará ${r.metodo} ${r.plantilla} contra tu servidor. " +
                "Verifica alcance y autorización del objetivo antes de continuar.") },
            confirmButton = { Button(onClick = { confirmar = false; ejecutar() }) { Text("Ejecutar") } },
            dismissButton = { TextButton(onClick = { confirmar = false }) { Text("Cancelar") } })
    }
}

/** Extractor de superficie APK Local: lista entradas del ZIP sin ejecutar el archivo. */
fun superficieApk(archivo: File): List<String> =
    ZipFile(archivo).use { zip -> zip.entries().toList().map { it.name }.sorted() }
