package com.dujani.artex.exportarinforme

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores
import kotlinx.coroutines.launch

// Imagen 179 Exportar informe: apartado del original, sin datos de demostracion.
// Consulta real /api/exploration/findings; sin servidor se declara el motivo exacto.

@Composable
fun PantallaExportarInforme(remoto: Boolean, direccion: String) {
    var aviso by remember { mutableStateOf<String?>(null) }
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val alcance = rememberCoroutineScope()
    fun consultar() {
        if (!remoto) return
        alcance.launch {
            ClienteArtex.obtener(direccion, "/api/exploration/findings")
                .onSuccess { respuesta = it; error = null }
                .onFailure { error = it.message; respuesta = null }
        }
    }
    LaunchedEffect(Unit) { consultar() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cab { aviso = it }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Titulo("Exportar informe", "Elige el formato y las secciones a incluir", "Panel")
            Tarjeta(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(84.dp).background(Colores.LilaActivo, CircleShape),
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Description, null, tint = Colores.Morado, modifier = Modifier.size(42.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Exportar informe", fontWeight = FontWeight.Black, color = Colores.Texto, fontSize = 21.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Formatos reales: Markdown, PDF, HTML, JSON y CSV.", color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                Spacer(Modifier.height(14.dp))
                Fila(Icons.Filled.Description, "Markdown", ".md — Ideal para repositorios")
                Fila(Icons.Filled.PictureAsPdf, "PDF", ".pdf — Para compartir e imprimir")
                Fila(Icons.Filled.Code, "HTML", ".html — Informe interactivo")
                Fila(Icons.Filled.DataObject, "JSON", ".json — Integraciones y automatización")
                Fila(Icons.Filled.TableChart, "CSV", ".csv — Hallazgos en formato tabular")
            }
            Spacer(Modifier.height(14.dp))
            BotonMorado("Exportar") { consultar(); aviso = "Repite la consulta real; sin datos reales no se finge ninguna acción." }
            Spacer(Modifier.height(12.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) {
                    Proximamente("Este estado se comprueba contra tu servidor ARTEX; en Local no se fingen sus datos.") }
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
        if (insignia != null) Insignia(insignia,
            if (insignia == "PRÓXIMAMENTE") Colores.Rojo else Colores.Morado,
            if (insignia == "PRÓXIMAMENTE") Colores.RojoFondo else Colores.LilaActivo)
    }
    Spacer(Modifier.height(14.dp))
}
@Composable
private fun BotonMorado(texto: String, alTocar: () -> Unit) {
    Button(onClick = alTocar, modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) {
        Text(texto, color = Color.White, fontWeight = FontWeight.Bold) }
}
@Composable
private fun Fila(icono: ImageVector, titulo: String, detalle: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
        IconoEnCaja(icono, Colores.Morado, Colores.LilaActivo, 40)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, fontWeight = FontWeight.SemiBold, color = Colores.Texto, fontSize = 14.sp)
            Text(detalle, color = Colores.TextoSecundario, fontSize = 12.sp)
        }
        Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
    }
}
