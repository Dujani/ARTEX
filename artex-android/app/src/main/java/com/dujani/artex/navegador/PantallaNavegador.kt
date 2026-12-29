package com.dujani.artex.navegador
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

// Imagen 022 Navegador: estado del servidor, control, bloqueo y vista previa.
// Estado real GET /api/browser/status del original; sin servidor, honesto.
@Composable
fun PantallaNavegador(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var bloqueo by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) { val r = ClienteArtex.obtener(direccion, "/api/browser/status")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") { BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" } }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Navegador", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Navegador compartido del servidor", color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                Insignia(if (respuesta != null) "Activo" else "Sin datos", if (respuesta != null) Colores.Verde else Colores.Morado, if (respuesta != null) Colores.VerdeFondo else Colores.LilaActivo)
            }
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Language, Colores.Morado, Colores.LilaActivo, 48)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Estado del servidor", color = Colores.TextoSecundario, fontSize = 12.sp)
                        Text(if (respuesta != null) "Servidor responde" else "Sin conexión", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text(direccion, color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                }
                if (error != null) { Spacer(Modifier.height(10.dp)); Proximamente("Sin conexión con el servidor ($error). Sin vista previa ficticia.") }
                if (!remoto) { Spacer(Modifier.height(10.dp)); Proximamente("El navegador compartido corre en tu servidor Linux; en Local no se finge.") }
            }
            Spacer(Modifier.height(16.dp))
            Text("Control del navegador", fontWeight = FontWeight.Bold, color = Colores.Texto)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { aviso = "Tomar control requiere sesión de navegador activa en el servidor" }, Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) { Text("Tomar control", fontSize = 12.sp) }
                OutlinedButton(onClick = { aviso = "Devolver control requiere sesión activa" }, Modifier.weight(1f)) { Text("Devolver control", fontSize = 12.sp) }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = { aviso = "Recargar requiere sesión activa" }, Modifier.fillMaxWidth()) { Text("Recargar", fontSize = 12.sp) }
            Spacer(Modifier.height(12.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Lock, Colores.Morado, Colores.LilaActivo, 44)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Bloqueo de control", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Impide cambios mientras otro operador actúa", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Switch(bloqueo, { bloqueo = it })
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Vista previa", fontWeight = FontWeight.Bold, color = Colores.Texto, modifier = Modifier.weight(1f))
                Text("Ver registro", color = Colores.Morado, fontSize = 12.sp)
            }
            Spacer(Modifier.height(10.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Text(if (respuesta != null) "Flujo del navegador del servidor en su turno del bucle." else "Sin vista previa: no hay sesión de navegador real que mostrar.", color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            aviso?.let { Spacer(Modifier.height(10.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
}
