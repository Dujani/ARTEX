package com.dujani.artex.cola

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

// Imagen 059 Cola local cifrada: acciones guardadas solo en este
// dispositivo, nada se ejecuta solo, confirmar una a una. Sin acciones ficticias.

@Composable
fun PantallaColaLocal(remoto: Boolean, direccion: String) {
    var aviso by remember { mutableStateOf<String?>(null) }
    var filtro by remember { mutableStateOf("Todas") }
    var confirmar by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cab { aviso = it }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Tarjeta(Modifier.fillMaxWidth(), seleccionada = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Lock, Color.White, Colores.Morado, 46)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Cola local cifrada", fontWeight = FontWeight.Black, color = Colores.Texto, fontSize = 18.sp)
                        Text("Tus acciones se guardan solo en este dispositivo.", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Insignia("AES-256", Colores.Morado, Colores.LilaActivo)
                    Insignia("Local · Sin nube", Colores.Verde, Colores.VerdeFondo)
                }
                Spacer(Modifier.height(8.dp))
                Text("Cifrado en reposo", color = Colores.TextoSecundario, fontSize = 12.sp)
            }
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Shield, Colores.Morado, Colores.LilaActivo, 42)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Nada se ejecuta solo", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Cada acción requiere tu confirmación una a una antes de cualquier paso.",
                            color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Switch(confirmar, { confirmar = it })
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Confirmar una a una", fontWeight = FontWeight.Black, color = Colores.Texto,
                    fontSize = 17.sp, modifier = Modifier.weight(1f))
                Text("0 de 0 confirmadas", color = Colores.TextoSecundario, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Chips(listOf("Todas", "Pendientes", "Confirmadas"), filtro) { filtro = it }
            Spacer(Modifier.height(12.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Proximamente("Sin acciones en cola en este teléfono. Ninguna acción ficticia; " +
                    "las que guardes sin conexión aparecerán aquí para confirmarlas una a una.")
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
private fun Campo(valor: String, pista: String, clave: Boolean = false, alCambiar: (String) -> Unit) {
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
