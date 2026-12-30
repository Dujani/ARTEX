package com.dujani.artex.reintentos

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

// Imagen 064 Politica de reintentos LLM del original:
// GET y POST /api/llm/retry-policy, sin guardar a ciegas sin servidor.

@Composable
fun PantallaReintentos(remoto: Boolean, direccion: String) {
    var aviso by remember { mutableStateOf<String?>(null) }
    var intentos by remember { mutableStateOf(3f) }
    var esperaInicial by remember { mutableStateOf(2f) }
    var esperaMaxima by remember { mutableStateOf(30f) }
    var backoff by remember { mutableStateOf(true) }
    var factor by remember { mutableStateOf("x2") }
    var jitter by remember { mutableStateOf(true) }
    val alcance = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        if (remoto) ClienteArtex.obtener(direccion, "/api/llm/retry-policy")
            .onSuccess { aviso = "Política real cargada del servidor" }
            .onFailure { aviso = "Sin conexión con el servidor; valores de la imagen sin guardar" }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cab { aviso = it }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("CONFIGURACIÓN / MODELO DE LENGUAJE", color = Colores.TextoSecundario,
                fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Titulo("Política de reintentos",
                "Controla cómo el LLM reintenta ante errores temporales, tiempos de espera agotados o respuestas no válidas.")
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Refresh, Colores.Morado, Colores.LilaActivo, 42)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Política de reintentos LLM", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Espera e intentos entre llamadas al modelo", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Insignia("Guardada", Colores.Verde, Colores.VerdeFondo)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    listOf("1 Intento inicial", "2 Reintento", "3 Reintento", "Detener").forEach {
                        Text(it, color = Colores.TextoSecundario, fontSize = 11.sp) }
                }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Intentos máximos", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Incluye el intento inicial · 1 a 5 intentos", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Text(intentos.toInt().toString(), fontWeight = FontWeight.Black,
                        color = Colores.Texto, fontSize = 20.sp)
                }
                Slider(intentos, { intentos = it }, valueRange = 1f..5f, steps = 3)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Espera inicial", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Tiempo antes del primer reintento", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Text(esperaInicial.toInt().toString() + " s", color = Colores.Morado, fontWeight = FontWeight.Bold)
                }
                Slider(esperaInicial, { esperaInicial = it }, valueRange = 0.5f..10f)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Espera máxima", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Tope máximo entre reintentos", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Text(esperaMaxima.toInt().toString() + " s", color = Colores.Morado, fontWeight = FontWeight.Bold)
                }
                Slider(esperaMaxima, { esperaMaxima = it }, valueRange = 5f..60f)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Backoff exponencial", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Multiplica la espera en cada intento", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Switch(backoff, { backoff = it })
                }
                Spacer(Modifier.height(8.dp))
                Text("Factor de multiplicación", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Spacer(Modifier.height(6.dp))
                Chips(listOf("x1,5", "x2", "x3", "x4"), factor) { factor = it }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Añadir jitter (aleatoriedad)", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text("Evita picos de llamadas simultáneas", color = Colores.TextoSecundario, fontSize = 12.sp)
                    }
                    Switch(jitter, { jitter = it })
                }
                Spacer(Modifier.height(12.dp))
                BotonMorado("Guardar política") {
                    if (!remoto) aviso = "En Local no se guarda a ciegas; la política vive en tu servidor"
                    else alcance.launch {
                        val json = "{\"max_attempts\":" + intentos.toInt() +
                            ",\"initial_delay_seconds\":" + esperaInicial.toInt() +
                            ",\"max_delay_seconds\":" + esperaMaxima.toInt() +
                            ",\"exponential_backoff\":" + backoff + ",\"jitter\":" + jitter + "}"
                        ClienteArtex.enviar(direccion, "/api/llm/retry-policy", json)
                            .onSuccess { aviso = "Política guardada en el servidor" }
                            .onFailure { aviso = "No se pudo guardar: " + it.message }
                    } }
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
