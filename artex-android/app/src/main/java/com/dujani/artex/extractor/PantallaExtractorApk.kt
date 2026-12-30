package com.dujani.artex.extractor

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

// Imagen 060 Extractor de superficie APK: analisis estatico sin ejecutar
// el paquete, permisos, componentes, huella y limites. Sin APK ficticio.

@Composable
fun PantallaExtractorApk(remoto: Boolean, direccion: String) {
    var aviso by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cab { aviso = it }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("ANÁLISIS ESTÁTICO · SIN EJECUCIÓN", color = Colores.Morado, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Titulo("Extractor de superficie APK", "Sin ejecutar el paquete. Extrae paquete, permisos, componentes, huella y límites sin instalar ni abrir el APK.")
            Tarjeta(Modifier.fillMaxWidth()) {
                Fila(Icons.Filled.Android, "Sin archivo seleccionado", "Elige un APK de tu dispositivo para analizar su superficie.")
                Spacer(Modifier.height(8.dp))
                BotonMorado("Extraer superficie sin ejecutar") {
                    aviso = "Selecciona primero un archivo APK; no se instala ni se abre, solo lectura del manifiesto y recursos" }
                Spacer(Modifier.height(6.dp))
                Text("No se instala · No se abre código · Solo lectura del manifiesto y recursos",
                    color = Colores.TextoSecundario, fontSize = 11.sp)
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Metrica("—", "Permisos", Icons.Filled.Key, Modifier.weight(1f))
                Metrica("—", "Componentes", Icons.Filled.Apps, Modifier.weight(1f))
                Metrica("—", "SHA-256", Icons.Filled.Fingerprint, Modifier.weight(1f))
                Metrica("—", "Límites", Icons.Filled.Warning, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Text("Paquete", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Proximamente("Sin APK analizado todavía. Nombre de paquete, versión, SDK y firma saldrán del archivo real que elijas.")
            }
            Spacer(Modifier.height(12.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Text("Permisos", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Text("Sin permisos que mostrar sin un APK real.", color = Colores.TextoSecundario, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Text("Componentes", fontWeight = FontWeight.Bold, color = Colores.Texto)
                Text("Actividades, servicios, receptores y proveedores del manifiesto real.",
                    color = Colores.TextoSecundario, fontSize = 12.sp)
            }
            Spacer(Modifier.height(12.dp))
            Tarjeta(Modifier.fillMaxWidth()) {
                Text("Límites de extracción", fontWeight = FontWeight.Bold, color = Colores.Ambar)
                Text("No se ejecuta código ni se instala el APK. No se analiza tráfico ni comportamiento en tiempo real. " +
                    "Resultado limitado a manifiesto, recursos y metadatos.", color = Colores.TextoSecundario, fontSize = 12.sp)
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
