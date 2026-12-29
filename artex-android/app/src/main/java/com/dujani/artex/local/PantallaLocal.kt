package com.dujani.artex.local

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


// Imagen 057 Local en este telefono: destinos, que corre local y que exige
// servidor. Local honesto: sin destinos ficticios y PRÓXIMAMENTE en rojo
// donde el motor exige servidor Linux.
@Composable
fun PantallaLocal(remoto: Boolean, direccion: String) {
    var aviso by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        CabOP { aviso = it }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Tarjeta(Modifier.fillMaxWidth(), seleccionada = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.PhoneAndroid, Color.White, Colores.Morado, 52)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Local en este teléfono", fontWeight = FontWeight.Black,
                            color = Colores.Texto, fontSize = 18.sp)
                        Text("Todo el análisis local se ejecuta en tu dispositivo. " +
                            "Tus objetivos y resultados no salen de aquí.",
                            color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Insignia("Sin conexión", Colores.Morado, Colores.LilaActivo)
                    Insignia("Sin nube", Colores.Morado, Colores.LilaActivo)
                    Insignia("Guardado local", Colores.Verde, Colores.LilaActivo)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Destinos", fontWeight = FontWeight.Bold, color = Colores.Texto,
                    fontSize = 16.sp, modifier = Modifier.weight(1f))
                Text("Ver todos", color = Colores.Morado, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(8.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Proximamente("Sin destinos locales todavía: añade solo hosts exactos con " +
                    "autorización escrita en Alcance local. Ningún destino ficticio.")
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Tarjeta(Modifier.weight(1f)) {
                    Text("Qué corre local", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("En este teléfono", color = Colores.TextoSecundario, fontSize = 11.sp)
                    Spacer(Modifier.height(6.dp))
                    listOf("Inventario y reconocimiento", "Escaneo de puertos (TCP)",
                        "Análisis de cabeceras y TLS", "Clasificación de hallazgos").forEach {
                        Row { Icon(Icons.Filled.Check, null, tint = Colores.Verde,
                                modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(it, fontSize = 12.sp, color = Colores.Texto) }
                    }
                }
                Tarjeta(Modifier.weight(1f)) {
                    Text("Qué exige servidor", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("Requiere conexión", color = Colores.TextoSecundario, fontSize = 11.sp)
                    Spacer(Modifier.height(6.dp))
                    listOf("Explotación avanzada", "Base de vulnerabilidades",
                        "Colaboración en equipo", "Informes completos").forEach {
                        Row { Icon(Icons.Filled.CloudOff, null, tint = Colores.Rojo,
                                modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(it, fontSize = 12.sp, color = Colores.Texto) }
                    }
                    Spacer(Modifier.height(6.dp))
                    Proximamente("Aún no disponible en esta versión local.")
                }
            }
            aviso?.let { Spacer(Modifier.height(8.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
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
    return Regex("\"(?:$claves)\"\s*:\s*\"([^\"]{2,90})\"").findAll(texto)
        .map { it.groupValues[1] }.distinct().take(50).toList()
}
