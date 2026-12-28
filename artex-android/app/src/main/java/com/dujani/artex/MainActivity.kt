package com.dujani.artex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.ui.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.zip.ZipFile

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
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = EsquemaArtex) { App() }
        }
    }
}

/**
 * Shell + navegación. Scaffold con statusBarsPadding() en el contenido y
 * navigationBarsPadding() en la barra inferior: la cabecera ya no queda
 * encimada con la barra de estado. Las pantallas 001-003 traen su propia
 * cabecera (grande en Entorno, compacta en Panel/Tareas).
 */
@Composable
fun App() {
    val ctx = LocalContext.current
    var entorno by remember { mutableStateOf<String?>(null) } // Local / Remoto
    var base by remember { mutableStateOf("") }
    var token by remember { mutableStateOf<String?>(null) }
    var destino by remember { mutableStateOf("Panel") }
    var rutaAbierta by remember { mutableStateOf<Ruta?>(null) }
    LaunchedEffect(Unit) {
        Sesion.leer(ctx)?.let { base = it.first; token = it.second; entorno = "Remoto" }
    }
    val dentro = entorno != null && (entorno == "Local" || token != null)

    Scaffold(
        containerColor = Fondo,
        bottomBar = {
            if (dentro) BarraInferior(destino) { destino = it; rutaAbierta = null }
        },
    ) { relleno ->
        Box(
            Modifier.fillMaxSize().background(Fondo)
                .padding(bottom = relleno.calculateBottomPadding())
                .statusBarsPadding(),
        ) {
            when {
                entorno == null -> PantallaEntorno(
                    direccionInicial = base,
                    alContinuar = { elegido, direccion ->
                        if (elegido == "Local") entorno = "Local"
                        else { base = direccion; entorno = "Remoto" }
                    },
                    alBorrarSesion = { Sesion.borrar(ctx); token = null },
                )
                entorno == "Remoto" && token == null -> PantallaAcceso(
                    direccionInicial = base,
                    alEntrar = { b, t -> base = b; token = t; Sesion.guardar(ctx, b, t) },
                    alLocal = { entorno = "Local" },
                    alVolver = { entorno = null },
                )
                rutaAbierta != null -> PantallaOperacion(
                    rutaAbierta!!, base, token, entorno == "Local",
                ) { rutaAbierta = null }
                destino == "Panel" -> PantallaPanel(base, token, entorno == "Local") { destino = it }
                destino == "Tareas" -> PantallaTareas(base, token, entorno == "Local") { rutaAbierta = it }
                destino == "Activos" -> PantallaActivos(base, token, entorno == "Local") { rutaAbierta = it }
                destino == "Más" -> PantallaMas { destino = it }
                else -> PantallaDestino(destino, entorno == "Local") { rutaAbierta = it }
            }
        }
    }
}

