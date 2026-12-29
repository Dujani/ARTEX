package com.dujani.artex.bot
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

// Imagen 028 Bot de chat: bot activo, puentes, chats permitidos, usuarios
// permitidos, token nunca mostrado y guardar cambios. Rutas reales
// GET /api/chat-bridges y PUT /api/chat-bridges/{kind} del original.
@Composable
fun PantallaBot(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var activo by remember { mutableStateOf(false) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) { val r = ClienteArtex.obtener(direccion, "/api/chat-bridges")
            if (r.isSuccess) { respuesta = r.getOrNull(); activo = (respuesta ?: "").contains("\"enabled\":true") || (respuesta ?: "").contains("\"enabled\": true") }
            else error = r.exceptionOrNull()?.message }
    }
    val puentes = remember(respuesta) {
        val t = respuesta ?: return@remember emptyList<String>()
        Regex("\"(?:kind|platform|name)\"\\s*:\\s*\"([^\"]{2,60})\"").findAll(t)
            .map { it.groupValues[1] }.distinct().take(20).toList()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") { BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" } }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("Bot de chat", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
            Text("Gestiona los puentes entre plataformas y controla quién puede usar el bot.", color = Colores.TextoSecundario, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(12.dp).background(if (activo) Colores.Verde else Colores.TextoSecundario, RoundedCornerShape(50)))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Bot activo", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text(if (respuesta != null) "Estado real del servidor" else "Sin dato real del servidor", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Switch(checked = activo, onCheckedChange = { aviso = "Cambiar el bot requiere guardar con el puente real; no se finge el cambio" },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Colores.Morado))
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Puentes", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Spacer(Modifier.width(8.dp))
                Insignia(if (respuesta != null) "${puentes.size} conectados" else "— conectados", Colores.Morado, Colores.LilaActivo)
                Spacer(Modifier.weight(1f)); Text("Ver todos", color = Colores.Morado, fontSize = 12.sp)
            }
            Spacer(Modifier.height(10.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente("El bot de chat vive en tu servidor ARTEX; en Local no se fingen puentes.") }
                respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) { Text("Cargando puentes del servidor…", color = Colores.TextoSecundario) }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente("Sin conexión con el servidor ($error). Ningún puente ficticio.") }
                puentes.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin puentes", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió puentes de chat configurados.", color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> puentes.forEach { puente ->
                    Tarjeta(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoEnCaja(Icons.Filled.Send, Colores.Azul, Colores.AzulFondo, 44)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(puente, fontWeight = FontWeight.Bold, color = Colores.Texto)
                                Text("Puente real del servidor", color = Colores.TextoSecundario, fontSize = 12.sp)
                            }
                            Insignia("Conectado", Colores.Verde, Colores.VerdeFondo)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { aviso = "Añadir puente con formulario real en su turno del bucle" }, Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Add, null, Modifier.size(16.dp)); Text("Añadir puente")
            }
            Spacer(Modifier.height(16.dp))
            Text("Chats permitidos", fontWeight = FontWeight.Bold, color = Colores.Texto)
            Spacer(Modifier.height(8.dp))
            Tarjeta(Modifier.fillMaxWidth()) { Text("Sin dato real de chats permitidos sin respuesta del servidor; no se inventan chats.", color = Colores.TextoSecundario, fontSize = 13.sp) }
            Spacer(Modifier.height(16.dp))
            Text("Usuarios permitidos", fontWeight = FontWeight.Bold, color = Colores.Texto)
            Spacer(Modifier.height(8.dp))
            Tarjeta(Modifier.fillMaxWidth()) { Text("Sin dato real de usuarios permitidos sin respuesta del servidor; no se inventan usuarios.", color = Colores.TextoSecundario, fontSize = 13.sp) }
            Spacer(Modifier.height(16.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Lock, Colores.Morado, Colores.LilaActivo, 44)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Token", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("El token nunca se muestra. Permanece oculto y protegido.", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Text("••••••••••", color = Colores.TextoSecundario)
                }
            }
            Spacer(Modifier.height(14.dp))
            Button(onClick = { aviso = "Guardar cambios con el puente real en su turno; nada se guardó a ciegas" },
                Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) {
                Text("Guardar cambios", fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp)); Icon(Icons.Filled.CheckCircle, null, Modifier.size(18.dp))
            }
            aviso?.let { Spacer(Modifier.height(10.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
}
