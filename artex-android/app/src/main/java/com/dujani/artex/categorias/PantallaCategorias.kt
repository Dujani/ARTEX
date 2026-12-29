package com.dujani.artex.categorias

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

// Imagen 046 Categorias de tarea: buscador, Crear/Editar y tarjetas con
// progreso. Categorias reales de GET /api/task-categories del original;
// sin servidor, honesto sin categorias ficticias ni datos de demostracion.
@Composable
fun PantallaCategorias(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var buscar by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/task-categories")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val categorias = remember(respuesta) {
        val texto = respuesta ?: return@remember emptyList<String>()
        Regex(""""(?:name|nombre)"\s*:\s*"([^"]{2,80})"""").findAll(texto)
            .map { it.groupValues[1] }.distinct().take(50).toList()
    }
    val visibles = categorias.filter { buscar.isBlank() || it.contains(buscar, true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            OutlinedTextField(buscar, { buscar = it }, singleLine = true,
                placeholder = { Text("Buscar categoría de tarea…", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
                trailingIcon = { Icon(Icons.Filled.Tune, null, tint = Colores.Morado) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.Morado,
                    unfocusedBorderColor = Colores.Borde,
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White))
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Categorías de tarea", fontSize = 24.sp,
                        fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text(if (respuesta != null) "${categorias.size} categorías" else "Sin datos del servidor",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                Button(onClick = { aviso = if (remoto) "Crear categoría: formulario en su turno del bucle"
                        else "Crear categoría requiere tu servidor ARTEX" },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) {
                    Icon(Icons.Filled.Add, null, tint = Color.White)
                    Text("Crear", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = { aviso = "Editar categorías en su turno del bucle" },
                    shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Filled.Edit, null, tint = Colores.Morado)
                    Spacer(Modifier.width(4.dp))
                    Text("Editar", color = Colores.Texto, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(14.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) {
                    Proximamente("Las categorías viven en tu servidor ARTEX; en Local no se fingen.")
                }
                respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Cargando categorías del servidor…", color = Colores.TextoSecundario)
                }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Proximamente("Sin conexión con el servidor ($error). Ninguna categoría ficticia.")
                }
                visibles.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin resultados", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió categorías para esta búsqueda.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> visibles.forEach { nombre ->
                    Tarjeta(Modifier.fillMaxWidth(), alTocar = {
                        aviso = "$nombre: detalle en su turno del bucle" }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoEnCaja(Icons.Filled.Category, Colores.Morado, Colores.LilaActivo, 52)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(nombre, fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 16.sp)
                                Text("Categoría real del servidor",
                                    color = Colores.TextoSecundario, fontSize = 12.sp)
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(progress = { 0f },
                                    modifier = Modifier.fillMaxWidth().height(6.dp),
                                    color = Colores.Morado, trackColor = Colores.LilaActivo)
                                Text("— tareas · —%", color = Colores.TextoSecundario, fontSize = 12.sp)
                            }
                            Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
            aviso?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, color = Colores.Morado, fontSize = 13.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
