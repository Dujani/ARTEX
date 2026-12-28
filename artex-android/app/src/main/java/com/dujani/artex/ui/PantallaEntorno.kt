package com.dujani.artex.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.Red
import com.dujani.artex.Ruta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 001 Elegir entorno. Selección real: Continuar entra en Local o pasa la
 * dirección escrita al acceso Remoto. Comprobar conexión / Estado del motor
 * hacen una petición real a /api/auth/status; sin comprobar no se afirma
 * «En línea».
 */
@Composable
fun PantallaEntorno(
    direccionInicial: String,
    alContinuar: (entorno: String, direccion: String) -> Unit,
    alBorrarSesion: () -> Unit,
) {
    var seleccion by remember { mutableStateOf("Remoto") }
    var direccion by remember { mutableStateOf(direccionInicial.ifBlank { "https://artex.local" }) }
    var menuAbierto by remember { mutableStateOf(false) }
    var estadoConexion by remember { mutableStateOf<String?>(null) }
    var comprobando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun comprobar() {
        if (comprobando) return
        comprobando = true
        estadoConexion = "Comprobando conexión directa…"
        scope.launch {
            estadoConexion = try {
                val r = withContext(Dispatchers.IO) {
                    Red.pedir(direccion.trim(), Ruta("GET", "/api/auth/status", "Acceso"), null, emptyMap())
                }
                if (r.codigo in 200..499) "En línea (HTTP ${r.codigo})"
                else "ERROR HTTP ${r.codigo}: ${r.cuerpo.take(160)}"
            } catch (e: Exception) {
                "Sin conexión: ${e.message}"
            }
            comprobando = false
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Cabecera grande 001: logo A + ARTEX + subtítulo, botón ⋮ a la derecha.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Logo(Modifier.size(56.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                TextoArtex(32)
                Text("Pentesting autónomo con evidencias", color = Suave, fontSize = 13.sp)
            }
            Box {
                IconButton(
                    onClick = { menuAbierto = true },
                    modifier = Modifier.clip(CircleShape).background(Tarjeta)
                        .border(1.dp, Borde, CircleShape),
                ) { Icon(Icons.Filled.MoreVert, contentDescription = "Más opciones", tint = Texto) }
                DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                    DropdownMenuItem(
                        text = { Text("Usar entorno Local") },
                        onClick = { seleccion = "Local"; menuAbierto = false },
                    )
                    DropdownMenuItem(
                        text = { Text("Usar servidor remoto") },
                        onClick = { seleccion = "Remoto"; menuAbierto = false },
                    )
                    DropdownMenuItem(
                        text = { Text("Borrar sesión guardada") },
                        onClick = { alBorrarSesion(); menuAbierto = false },
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        TituloPantalla("Elegir entorno", "Selecciona dónde se ejecutará el motor de ARTEX.")

        TarjetaEntorno(
            seleccionada = seleccion == "Remoto",
            icono = Icons.Filled.Dns,
            titulo = "Servidor remoto",
            insignia = { Insignia("Recomendado", Verde, VerdeFondo) },
            descripcion = "Motor completo, sandbox y PostgreSQL en tu servidor Linux",
            alPulsar = { seleccion = "Remoto" },
        ) {
            HorizontalDivider(color = Borde, modifier = Modifier.padding(vertical = 10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ChipCapacidad(Icons.Filled.ViewInAr, "Sandbox")
                SeparadorChip()
                ChipCapacidad(Icons.Filled.Storage, "PostgreSQL")
                SeparadorChip()
                ChipCapacidad(Icons.Filled.Bolt, "Potencia total")
            }
        }

        TarjetaEntorno(
            seleccionada = seleccion == "Local",
            icono = Icons.Filled.Smartphone,
            titulo = "Local",
            insignia = { Insignia("Limitado", Ambar, AmbarFondo) },
            descripcion = "Cliente y capacidades verificadas en este teléfono",
            alPulsar = { seleccion = "Local" },
        )

        FilaMenu(Icons.Filled.Link, "Administrar conexiones") {
            seleccion = "Remoto"
            estadoConexion = "Dirección editable abajo; la sesión se guarda cifrada en Keystore " +
                "tras iniciar sesión. Borrarla: menú ⋮."
        }
        FilaMenu(Icons.Filled.ShowChart, "Comprobar conexión") { comprobar() }
        FilaMenu(
            Icons.Filled.Memory, "Estado del motor",
            extra = {
                when {
                    comprobando -> Insignia("Comprobando…", Ambar, AmbarFondo)
                    estadoConexion?.startsWith("En línea") == true ->
                        Insignia("En línea", Verde, VerdeFondo)
                    estadoConexion != null -> Insignia("Sin conexión", Rojo, RojoFondo)
                    else -> Insignia("Sin comprobar", Suave, GrisFondo)
                }
            },
        ) { comprobar() }
        if (estadoConexion != null) {
            Text(estadoConexion!!, fontSize = 13.sp,
                color = if (estadoConexion!!.startsWith("En línea")) Verde else Suave)
        }

        Text("Dirección del servidor", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Texto)
        OutlinedTextField(
            value = direccion,
            onValueChange = { direccion = it },
            singleLine = true,
            enabled = seleccion == "Remoto",
            leadingIcon = { Icon(Icons.Filled.Language, contentDescription = null, tint = Morado) },
            trailingIcon = {
                if (direccion.isNotEmpty()) {
                    IconButton(onClick = { direccion = "" }) {
                        Icon(Icons.Filled.Cancel, contentDescription = "Borrar dirección", tint = Suave)
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Morado, unfocusedBorderColor = Borde,
                focusedContainerColor = Tarjeta, unfocusedContainerColor = Tarjeta,
                disabledContainerColor = GrisFondo,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            "Usa la URL de tu instancia ARTEX.\nDebe ser accesible desde esta red.",
            color = Suave, fontSize = 13.sp,
        )

        Button(
            onClick = { alContinuar(seleccion, direccion.trim().trimEnd('/')) },
            enabled = seleccion == "Local" || direccion.isNotBlank(),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Morado, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text("Continuar", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Filled.ArrowForward, contentDescription = null)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoCuadro(Icons.Filled.VerifiedUser, tamano = 40.dp)
            Spacer(Modifier.width(12.dp))
            Text(
                "Sin objetivos sin autorización y alcance documentado.",
                color = Suave, fontSize = 14.sp,
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun TarjetaEntorno(
    seleccionada: Boolean,
    icono: ImageVector,
    titulo: String,
    insignia: @Composable () -> Unit,
    descripcion: String,
    alPulsar: () -> Unit,
    extra: (@Composable ColumnScope.() -> Unit)? = null,
) {
    TarjetaArtex(
        Modifier.fillMaxWidth().clickable { alPulsar() },
        fondo = if (seleccionada) LilaFondo else Tarjeta,
        bordeColor = if (seleccionada) Morado else Borde,
        bordeAncho = if (seleccionada) 1.5.dp else 1.dp,
    ) {
        Row(verticalAlignment = Alignment.Top) {
            IconoCuadro(icono, tamano = 56.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(titulo, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = Texto,
                        modifier = Modifier.weight(1f))
                    insignia()
                }
                Text(descripcion, color = Suave, fontSize = 14.sp,
                    modifier = Modifier.padding(top = 4.dp, end = 28.dp))
            }
        }
        // Radio a la derecha, alineado con la descripción como en 0001.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            if (seleccionada) {
                Box(Modifier.size(26.dp).clip(CircleShape).background(Morado),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Check, contentDescription = "Seleccionado",
                        tint = Color.White, modifier = Modifier.size(16.dp))
                }
            } else {
                Box(Modifier.size(26.dp).clip(CircleShape).border(1.5.dp, Borde, CircleShape))
            }
        }
        if (extra != null) extra()
    }
}

@Composable
private fun ChipCapacidad(icono: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = Morado, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(texto, fontSize = 13.sp, color = Texto)
    }
}

@Composable
private fun SeparadorChip() {
    Box(Modifier.padding(horizontal = 10.dp).width(1.dp).height(18.dp).background(Borde))
}
