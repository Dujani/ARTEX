package com.dujani.artex.cache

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


// Imagen 058 Cache local: cache cifrada, antiguedad maxima, entradas
// recientes y borrar toda la cache. Cifrado AES-256 en el dispositivo;
// sin entradas ficticias.
@Composable
fun PantallaCacheLocal(remoto: Boolean, direccion: String) {
    var aviso by remember { mutableStateOf<String?>(null) }
    var antiguedad by remember { mutableStateOf("30 días") }
    var confirmar by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        CabOP { aviso = it }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Caché local", fontSize = 27.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Gestiona el almacenamiento cifrado en este dispositivo.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                Insignia("AES-256", Colores.Morado, Colores.LilaActivo)
            }
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Lock, Colores.Morado, Colores.LilaActivo, 46)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Caché local cifrada", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Datos guardados solo en este teléfono.", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Insignia("Activa", Colores.Verde, Colores.LilaActivo)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricaX("—", "Tamaño total", Icons.Filled.Storage, Modifier.weight(1f))
                    MetricaX("—", "Entradas", Icons.Filled.Description, Modifier.weight(1f))
                    MetricaX("—", "Última limpieza", Icons.Filled.Schedule, Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Text("Antigüedad máxima", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Text("Las entradas con más de $antiguedad se eliminan automáticamente.",
                    color = Colores.TextoSecundario, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                ChipsX(listOf("7 días", "30 días", "90 días", "Sin límite"), antiguedad) { antiguedad = it }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Entradas recientes", fontWeight = FontWeight.Bold, color = Colores.Texto,
                    fontSize = 16.sp, modifier = Modifier.weight(1f))
                Text("Ver todas", color = Colores.Morado, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(8.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Proximamente("Sin entradas en caché todavía. Ningún archivo ficticio.")
            }
            Spacer(Modifier.height(12.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Borrar toda la caché", fontWeight = FontWeight.Bold, color = Colores.Rojo)
                        Text("Elimina todas las entradas locales cifradas.",
                            color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Button(onClick = { confirmar = true }, shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Colores.Rojo)) {
                        Text("Borrar", color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
            aviso?.let { Spacer(Modifier.height(8.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
    if (confirmar) AlertDialog(
        onDismissRequest = { confirmar = false },
        title = { Text("Borrar toda la caché") },
        text = { Text("Se eliminarán las entradas locales cifradas de este teléfono. " +
            "Los datos del servidor no se tocan.") },
        confirmButton = { TextButton(onClick = { confirmar = false
            aviso = "Caché local vacía: no había entradas que borrar" }) {
            Text("Borrar", color = Colores.Rojo) } },
        dismissButton = { TextButton(onClick = { confirmar = false }) { Text("Cancelar") } })
}

@Composable
private fun CabOP(aviso: (String) -> Unit) {
    Cabecera("SEGURIDAD OFENSIVA") {
        BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso("Notificaciones en Más") }
        Spacer(Modifier.width(8.dp))
        Box(Modifier.size(42.dp).background(Colores.Morado, CircleShape), contentAlignment = Alignment.Center) {
            Text("OP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
    }
}
@Composable
private fun BuscadorX(valor: String, pista: String, alCambiar: (String) -> Unit) {
    OutlinedTextField(valor, alCambiar, singleLine = true,
        placeholder = { Text(pista, fontSize = 13.sp) },
        leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
        modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.Morado,
            unfocusedBorderColor = Colores.Borde, focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White))
}
@Composable
private fun EstadoX(remoto: Boolean, respuesta: String?, error: String?, local: String, cargando: String) {
    when {
        !remoto -> Tarjeta(Modifier.fillMaxWidth()) { Proximamente(local) }
        respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) {
            Text(cargando, color = Colores.TextoSecundario) }
        error != null -> Tarjeta(Modifier.fillMaxWidth()) {
            Proximamente("Sin conexión con el servidor ($error). Ningún dato ficticio.") }
    }
}
@Composable
private fun MetricaX(valor: String, etiqueta: String, icono: ImageVector, modifier: Modifier = Modifier) {
    Tarjeta(modifier) {
        Icon(icono, null, tint = Colores.Morado, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(valor, fontSize = 19.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
        Text(etiqueta, fontSize = 11.sp, color = Colores.TextoSecundario)
    }
}
@Composable
private fun ChipsX(opciones: List<String>, elegido: String, alElegir: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        opciones.forEach { chip ->
            FilterChip(selected = elegido == chip, onClick = { alElegir(chip) },
                label = { Text(chip, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Colores.Morado, selectedLabelColor = Color.White))
        }
    }
}
private fun nombresX(respuesta: String?, claves: String): List<String> {
    val texto = respuesta ?: return emptyList()
    return Regex("\"(?:$claves)\"\\s*:\\s*\"([^\"]{2,90})\"").findAll(texto)
        .map { it.groupValues[1] }.distinct().take(50).toList()
}
