package com.dujani.artex.sincronizacion
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores
import kotlinx.coroutines.launch

// Imagen 024 Sincronizacion de activos: fuente, estado, ultima sincronizacion,
// boton sincronizar, nota de clave, resumen y que se sincroniza. Rutas reales
// del original GET /api/sync/scopesentry/status y POST /api/sync/scopesentry/sync.
@Composable
fun PantallaSincronizacion(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var sincronizando by remember { mutableStateOf(false) }
    val alcance = rememberCoroutineScope()
    LaunchedEffect(remoto, direccion) {
        if (remoto) { val r = ClienteArtex.obtener(direccion, "/api/sync/scopesentry/status")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message }
    }
    val conectado = respuesta != null
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") { BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" } }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("Sincronización\nde activos", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Colores.Texto, lineHeight = 34.sp)
            Text("Mantén actualizados los activos desde el servidor.", color = Colores.TextoSecundario, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                FilaSinc(Icons.Filled.Dns, "FUENTE", "Servidor", direccion)
                HorizontalDivider(color = Colores.Borde, modifier = Modifier.padding(vertical = 10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.CheckCircle, Colores.Verde, Colores.VerdeFondo, 44)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("ESTADO", fontSize = 10.sp, color = Colores.TextoSecundario, letterSpacing = 1.sp)
                        Text(if (conectado) "Conectado" else if (!remoto) "Local" else "Sin conexión", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text(if (conectado) "Conexión segura · HTTPS" else "ScopeSentry solo si está configurado en tu servidor", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Insignia(if (conectado) "En línea" else "Sin dato", if (conectado) Colores.Verde else Colores.Ambar, if (conectado) Colores.VerdeFondo else Colores.AmbarFondo)
                }
                HorizontalDivider(color = Colores.Borde, modifier = Modifier.padding(vertical = 10.dp))
                FilaSinc(Icons.Filled.Schedule, "ÚLTIMA SINCRONIZACIÓN", ClienteArtex.numero(respuesta ?: "", "last_sync_at")?.toString() ?: "Sin dato real", "Ver detalle en el servidor")
            }
            Spacer(Modifier.height(14.dp))
            Button(onClick = {
                if (!remoto) aviso = "En Local no se sincroniza: requiere tu servidor"
                else { sincronizando = true; alcance.launch {
                    val r = ClienteArtex.enviar(direccion, "/api/sync/scopesentry/sync", "{}")
                    sincronizando = false
                    aviso = if (r.isSuccess) "Sincronización solicitada al servidor" else "No se pudo sincronizar: ${r.exceptionOrNull()?.message}"
                } }
            }, Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) {
                Icon(Icons.Filled.Sync, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                Text(if (sincronizando) "Sincronizando…" else "Sincronizar ahora  →", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Shield, Colores.Morado, Colores.LilaActivo, 44)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("La clave nunca se guarda en la aplicación", fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 14.sp)
                        Text("La autenticación se realiza de forma segura en el servidor. ARTEX no almacena credenciales en el dispositivo.", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Resumen de la última sincronización", fontWeight = FontWeight.Bold, color = Colores.Texto)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricaSinc(Modifier.weight(1f), ClienteArtex.numero(respuesta ?: "", "assets")?.toString() ?: "—", "Activos en servidor")
                MetricaSinc(Modifier.weight(1f), ClienteArtex.numero(respuesta ?: "", "updated")?.toString() ?: "—", "Actualizados")
                MetricaSinc(Modifier.weight(1f), ClienteArtex.numero(respuesta ?: "", "unchanged")?.toString() ?: "—", "Sin cambios")
            }
            Spacer(Modifier.height(16.dp))
            Text("Qué se sincroniza", fontWeight = FontWeight.Bold, color = Colores.Texto)
            Spacer(Modifier.height(10.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                FilaQue(Icons.Filled.Dns, "Activos", "Nombre, tipo, criticidad y estado")
                HorizontalDivider(color = Colores.Borde, modifier = Modifier.padding(vertical = 8.dp))
                FilaQue(Icons.Filled.Search, "Hallazgos", "Severidad, estado y evidencias")
                HorizontalDivider(color = Colores.Borde, modifier = Modifier.padding(vertical = 8.dp))
                FilaQue(Icons.Filled.Assignment, "Tareas", "Asignación y vencimiento")
            }
            if (!remoto) { Spacer(Modifier.height(12.dp)); Tarjeta(Modifier.fillMaxWidth()) { Proximamente("La sincronización ScopeSentry vive en tu servidor ARTEX; en Local no se finge.") } }
            else if (error != null) { Spacer(Modifier.height(12.dp)); Tarjeta(Modifier.fillMaxWidth()) { Proximamente("Sin conexión con el servidor ($error). Ningún dato ficticio.") } }
            aviso?.let { Spacer(Modifier.height(10.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
}
@Composable private fun FilaSinc(icono: ImageVector, etiqueta: String, titulo: String, detalle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconoEnCaja(icono, Colores.Morado, Colores.LilaActivo, 44); Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(etiqueta, fontSize = 10.sp, color = Colores.TextoSecundario, letterSpacing = 1.sp)
            Text(titulo, fontWeight = FontWeight.Bold, color = Colores.Texto)
            Text(detalle, color = Colores.TextoSecundario, fontSize = 12.sp)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
    }
}
@Composable private fun MetricaSinc(modifier: Modifier, valor: String, etiqueta: String) {
    Tarjeta(modifier) {
        Text(valor, fontSize = 22.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
        Text(etiqueta, color = Colores.TextoSecundario, fontSize = 11.sp)
    }
}
@Composable private fun FilaQue(icono: ImageVector, titulo: String, detalle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconoEnCaja(icono, Colores.Morado, Colores.LilaActivo, 40); Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, fontWeight = FontWeight.SemiBold, color = Colores.Texto)
            Text(detalle, color = Colores.TextoSecundario, fontSize = 12.sp)
        }
        Icon(Icons.Filled.Check, null, tint = Colores.Verde)
    }
}
