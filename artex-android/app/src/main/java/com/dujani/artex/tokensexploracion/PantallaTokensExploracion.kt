package com.dujani.artex.tokensexploracion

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

// Imagen 070 Tokens de exploracion del original
// GET /api/exploration/tokens, sin consumo ni coste ficticio.

@Composable
fun PantallaTokensExploracion(remoto: Boolean, direccion: String) {
    var aviso by remember { mutableStateOf<String?>(null) }
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        if (remoto) ClienteArtex.obtener(direccion, "/api/exploration/tokens")
            .onSuccess { respuesta = it }
            .onFailure { error = it.message }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cab { aviso = it }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Titulo("Tokens de exploración", "Uso y presupuesto de tokens de la exploración.", "Servidor")

            Tarjeta(Modifier.fillMaxWidth(), seleccionada = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.BarChart, Color.White, Colores.Morado, 46)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Tokens de exploración", fontWeight = FontWeight.Black, color = Colores.Texto, fontSize = 18.sp)
                        Text("De tu presupuesto real del servidor", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Insignia("Sin dato", Colores.Ambar, Colores.AmbarFondo)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Metrica("—", "Tokens usados", Icons.Filled.BarChart, Modifier.weight(1f))
                    Metrica("—", "Uso presupuesto", Icons.Filled.PieChart, Modifier.weight(1f))
                    Metrica("—", "Proyección", Icons.Filled.ShowChart, Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Metrica("—", "Tareas", Icons.Filled.Assignment, Modifier.weight(1f))
                Metrica("—", "Hallazgos", Icons.Filled.Shield, Modifier.weight(1f))
                Metrica("—", "Activos", Icons.Filled.Dns, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            Text("Actividad de exploración", fontWeight = FontWeight.Black, color = Colores.Texto, fontSize = 17.sp)
            Spacer(Modifier.height(8.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Proximamente("Sin serie real de actividad sin servidor; no se dibuja gráfica ficticia.")
            }
            Spacer(Modifier.height(12.dp))
            Text("Hallazgos por severidad", fontWeight = FontWeight.Black, color = Colores.Texto, fontSize = 17.sp)
            Spacer(Modifier.height(8.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Proximamente("Sin conteos reales por severidad sin servidor.")
            }
            Spacer(Modifier.height(14.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) {
                    Proximamente("Este apartado vive en tu servidor ARTEX; en Local no se fingen sus datos.") }
                respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Consultando datos reales del servidor…", color = Colores.TextoSecundario) }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Proximamente("Sin conexión con el servidor ($error). Ningún dato ficticio.") }
                else -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Respuesta real del servidor", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text(respuesta!!.take(400), color = Colores.TextoSecundario, fontSize = 12.sp) }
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
