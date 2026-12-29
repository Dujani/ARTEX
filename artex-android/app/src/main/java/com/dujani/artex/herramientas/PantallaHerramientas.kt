package com.dujani.artex.herramientas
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores

// Imagen 019 Herramientas: buscador, chips Todas/Red/Web/Explotacion/Utilidades,
// catalogo con donde se ejecuta y aprobacion. Catalogo real GET /api/tools del
// original; sin servidor, honesto sin herramientas ficticias.
@Composable
fun PantallaHerramientas(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var buscar by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todas") }
    var aviso by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) { val r = ClienteArtex.obtener(direccion, "/api/tools")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message }
    }
    val herramientas = remember(respuesta) {
        val t = respuesta ?: return@remember emptyList<String>()
        Regex(""""(?:name|key|id)"\s*:\s*"([^"]{2,80})"""").findAll(t)
            .map { it.groupValues[1] }.distinct().take(50).toList()
    }
    val visibles = herramientas.filter { buscar.isBlank() || it.contains(buscar, true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") { BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" } }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Herramientas", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Catálogo del servidor; cada ejecución requiere aprobación.", color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                Insignia(if (respuesta != null) "Servidor" else "Sin datos", Colores.Morado, Colores.LilaActivo)
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(buscar, { buscar = it }, singleLine = true,
                placeholder = { Text("Buscar herramientas…", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.Morado, unfocusedBorderColor = Colores.Borde, focusedContainerColor = Color.White, unfocusedContainerColor = Color.White))
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todas", "Red", "Web", "Explotación", "Utilidades").forEach { n ->
                    FilterChip(selected = filtro == n, onClick = { filtro = n }, label = { Text(n, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Colores.Morado, selectedLabelColor = Color.White))
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Catálogo", fontWeight = FontWeight.Bold, color = Colores.Texto, modifier = Modifier.weight(1f))
                Text(if (respuesta != null) "${visibles.size} herramientas" else "— herramientas", color = Colores.TextoSecundario, fontSize = 12.sp)
            }
            Spacer(Modifier.height(10.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.HelpOutline, Colores.Morado, Colores.LilaActivo, 44)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("¿Dónde se ejecuta?", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Servidor: infraestructura de ARTEX. Sandbox: entorno aislado y controlado.", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
                }
            }
            Spacer(Modifier.height(10.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente("Las herramientas se ejecutan en tu servidor Linux con sandbox; en Local no se fingen.") }
                respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) { Text("Cargando catálogo del servidor…", color = Colores.TextoSecundario) }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente("Sin conexión con el servidor ($error). Ninguna herramienta ficticia.") }
                visibles.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin resultados", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió herramientas para este filtro.", color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> visibles.forEach { nombre ->
                    Tarjeta(Modifier.fillMaxWidth(), alTocar = { aviso = "$nombre: ejecutar requiere aprobación y tarea autorizada" }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoEnCaja(Icons.Filled.Build, Colores.Morado, Colores.LilaActivo, 44)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(nombre, fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 15.sp)
                                Text("Herramienta real del catálogo del servidor", color = Colores.TextoSecundario, fontSize = 12.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Insignia("Servidor", Colores.Morado, Colores.LilaActivo)
                                    Insignia("Requiere aprobación", Colores.Ambar, Colores.AmbarFondo)
                                }
                            }
                            Icon(Icons.Filled.MoreVert, null, tint = Colores.TextoSecundario)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
            aviso?.let { Spacer(Modifier.height(10.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
}