@Composable
fun PantallaAcceso(
    direccionInicial: String,
    alEntrar: (String, String) -> Unit,
    alLocal: () -> Unit,
    alVolver: () -> Unit,
) {
    var servidor by remember { mutableStateOf(direccionInicial.ifBlank { "https://" }) }
    var usuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var estado by remember { mutableStateOf("") }
    var ocupado by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item { CabeceraCompacta() }
        item { TituloPantalla("Acceso", "La contraseña nunca se guarda; la sesión queda cifrada en Keystore.") }
        item {
            TarjetaArtex(Modifier.fillMaxWidth()) {
                OutlinedTextField(servidor, { servidor = it }, label = { Text("Dirección del servidor") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(usuario, { usuario = it }, label = { Text("Usuario") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(clave, { clave = it }, label = { Text("Contraseña") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        ocupado = true; estado = "Conectando directo…"
                        scope.launch {
                            try {
                                val r = withContext(Dispatchers.IO) {
                                    Red.pedir(servidor.trim(), Ruta("POST", "/api/auth/login", "Acceso"), null,
                                        mapOf("username" to usuario, "password" to clave))
                                }
                                val t = Red.extraerToken(r.cuerpo)
                                if (r.codigo in 200..299 && t != null) {
                                    clave = ""; alEntrar(servidor.trim().trimEnd('/'), t)
                                } else estado = "ERROR ${r.codigo}: ${r.cuerpo.take(300)}"
                            } catch (e: Exception) { estado = "ERROR: ${e.message}" }
                            ocupado = false
                        }
                    },
                    enabled = !ocupado,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Morado, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) { Text("Entrar", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
                TextButton(onClick = alLocal, modifier = Modifier.fillMaxWidth()) {
                    Text("Usar Local sin servidor")
                }
                TextButton(onClick = alVolver, modifier = Modifier.fillMaxWidth()) {
                    Text("← Volver a elegir entorno")
                }
                if (estado.isNotEmpty()) {
                    Text(estado, color = if (estado.startsWith("ERROR")) Rojo else Suave, fontSize = 13.sp)
                }
            }
        }
    }
}

/**
 * Activos: pantalla propia con buscador, filtros y estado honesto; el
 * catálogo de operaciones va al final, no como pantalla principal.
 */
@Composable
fun PantallaActivos(base: String, token: String?, local: Boolean, abrir: (Ruta) -> Unit) {
    var busqueda by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todos") }
    var activos by remember { mutableStateOf<List<String>>(emptyList()) }
    var estado by remember { mutableStateOf(if (local) "" else "Cargando activos reales del servidor…") }

    LaunchedEffect(base, token, local) {
        if (local) return@LaunchedEffect
        try {
            val r = withContext(Dispatchers.IO) {
                Red.pedir(base, Ruta("GET", "/api/assets", "Activos"), token, emptyMap())
            }
            if (r.codigo in 200..299) {
                activos = Regex("\"(?:name|nombre|host|hostname|url|title)\"\\s*:\\s*\"([^\"]{1,120})\"")
                    .findAll(r.cuerpo).map { it.groupValues[1] }.distinct().take(100).toList()
                estado = if (activos.isEmpty())
                    "El servidor respondió sin activos parseables (HTTP ${r.codigo})." else ""
            } else estado = "ERROR ${r.codigo}: ${r.cuerpo.take(300)}"
        } catch (e: Exception) {
            estado = "Sin conexión: ${e.message}"
        }
    }

    val visibles = activos.filter {
        busqueda.isBlank() || it.contains(busqueda, ignoreCase = true)
    }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item { CabeceraCompacta() }
        item {
            TituloPantalla(
                "Activos", "Superficie y objetivos autorizados de tu entorno",
                insignia = { Insignia(if (local) "— activos" else "${activos.size} activos", Morado, LilaSuave) },
            )
        }
        item {
            OutlinedTextField(
                value = busqueda, onValueChange = { busqueda = it }, singleLine = true,
                placeholder = { Text("Buscar activo, host o URL", color = Suave) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Suave) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Morado, unfocusedBorderColor = Borde,
                    focusedContainerColor = Tarjeta, unfocusedContainerColor = Tarjeta,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todos", "Con hallazgos", "Sin revisar").forEach { f ->
                    FilterChip(
                        selected = filtro == f, onClick = { filtro = f },
                        label = { Text(f, fontSize = 12.sp) },
                    )
                }
            }
        }
        if (local) item {
            TarjetaArtex(Modifier.fillMaxWidth()) {
                Proximamente(
                    "El inventario de activos vive en el servidor; en Local no se inventan " +
                        "activos. Conecta en Remoto para verlos. Las operaciones siguen abajo."
                )
            }
        }
        if (estado.isNotEmpty()) item {
            Text(estado, fontSize = 13.sp,
                color = if (estado.startsWith("ERROR") || estado.startsWith("Sin")) Rojo else Suave)
        }
        if (!local && filtro != "Todos") item {
            TarjetaArtex(Modifier.fillMaxWidth()) {
                Proximamente(
                    "El filtro «$filtro» necesita el estado por activo que /api/assets " +
                        "no devuelve en esta respuesta; no se clasifica a ojo."
                )
            }
        }
        items(visibles) { activo ->
            TarjetaArtex(Modifier.fillMaxWidth(), padding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoCuadro(Icons.Filled.Shield, tamano = 42.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(activo, fontWeight = FontWeight.SemiBold, color = Texto,
                        modifier = Modifier.weight(1f))
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Suave)
                }
            }
        }
        item {
            Text("Operaciones de Activos", fontWeight = FontWeight.Bold, fontSize = 16.sp,
                color = Texto, modifier = Modifier.padding(top = 8.dp))
            Text("Catálogo real del servidor, cada operación con su formulario y confirmación.",
                color = Suave, fontSize = 12.sp)
        }
        items(Catalogo.porDestino("Activos")) { r -> FilaRutaUi(r) { abrir(r) } }
    }
}

@Composable
fun PantallaMas(ir: (String) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item { CabeceraCompacta() }
        item { TituloPantalla("Más", "Todos los apartados del servidor, cada uno en su sitio.") }
        item {
            TarjetaArtex(Modifier.fillMaxWidth()) {
                Text("Detalle de tarea — 12 pestañas", fontWeight = FontWeight.Bold, color = Texto)
                Text(PESTANAS.joinToString(" · "), color = Suave, fontSize = 12.sp)
                TextButton(onClick = { ir("Tareas") }) { Text("Ir a Tareas") }
            }
        }
        GRUPOS.forEach { (grupo, destinos) ->
            item {
                Text(grupo.uppercase(), color = Morado, fontWeight = FontWeight.Bold,
                    fontSize = 12.sp, letterSpacing = 1.sp)
            }
            items(destinos) { d ->
                TarjetaArtex(Modifier.fillMaxWidth().clickable { ir(d) }, padding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoCuadro(iconoDestino(d), tamano = 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(d, fontWeight = FontWeight.SemiBold, color = Texto,
                            modifier = Modifier.weight(1f))
                        Text("${Catalogo.porDestino(mapearDestino(d)).size} operaciones",
                            color = Suave, fontSize = 12.sp)
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Suave)
                    }
                }
            }
        }
    }
}

