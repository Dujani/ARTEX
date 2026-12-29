package com.dujani.artex.espacio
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

// Imagen 023 Espacio de trabajo: carpeta, ruta, almacenamiento, subir y
// archivos con Ver/Descargar/Eliminar. Lista real GET /api/workspace/list del
// original; sin servidor, honesto sin archivos ficticios.
@Composable
fun PantallaEspacio(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) { val r = ClienteArtex.obtener(direccion, "/api/workspace/list")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message }
    }
    val archivos = remember(respuesta) {
        val t = respuesta ?: return@remember emptyList<String>()
        Regex(""""(?:name|path)"\s*:\s*"([^"]{2,120})"""").findAll(t)
            .map { it.groupValues[1] }.distinct().take(50).toList()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") { BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" } }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("Espacio de trabajo", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
            Text("Archivos y resultados de tus pruebas de seguridad en un solo lugar.", color = Colores.TextoSecundario, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Folder, Colores.Morado, Colores.LilaActivo, 48)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Archivos del servidor", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text(if (respuesta != null) "${archivos.size} archivos" else "— archivos", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Icon(Icons.Filled.Share, null, tint = Colores.Morado)
                }
                Spacer(Modifier.height(10.dp))
                Text("Ruta:  Inicio  ›  Espacio de trabajo", color = Colores.TextoSecundario, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Text("Almacenamiento", fontSize = 12.sp, color = Colores.TextoSecundario)
                LinearProgressIndicator(progress = { 0f }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Colores.Morado, trackColor = Colores.LilaActivo)
                Text("Sin dato real de uso", color = Colores.TextoSecundario, fontSize = 11.sp)
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = { aviso = "Subir archivo con selector real en su turno del bucle" }, Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) {
                Icon(Icons.Filled.Add, null, Modifier.size(16.dp)); Text("Subir archivo")
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Archivos", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Spacer(Modifier.width(8.dp))
                Insignia(if (respuesta != null) "${archivos.size}" else "—", Colores.Morado, Colores.LilaActivo)
                Spacer(Modifier.weight(1f))
                Text("Ver todo", color = Colores.Morado, fontSize = 12.sp)
            }
            Spacer(Modifier.height(10.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente("El espacio de trabajo vive en tu servidor ARTEX; en Local no se fingen archivos.") }
                respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) { Text("Cargando archivos del servidor…", color = Colores.TextoSecundario) }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente("Sin conexión con el servidor ($error). Ningún archivo ficticio.") }
                archivos.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin archivos", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió archivos en el espacio de trabajo.", color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> archivos.forEach { nombre ->
                    Tarjeta(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoEnCaja(Icons.Filled.Description, Colores.Morado, Colores.LilaActivo, 44)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(nombre, fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 14.sp)
                                Text("Archivo real del servidor", color = Colores.TextoSecundario, fontSize = 12.sp)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { aviso = "Ver $nombre en su turno" }, Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) { Text("Ver", fontSize = 12.sp) }
                            OutlinedButton(onClick = { aviso = "Descargar $nombre en su turno" }, Modifier.weight(1f)) { Text("Descargar", fontSize = 12.sp) }
                            OutlinedButton(onClick = { aviso = "Eliminar requiere confirmación" }, Modifier.weight(1f)) { Text("Eliminar", fontSize = 12.sp, color = Colores.Rojo) }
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
