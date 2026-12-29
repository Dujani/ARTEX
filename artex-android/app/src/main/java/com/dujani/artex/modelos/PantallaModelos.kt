package com.dujani.artex.modelos

import androidx.compose.foundation.background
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

// Imagen 012 Modelos LLM: perfiles clave, clave guardada oculta, cadena de
// rotacion. Perfiles reales de GET /api/llm/profiles del original; la clave
// nunca se muestra. Sin servidor, honesto sin perfiles ficticios.
@Composable
fun PantallaModelos(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var buscar by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf<String?>(null) }
    var rotacion by remember { mutableStateOf(true) }
    fun cargar() {
        if (!remoto) return
        respuesta = null; error = null
    }
    LaunchedEffect(remoto, direccion, aviso == "recargar") {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/llm/profiles")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val perfiles = remember(respuesta) {
        val texto = respuesta ?: return@remember emptyList<Triple<String, String, String>>()
        Regex(""""(?:name|model)"\s*:\s*"([^"]{2,80})"""").findAll(texto)
            .map { it.groupValues[1] }.distinct().take(20)
            .map { Triple(it, "Perfil del servidor", "Clave guardada sin mostrar valor") }.toList()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Insignia(if (remoto) "Servidor" else "Local", Colores.Morado, Colores.LilaActivo)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { cargar(); aviso = "recargar" }) {
                    Icon(Icons.Filled.Refresh, null, tint = Colores.Morado, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp)); Text("Actualizar", color = Colores.Morado)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Modelos LLM", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Perfiles clave para evaluación ofensiva.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                Button(onClick = { aviso = if (remoto) "Nuevo perfil: formulario en su turno del bucle" else "En Local no se crean perfiles del servidor" },
                    colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado),
                    shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text("Nuevo perfil", color = Color.White, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    Triple(Icons.Filled.Shield, if (respuesta != null) "${perfiles.size}" else "—", "Perfiles clave"),
                    Triple(Icons.Filled.Key, "Guardada", "Clave oculta"),
                    Triple(Icons.Filled.Sync, "3 pasos", "Cadena de rotación")
                ).forEach { (icono, valor, etiqueta) ->
                    Tarjeta(Modifier.weight(1f)) {
                        Icon(icono, null, tint = Colores.Morado, modifier = Modifier.size(20.dp))
                        Text(valor, fontWeight = FontWeight.Black, fontSize = 17.sp, color = Colores.Texto)
                        Text(etiqueta, color = Colores.TextoSecundario, fontSize = 11.sp)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(buscar, { buscar = it }, singleLine = true,
                placeholder = { Text("Buscar modelo o proveedor…", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
                modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.Morado,
                    unfocusedBorderColor = Colores.Borde, focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White))
            Spacer(Modifier.height(12.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin perfiles en Local", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("Los perfiles LLM y sus claves viven cifrados en tu servidor ARTEX; en Local no se fingen modelos.")
                }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin conexión con el servidor", fontWeight = FontWeight.Bold, color = Colores.Rojo)
                    Text(error!!, color = Colores.TextoSecundario, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("Sin conexión no se muestran perfiles ficticios ni claves.")
                }
                perfiles.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin perfiles", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió perfiles LLM; crea el primero con Nuevo perfil.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> perfiles.filter { buscar.isBlank() || it.first.contains(buscar, true) }
                    .forEach { (nombre, sub, clave) ->
                        Tarjeta(Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconoEnCaja(Icons.Filled.Psychology, Colores.Morado, Colores.LilaActivo, 44)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(nombre, fontWeight = FontWeight.Bold, color = Colores.Texto)
                                        Spacer(Modifier.width(8.dp))
                                        Insignia("Activo", Color(0xFF1B8A4B), Color(0xFFE2F4E8))
                                    }
                                    Text(sub, color = Colores.TextoSecundario, fontSize = 12.sp)
                                }
                                Icon(Icons.Filled.MoreVert, null, tint = Colores.TextoSecundario)
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Key, null, tint = Colores.TextoSecundario, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Clave API  ••••••••••••", color = Colores.TextoSecundario, fontSize = 12.sp,
                                    modifier = Modifier.weight(1f))
                                Text(clave, color = Color(0xFF1B8A4B), fontSize = 11.sp)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row {
                                TextButton(onClick = { aviso = "Probar $nombre contra el servidor en su turno" }) {
                                    Icon(Icons.Filled.PlayArrow, null, tint = Colores.Morado, modifier = Modifier.size(16.dp))
                                    Text("Probar", color = Colores.Morado)
                                }
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { aviso = "Editar $nombre en su turno del bucle" }) {
                                    Icon(Icons.Filled.Edit, null, tint = Colores.TextoSecundario, modifier = Modifier.size(16.dp))
                                    Text("Editar", color = Colores.Texto)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
            }
            Spacer(Modifier.height(6.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Sync, Colores.Morado, Colores.LilaActivo, 40)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Cadena de rotación", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Orden de uso automático ante fallos",
                            color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Switch(rotacion, { rotacion = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = Colores.Morado))
                }
                Spacer(Modifier.height(10.dp))
                Text("Principal → Respaldo → Alterno. Si un modelo falla o supera el límite, se rota al siguiente perfil de la cadena.",
                    color = Colores.TextoSecundario, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { aviso = "Validar cadena contra el servidor en su turno" },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Text("Validar cadena", color = Colores.Morado, fontSize = 13.sp)
                    }
                    Button(onClick = { aviso = "Editar cadena en su turno del bucle" },
                        modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) {
                        Text("Editar cadena", color = Color.White, fontSize = 13.sp)
                    }
                }
            }
            if (aviso != null && aviso != "recargar") {
                Spacer(Modifier.height(10.dp))
                Text(aviso!!, color = Colores.TextoSecundario, fontSize = 13.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
