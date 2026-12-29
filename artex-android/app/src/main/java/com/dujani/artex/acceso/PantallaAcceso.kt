package com.dujani.artex.acceso

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores
import kotlinx.coroutines.launch

// Imagen 017 Acceso: selector Local/Remoto, usuario y contrasena, Entrar.
// Acceso real POST /api/auth/login del original, directo sin intermediarios.
// La contrasena nunca se guarda ni se muestra en registros.
@Composable
fun PantallaAcceso(remotoInicial: Boolean, direccion: String, alEntrar: (Boolean) -> Unit) {
    var remoto by remember { mutableStateOf(remotoInicial) }
    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var verContrasena by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var entrando by remember { mutableStateOf(false) }
    val alcance = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Settings, "Ajustes") { aviso = "Ajustes en Más, tras entrar" }
        }
        Column(Modifier.padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Insignia("ACCESO SEGURO", Colores.Morado, Colores.LilaActivo)
            Spacer(Modifier.height(8.dp))
            Text("Acceso", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
            Text("Inicia sesión para continuar", color = Colores.TextoSecundario, fontSize = 14.sp)
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Tarjeta(Modifier.weight(1f), seleccionada = !remoto, alTocar = { remoto = false }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        IconoEnCaja(Icons.Filled.PhoneAndroid, Colores.Morado, Colores.LilaActivo, 48)
                        Spacer(Modifier.height(8.dp))
                        Text("Local", fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 16.sp)
                        Text("En este teléfono", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                }
                Tarjeta(Modifier.weight(1f), seleccionada = remoto, alTocar = { remoto = true }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        IconoEnCaja(Icons.Filled.Dns, Colores.Morado, Colores.LilaActivo, 48)
                        Spacer(Modifier.height(8.dp))
                        Text("Remoto", fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 16.sp)
                        Text("Servidor", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Column(Modifier.fillMaxWidth()) {
                Text("Usuario", fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(usuario, { usuario = it }, singleLine = true,
                    placeholder = { Text("usuario") },
                    leadingIcon = { Icon(Icons.Filled.Person, null, tint = Colores.TextoSecundario) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.Morado,
                        unfocusedBorderColor = Colores.Borde,
                        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White))
                Spacer(Modifier.height(14.dp))
                Text("Contraseña", fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(contrasena, { contrasena = it }, singleLine = true,
                    placeholder = { Text("••••••••") },
                    leadingIcon = { Icon(Icons.Filled.Lock, null, tint = Colores.TextoSecundario) },
                    trailingIcon = {
                        IconButton(onClick = { verContrasena = !verContrasena }) {
                            Icon(if (verContrasena) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                "Ver contraseña", tint = Colores.TextoSecundario)
                        }
                    },
                    visualTransformation = if (verContrasena) VisualTransformation.None
                        else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.Morado,
                        unfocusedBorderColor = Colores.Borde,
                        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White))
                TextButton(onClick = { aviso = "La recuperación la gestiona tu servidor ARTEX; sin servidor no se finge" },
                    modifier = Modifier.align(Alignment.End)) {
                    Text("¿Olvidaste tu contraseña?", color = Colores.Morado, fontSize = 13.sp)
                }
            }
            Button(
                onClick = {
                    if (!remoto) {
                        aviso = null; alEntrar(false)
                    } else if (usuario.isBlank() || contrasena.isBlank()) {
                        aviso = "Escribe usuario y contraseña de tu servidor ARTEX."
                    } else if (!entrando) {
                        entrando = true; aviso = "Comprobando acceso en tu servidor…"
                        alcance.launch {
                            val json = """{"username":${comillas(usuario)},"password":${comillas(contrasena)}}"""
                            val r = ClienteArtex.enviar(direccion, "/api/auth/login", json)
                            entrando = false
                            if (r.isSuccess) { contrasena = ""; alEntrar(true) }
                            else aviso = "Acceso rechazado o sin conexión: ${r.exceptionOrNull()?.message}"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)
            ) {
                Text(if (entrando) "Entrando…" else "Entrar", color = Color.White,
                    fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Filled.ArrowForward, null, tint = Color.White)
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Link, null, tint = Colores.Morado, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Conexión directa sin intermediarios", fontWeight = FontWeight.SemiBold,
                        color = Colores.Texto, fontSize = 13.sp)
                    Text("Tu acceso va directo al destino, sin proxies ni relays.",
                        color = Colores.TextoSecundario, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Shield, Colores.Morado, Colores.LilaActivo, 42)
                    Spacer(Modifier.width(12.dp))
                    Text("Tus credenciales solo se usan para autenticarte en el destino seleccionado.",
                        color = Colores.TextoSecundario, fontSize = 12.sp)
                }
            }
            aviso?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = Colores.Rojo, fontSize = 13.sp)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun comillas(texto: String): String =
    "\"" + texto.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
