package com.dujani.artex.grabacion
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

// Imagen 021 Grabacion LLM: metricas, lista con estados, modelo y limites.
// El original no expone ruta propia de grabaciones en server/ (llmrec interno):
// honesto con guiones y PRÓXIMAMENTE, sin grabaciones ficticias.
@Composable
fun PantallaGrabacion(remoto: Boolean, direccion: String) {
    var filtro by remember { mutableStateOf("Todas") }
    var latencia by remember { mutableStateOf(1000f) }
    var tokens by remember { mutableStateOf(2048f) }
    var aviso by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") { BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" } }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Grabación LLM", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("grabaciones · modelo · latencia · tokens", color = Colores.TextoSecundario, fontSize = 12.sp)
                }
                Insignia("Sin datos", Colores.Morado, Colores.LilaActivo)
            }
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Row {
                    Column(Modifier.weight(1f)) { Text("GRABACIONES", fontSize = 10.sp, color = Colores.TextoSecundario); Text("—", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Colores.Texto) }
                    Column(Modifier.weight(1f)) { Text("MODELO", fontSize = 10.sp, color = Colores.TextoSecundario); Text("—", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Colores.Texto) }
                }
                Spacer(Modifier.height(10.dp))
                Row {
                    Column(Modifier.weight(1f)) { Text("LATENCIA", fontSize = 10.sp, color = Colores.TextoSecundario); Text("— ms", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Colores.Texto) }
                    Column(Modifier.weight(1f)) { Text("TOKENS", fontSize = 10.sp, color = Colores.TextoSecundario); Text("—", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Colores.Texto) }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Grabaciones", fontWeight = FontWeight.Bold, color = Colores.Texto, modifier = Modifier.weight(1f))
                Text("Ver todas", color = Colores.Morado, fontSize = 12.sp)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todas", "Completadas", "Procesando", "Con error").forEach { n ->
                    FilterChip(selected = filtro == n, onClick = { filtro = n }, label = { Text(n, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Colores.Morado, selectedLabelColor = Color.White))
                }
            }
            Spacer(Modifier.height(12.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Proximamente(if (remoto) "El servidor original no expone ruta de grabaciones LLM a la aplicación; sin grabaciones ficticias." else "La grabación LLM vive en tu servidor ARTEX; en Local no se finge.")
            }
            Spacer(Modifier.height(16.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Text("Modelo", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Text("Configuración de grabación", color = Colores.TextoSecundario, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                Text("Latencia objetivo  < ${latencia.toInt()} ms", fontSize = 13.sp, color = Colores.Texto)
                Slider(latencia, { latencia = it }, valueRange = 100f..3000f)
                Text("Máx. tokens  ${tokens.toInt()}", fontSize = 13.sp, color = Colores.Texto)
                Slider(tokens, { tokens = it }, valueRange = 512f..8192f)
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { aviso = "Nueva grabación requiere ruta del servidor" }, Modifier.weight(1f)) { Text("Nueva grabación", fontSize = 12.sp) }
                Button(onClick = { aviso = "Iniciar grabación requiere ruta del servidor" }, Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) { Text("Iniciar grabación", fontSize = 12.sp) }
            }
            aviso?.let { Spacer(Modifier.height(10.dp)); Text(it, color = Colores.Morado, fontSize = 13.sp) }
            Spacer(Modifier.height(20.dp))
        }
    }
}
