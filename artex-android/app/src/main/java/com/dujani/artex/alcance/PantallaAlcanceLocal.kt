package com.dujani.artex.alcance

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores
import kotlinx.coroutines.launch

// Imagen 061 Alcance local: un unico host autorizado, comprobacion HTTP
// solo con autorizacion expresa. Sin resultados ficticios.

@Composable
fun PantallaAlcanceLocal(remoto: Boolean, direccion: String) {
    var aviso by remember { mutableStateOf<String?>(null) }
    var host by remember { mutableStateOf("") }
    var puerto by remember { mutableStateOf("80") }
    var protocolo by remember { mutableStateOf("HTTP") }
    var autorizado by remember { mutableStateOf(false) }
    var confirmo by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cab { aviso = it }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("PANEL", color = Colores.TextoSecundario, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Titulo("Alcance local", "Configura y verifica un único host autorizado.")
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Alcance local", fontWeight = FontWeight.Bold, color = Colores.Texto, modifier = Modifier.weight(1f))
                    Insignia("Solo red local", Colores.Verde, Colores.VerdeFondo)
                }
                Spacer(Modifier.height(10.dp))
                Text("Host exacto", fontWeight = FontWeight.SemiBold, color = Colores.Texto, fontSize = 13.sp)
                Campo(host, "192.168.1.25") { host = it }
                Text("Sin rangos, sin subredes. Un solo host.", color = Colores.TextoSecundario, fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("Puerto", fontWeight = FontWeight.SemiBold, color = Colores.Texto, fontSize = 13.sp)
                        Campo(puerto, "80") { puerto = it }
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Protocolo", fontWeight = FontWeight.SemiBold, color = Colores.Texto, fontSize = 13.sp)
                        Chips(listOf("HTTP", "HTTPS"), protocolo) { protocolo = it }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Shield, Colores.Morado, Colores.LilaActivo, 42)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Autorización requerida", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Actúa únicamente sobre el host indicado y solo si cuentas con autorización expresa. " +
                            "Fuera de alcance no se realiza ninguna acción.", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Switch(autorizado, { autorizado = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(confirmo, { confirmo = it })
                    Text("Confirmo que tengo autorización para esta comprobación.",
                        color = Colores.Texto, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Comprobación HTTP", fontWeight = FontWeight.Bold, color = Colores.Texto, modifier = Modifier.weight(1f))
                    Insignia("Pendiente", Colores.Ambar, Colores.AmbarFondo)
                }
                Text("Verificación rápida del servicio web", color = Colores.TextoSecundario, fontSize = 12.sp)
                Fila(Icons.Filled.CheckCircle, "Resolución del host", "Sin comprobar", "—")
                Fila(Icons.Filled.CheckCircle, "Puerto abierto", "Sin comprobar", "—")
                Fila(Icons.Filled.CheckCircle, "Respuesta HTTP", "Sin comprobar", "—")
                Spacer(Modifier.height(8.dp))
                BotonMorado("Iniciar comprobación HTTP") {
                    aviso = when {
                        host.isBlank() -> "Escribe primero el host exacto autorizado"
                        !autorizado || !confirmo -> "Falta tu autorización expresa confirmada; no se realiza ninguna acción"
                        else -> "Comprobación declarada: solo petición HEAD/GET al host exacto, sin cambios en el host"
                    } }
                Spacer(Modifier.height(6.dp))
                Text("Solo petición HEAD/GET · Sin cambios en el host", color = Colores.TextoSecundario, fontSize = 11.sp)
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Metrica("—", "Tareas", Icons.Filled.Assignment, Modifier.weight(1f))
                Metrica("—", "Hallazgos", Icons.Filled.Shield, Modifier.weight(1f))
                Metrica("—", "Activos", Icons.Filled.Dns, Modifier.weight(1f))
            }
            aviso?.let { Spacer(Modifier.height(8.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun Cab(aviso: (String) -> Unit) {
    Cabecera("SEGURIDAD OFENSIVA") {
        BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso("Notificaciones en Más") }
        Spacer(Modifier.width(8.dp))
        Box(Modifier.size(42.dp).background(Colores.Morado, CircleShape), contentAlignment = Alignment.Center) {
            Text("OP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
    }
}
@Composable
private fun Titulo(t: String, s: String, insignia: String? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(t, fontSize = 26.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
            Text(s, color = Colores.TextoSecundario, fontSize = 13.sp)
        }
        if (insignia != null) Insignia(insignia, Colores.Morado, Colores.LilaActivo)
    }
    Spacer(Modifier.height(14.dp))
}
@Composable
private fun Metrica(valor: String, etiqueta: String, icono: ImageVector, modifier: Modifier = Modifier) {
    Tarjeta(modifier) {
        Icon(icono, null, tint = Colores.Morado, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(valor, fontSize = 18.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
        Text(etiqueta, fontSize = 11.sp, color = Colores.TextoSecundario)
    }
}
@Composable
private fun Chips(opciones: List<String>, elegido: String, alElegir: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        opciones.forEach { chip ->
            FilterChip(selected = elegido == chip, onClick = { alElegir(chip) },
                label = { Text(chip, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Colores.Morado, selectedLabelColor = Color.White))
        }
    }
}
@Composable
private fun Campo(valor: String, pista: String, alCambiar: (String) -> Unit, clave: Boolean = false) {
    OutlinedTextField(valor, alCambiar, singleLine = true,
        placeholder = { Text(pista, fontSize = 13.sp) },
        visualTransformation = if (clave) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.Morado,
            unfocusedBorderColor = Colores.Borde, focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White))
}
@Composable
private fun BotonMorado(texto: String, alTocar: () -> Unit) {
    Button(onClick = alTocar, modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) {
        Text(texto, color = Color.White, fontWeight = FontWeight.Bold) }
}
@Composable
private fun Fila(icono: ImageVector, titulo: String, detalle: String, valor: String = "") {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
        IconoEnCaja(icono, Colores.Morado, Colores.LilaActivo, 40)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, fontWeight = FontWeight.SemiBold, color = Colores.Texto, fontSize = 14.sp)
            Text(detalle, color = Colores.TextoSecundario, fontSize = 12.sp)
        }
        if (valor.isNotEmpty()) Text(valor, color = Colores.TextoSecundario, fontSize = 12.sp)
    }
}
