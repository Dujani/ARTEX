package com.dujani.artex.empresas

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

// Imagen 045 Empresas: titulo, buscador, Crear empresa y tarjetas con
// editar/eliminar. Empresas reales de GET /api/companies del original;
// sin servidor, honesto sin empresas ficticias ni datos de demostracion.
@Composable
fun PantallaEmpresas(remoto: Boolean, direccion: String) {
    var respuesta by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var buscar by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(remoto, direccion) {
        if (remoto) {
            val r = ClienteArtex.obtener(direccion, "/api/companies")
            if (r.isSuccess) respuesta = r.getOrNull() else error = r.exceptionOrNull()?.message
        }
    }
    val empresas = remember(respuesta) {
        val texto = respuesta ?: return@remember emptyList<String>()
        Regex(""""(?:name|nombre)"\s*:\s*"([^"]{2,80})"""").findAll(texto)
            .map { it.groupValues[1] }.distinct().take(50).toList()
    }
    val visibles = empresas.filter { buscar.isBlank() || it.contains(buscar, true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.Notifications, "Notificaciones") { aviso = "Notificaciones en Más" }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Empresas", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
                    Text("Gestiona las organizaciones objetivo",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                Insignia(if (respuesta != null) "${empresas.size} empresas" else "Sin datos",
                    Colores.Morado, Colores.LilaActivo)
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(buscar, { buscar = it }, singleLine = true,
                placeholder = { Text("Buscar por nombre o sector…", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = Colores.TextoSecundario) },
                trailingIcon = { Icon(Icons.Filled.Tune, null, tint = Colores.Morado) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.Morado,
                    unfocusedBorderColor = Colores.Borde,
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White))
            Spacer(Modifier.height(12.dp))
            Button(onClick = { aviso = if (remoto) "Crear empresa: formulario en su turno del bucle"
                    else "Crear empresa requiere tu servidor ARTEX" },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Colores.Morado)) {
                Icon(Icons.Filled.Add, null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Crear empresa", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(14.dp))
            when {
                !remoto -> Tarjeta(Modifier.fillMaxWidth()) {
                    Proximamente("Las empresas viven en tu servidor ARTEX; en Local no se fingen.")
                }
                respuesta == null && error == null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Cargando empresas del servidor…", color = Colores.TextoSecundario)
                }
                error != null -> Tarjeta(Modifier.fillMaxWidth()) {
                    Proximamente("Sin conexión con el servidor ($error). Ninguna empresa ficticia.")
                }
                visibles.isEmpty() -> Tarjeta(Modifier.fillMaxWidth()) {
                    Text("Sin resultados", fontWeight = FontWeight.Bold, color = Colores.Texto)
                    Text("El servidor no devolvió empresas para esta búsqueda.",
                        color = Colores.TextoSecundario, fontSize = 13.sp)
                }
                else -> visibles.forEach { nombre ->
                    Tarjeta(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoEnCaja(Icons.Filled.Business, Colores.Morado, Colores.LilaActivo, 52)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(nombre, fontWeight = FontWeight.Bold, color = Colores.Texto, fontSize = 16.sp)
                                Text("Empresa real del servidor", color = Colores.TextoSecundario, fontSize = 12.sp)
                                Insignia("Activa", Colores.Morado, Colores.LilaActivo)
                            }
                            BotonCirculo(Icons.Filled.Edit, "Editar") {
                                aviso = "$nombre: editar en su turno del bucle" }
                            Spacer(Modifier.width(8.dp))
                            BotonCirculo(Icons.Filled.Delete, "Eliminar") {
                                aviso = "$nombre: eliminar exige confirmación y su turno del bucle" }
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