private fun iconoDestino(d: String) = when (d) {
    "Panel" -> Icons.Filled.GridView
    "Chat", "Bot de chat" -> Icons.Filled.Chat
    "Tareas" -> Icons.Filled.Assignment
    "Hallazgos" -> Icons.Filled.Search
    "Activos", "Intercepción de activos" -> Icons.Filled.Shield
    "Tráfico" -> Icons.Filled.ShowChart
    "Navegador" -> Icons.Filled.Language
    "Modelos LLM", "Grabación LLM" -> Icons.Filled.Psychology
    "Agentes" -> Icons.Filled.SmartToy
    "Herramientas", "Ejecución de herramientas" -> Icons.Filled.Build
    "Notificaciones" -> Icons.Filled.Notifications
    "Registros", "Registros de aprobación" -> Icons.Filled.Description
    "Ajustes del sistema" -> Icons.Filled.Settings
    else -> Icons.Filled.Apps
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
fun PantallaDestino(destino: String, local: Boolean, abrir: (Ruta) -> Unit) {
    val rutas = Catalogo.porDestino(mapearDestino(destino))
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item { CabeceraCompacta() }
        item { TituloPantalla(destino, "Operaciones reales de este apartado en el servidor.") }
        if (local) item {
            TarjetaArtex(Modifier.fillMaxWidth()) {
                Proximamente(
                    "Este apartado exige el servidor ARTEX (Linux, Docker, PostgreSQL o aislamiento) " +
                        "o conexión Remoto. La opción se conserva en su sitio, sin simular resultados."
                )
            }
        }
        if (rutas.isEmpty()) item {
            TarjetaArtex(Modifier.fillMaxWidth()) {
                Text(
                    "Sin rutas directas en el catálogo; su función vive dentro de su apartado padre " +
                        "según la organización de las imágenes.",
                    color = Suave,
                )
            }
        }
        items(rutas) { r -> FilaRutaUi(r) { abrir(r) } }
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
                    val i = linea.indexOf('=')
                    if (i > 0) linea.take(i).trim() to linea.drop(i + 1).trim() else null
                }.toMap()
                val resp = withContext(Dispatchers.IO) { Red.pedir(base, r, token, mapa) }
                "HTTP ${resp.codigo}\n${resp.cuerpo.take(4000)}"
            } catch (e: Exception) { "ERROR: ${e.message}" }
            ocupado = false
        }
    }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item {
            CabeceraCompacta()
            TextButton(onClick = volver) { Text("← Volver a ${r.destino}") }
            Text("${r.metodo} ${r.plantilla}", fontWeight = FontWeight.Black, fontSize = 17.sp, color = Texto)
            Text("Apartado: ${r.destino}. Conexión directa, secretos redactados en el resultado.",
                color = Suave, fontSize = 12.sp)
        }
        if (local) item {
            TarjetaArtex(Modifier.fillMaxWidth()) {
                Proximamente("Operación del servidor; en Local no se ejecuta ni se simula. Cambia a Remoto para ejecutarla de verdad.")
            }
        }
        items(parametros) { p ->
            OutlinedTextField(campos[p] ?: "", { campos[p] = it },
                label = { Text("$p (obligatorio)") }, modifier = Modifier.fillMaxWidth())
        }
        if (r.escritura) item {
            OutlinedTextField(
                extra, { extra = it },
                label = { Text("Campos del cuerpo, uno por línea: nombre=valor") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
            )
            Text(
                "Sin clave de idempotencia en el servidor: repetir una creación puede duplicar. " +
                    "Por eso la escritura nunca se reintenta sola.",
                color = Ambar, fontSize = 12.sp,
            )
        }
        item {
            Button(
                onClick = { if (r.escritura) confirmar = true else ejecutar() },
                enabled = !ocupado && !local,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Morado, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) { Text(if (r.escritura) "Revisar y ejecutar" else "Consultar") }
        }
        if (resultado.isNotEmpty()) item {
            TarjetaArtex(Modifier.fillMaxWidth()) { Text(resultado, fontSize = 12.sp, color = Texto) }
        }
    }
    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text("Confirmar ${r.metodo}") },
            text = {
                Text("Se ejecutará ${r.metodo} ${r.plantilla} contra tu servidor. " +
                    "Verifica alcance y autorización del objetivo antes de continuar.")
            },
            confirmButton = { Button(onClick = { confirmar = false; ejecutar() }) { Text("Ejecutar") } },
            dismissButton = { TextButton(onClick = { confirmar = false }) { Text("Cancelar") } },
        )
    }
}

/** Extractor de superficie APK Local: lista entradas del ZIP sin ejecutar el archivo. */
fun superficieApk(archivo: File): List<String> =
    ZipFile(archivo).use { zip -> zip.entries().toList().map { it.name }.sorted() }
