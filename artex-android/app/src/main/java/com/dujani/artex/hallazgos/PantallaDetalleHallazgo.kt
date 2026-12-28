package com.dujani.artex.hallazgos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores
import kotlinx.coroutines.launch

// Imagen 006 Detalle de hallazgo: insignias, titulo, descripcion, datos, evidencia
// vinculada, historial y acciones Solicitar retesteo / Profundizar / Exportar / Eliminar.
// Acciones reales del original: POST .../retests, POST .../deepen, DELETE finding.
@Composable
fun PantallaDetalleHallazgo(remoto: Boolean, direccion: String, titulo: String, volver: () -> Unit) {
    var aviso by remember { mutableStateOf<String?>(null) }
    var confirmarBorrar by remember { mutableStateOf(false) }
    val alcance = rememberCoroutineScope()

    fun accion(nombre: String, bloque: suspend () -> Result<String>) {
        if (!remoto) { aviso = "$nombre requiere tu servidor ARTEX"; return }
        alcance.launch {
            val r = bloque()
            aviso = if (r.isSuccess) "$nombre: aceptado por tu servidor"
                else "$nombre: el servidor respondió " + (r.exceptionOrNull()?.message ?: "")
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            BotonCirculo(Icons.Filled.ArrowBack, "Volver") { volver() }
            Spacer(Modifier.width(10.dp))
            Logotipo(Modifier.size(44.dp))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text("ARTEX", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Colores.Texto, letterSpacing = 2.sp)
                Text("SEGURIDAD OFENSIVA", fontSize = 8.sp, color = Colores.TextoSecundario, letterSpacing = 2.sp)
            }
            BotonCirculo(Icons.Filled.Share, "Compartir") { aviso = "Compartir: sin datos del servidor todavía" }
            Spacer(Modifier.width(8.dp))
            BotonCirculo(Icons.Filled.MoreVert, "Más opciones") { aviso = "Opciones del hallazgo" }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.ArrowBack, null, tint = Colores.Texto, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Detalle de hallazgo", fontSize = 24.sp, fontWeight = FontWeight.Black,
                    color = Colores.Texto, modifier = Modifier.weight(1f))
                Icon(Icons.Filled.VerifiedUser, null, tint = Colores.Morado, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Insignia("Severidad del servidor", Colores.Rojo, Colores.RojoFondo)
                Insignia("Estado del servidor", Colores.Morado, Colores.LilaActivo)
            }
            Spacer(Modifier.height(10.dp))
            Text(titulo.ifBlank { "Hallazgo" }, fontSize = 26.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
            Spacer(Modifier.height(6.dp))
            Text("Descripción y datos reales de tu servidor ARTEX. Sin conexión no se inventa el detalle.",
                color = Colores.TextoSecundario, fontSize = 14.sp)
            Spacer(Modifier.height(14.dp))

            Tarjeta(Modifier.fillMaxWidth()) {
                FilaDato(Icons.Filled.Language, "Activo", "—")
                FilaDato(Icons.Filled.Assignment, "Tarea", "—")
                FilaDato(Icons.Filled.BarChart, "Severidad", "—")
                FilaDato(Icons.Filled.CheckCircle, "Estado", "—")
                FilaDato(Icons.Filled.Schedule, "Primera vez visto", "—", ultimo = true)
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Evidencia vinculada", fontSize = 18.sp, fontWeight = FontWeight.Bold,
                    color = Colores.Texto, modifier = Modifier.weight(1f))
                Text("Ver todas", color = Colores.Morado, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Icon(Icons.Filled.ChevronRight, null, tint = Colores.Morado, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(10.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Proximamente("La evidencia de tráfico vinculada vive en tu servidor ARTEX; sin conexión no se muestra evidencia ficticia.")
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().background(Colores.LilaActivo, RoundedCornerShape(12.dp))
                    .clickable { aviso = "Petición y respuesta: ver en Tráfico" }.padding(vertical = 12.dp),
                    Alignment.Center) {
                    Text("Ver petición y respuesta", color = Colores.Morado, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Historial", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Colores.Texto)
            Spacer(Modifier.height(10.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Proximamente("El historial real (detectado, confirmado, retesteo) viene de tu servidor ARTEX.")
            }
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth().height(54.dp).shadow(5.dp, RoundedCornerShape(14.dp))
                .background(Colores.Morado, RoundedCornerShape(14.dp))
                .clickable { accion("Solicitar retesteo") {
                    ClienteArtex.peticion(direccion, "POST", "/api/exploration/findings/retests", "{}") } },
                Alignment.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Refresh, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Solicitar retesteo", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(50.dp).background(Color.White, RoundedCornerShape(14.dp))
                .border(1.dp, Colores.Borde, RoundedCornerShape(14.dp))
                .clickable { accion("Profundizar") {
                    ClienteArtex.peticion(direccion, "POST", "/api/exploration/findings/deepen", "{}") } },
                Alignment.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Search, null, tint = Colores.Texto)
                    Spacer(Modifier.width(8.dp))
                    Text("Profundizar", color = Colores.Texto, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f).height(50.dp).background(Color.White, RoundedCornerShape(14.dp))
                    .border(1.dp, Colores.Borde, RoundedCornerShape(14.dp))
                    .clickable { accion("Exportar") {
                        ClienteArtex.obtener(direccion, "/api/exploration/findings/export") } },
                    Alignment.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.FileDownload, null, tint = Colores.Texto)
                        Spacer(Modifier.width(6.dp))
                        Text("Exportar", color = Colores.Texto, fontWeight = FontWeight.Bold)
                    }
                }
                Box(Modifier.weight(1f).height(50.dp).background(Color.White, RoundedCornerShape(14.dp))
                    .border(1.dp, Colores.Borde, RoundedCornerShape(14.dp))
                    .clickable { confirmarBorrar = true }, Alignment.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Delete, null, tint = Colores.Rojo)
                        Spacer(Modifier.width(6.dp))
                        Text("Eliminar", color = Colores.Rojo, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (aviso != null) {
                Spacer(Modifier.height(12.dp))
                Text(aviso!!, color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    if (confirmarBorrar) {
        AlertDialog(
            onDismissRequest = { confirmarBorrar = false },
            title = { Text("Eliminar hallazgo") },
            text = { Text("Se eliminará «$titulo» en tu servidor ARTEX. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarBorrar = false
                    accion("Eliminar") { ClienteArtex.peticion(direccion, "DELETE", "/api/exploration/findings", null) }
                }) { Text("Eliminar", color = Colores.Rojo) }
            },
            dismissButton = { TextButton(onClick = { confirmarBorrar = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun FilaDato(icono: ImageVector, nombre: String, valor: String, ultimo: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, null, tint = Colores.Morado, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(nombre, color = Colores.Texto, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(valor, color = Colores.TextoSecundario, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
    if (!ultimo) HorizontalDivider(color = Colores.Borde)
}
