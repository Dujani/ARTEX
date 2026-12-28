package com.dujani.artex.hallazgos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores

@Composable
fun PantallaHallazgos(remoto: Boolean, direccion: String) {
    var busqueda by remember { mutableStateOf("") }
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/findings")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val nombres = remember(respuesta, busqueda) {
        val texto = respuesta ?: return@remember emptyList()
        Regex("\""(?:title|name|host|description)\""\\s*:\\s*\""([^\"]{2,80})\""")
            .findAll(texto).map { it.groupValues[1] }.distinct()
            .filter { busqueda.isBlank() || it.contains(busqueda, ignoreCase = true) }
            .take(30).toList()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA")
        Column(Modifier.padding(horizontal = 18.dp)) {
            Text("Hallazgos", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
            Text("Evidencia vinculada a cada hallazgo", color = Colores.TextoSecundario, fontSize = 15.sp)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(busqueda, { busqueda = it }, singleLine = true,
                placeholder = { Text("Buscar en hallazgos") },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Colores.Morado, unfocusedBorderColor = Colores.Borde,
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White))
            Spacer(Modifier.height(16.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin datos en Local", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Spacer(Modifier.height(6.dp))
                    Proximamente("Los datos reales viven en tu servidor ARTEX. No se muestran datos ficticios.")
                }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin conexión con el servidor", fontWeight = FontWeight.Bold, color = Colores.Rojo)
                    Text(error!!, color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                nombres.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin resultados", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió elementos para mostrar.", color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> nombres.forEach { nombre ->
                    Tarjeta(Modifier.fillMaxWidth()) {
                        Text(nombre, fontWeight = FontWeight.SemiBold, color = Colores.Texto)
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
