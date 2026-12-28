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
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Cabecera grande 001: logo A + ARTEX + subtítulo, botón ⋮ a la derecha.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Logo(Modifier.size(44.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                TextoArtex(26)
                Text("Pentesting autónomo con evidencias", color = Suave, fontSize = 12.sp, lineHeight = 15.sp)
            }
            Box {
                IconButton(
                    onClick = { menuAbierto = true },
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Tarjeta)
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

        Column {
            TituloPantalla(
                "Elegir entorno", "Selecciona dónde se ejecutará el motor de ARTEX.",
                tamanoTitulo = 24, tamanoSubtitulo = 14,
            )
        }

        TarjetaEntorno(
            seleccionada = seleccion == "Remoto",
            icono = Icons.Filled.Dns,
            titulo = "Servidor remoto",
            insignia = { Insignia("Recomendado", Verde, VerdeFondo) },
            descripcion = "Motor completo, sandbox y PostgreSQL en tu servidor Linux",
            alPulsar = { seleccion = "Remoto" },
        ) {
            HorizontalDivider(color = Borde, modifier = Modifier.padding(vertical = 8.dp))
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

        FilaMenu(Icons.Filled.Link, "Administrar conexiones", paddingVertical = 8.dp, tamanoTexto = 15) {
            seleccion = "Remoto"
            estadoConexion = "Dirección editable abajo; la sesión se guarda cifrada en Keystore " +
                "tras iniciar sesión. Borrarla: menú ⋮."
        }
        FilaMenu(Icons.Filled.ShowChart, "Comprobar conexión", paddingVertical = 8.dp, tamanoTexto = 15) { comprobar() }
        FilaMenu(
            Icons.Filled.Memory, "Estado del motor",
            paddingVertical = 8.dp, tamanoTexto = 15,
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

        Text("Dirección del servidor", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 18.sp, color = Texto)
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
            modifier = Modifier.fillMaxWidth().height(52.dp),
        )
        Text(
            "Usa la URL de tu instancia ARTEX.\nDebe ser accesible desde esta red.",
            color = Suave, fontSize = 12.5.sp, lineHeight = 16.sp,
        )

        Button(
            onClick = { alContinuar(seleccion, direccion.trim().trimEnd('/')) },
            enabled = seleccion == "Local" || direccion.isNotBlank(),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Morado, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(50.dp),
        ) {
            Text("Continuar", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Filled.ArrowForward, contentDescription = null)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoCuadro(Icons.Filled.VerifiedUser, tamano = 36.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                "Sin objetivos sin autorización y alcance documentado.",
                color = Suave, fontSize = 13.sp, lineHeight = 16.sp,
            )
        }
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
        padding = 12.dp,
    ) {
        Row(verticalAlignment = Alignment.Top) {
            IconoCuadro(icono, tamano = 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                    lineHeight = 20.sp, color = Texto)
                Text(descripcion, color = Suave, fontSize = 13.5.sp, lineHeight = 17.sp,
                    modifier = Modifier.padding(top = 3.dp, end = 8.dp))
            }
            // Insignia arriba y radio debajo, a la derecha como en 0001,
            // sin fila extra que alargue la tarjeta.
            Column(horizontalAlignment = Alignment.End) {
                insignia()
                Spacer(Modifier.height(8.dp))
                if (seleccionada) {
                    Box(Modifier.size(24.dp).clip(CircleShape).background(Morado),
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Check, contentDescription = "Seleccionado",
                            tint = Color.White, modifier = Modifier.size(15.dp))
                    }
                } else {
                    Box(Modifier.size(24.dp).clip(CircleShape).border(1.5.dp, Borde, CircleShape))
                }
            }
        }
        if (extra != null) extra()
    }
}

@Composable
private fun ChipCapacidad(icono: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = Morado, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(texto, fontSize = 12.5.sp, color = Texto)
    }
}

@Composable
private fun SeparadorChip() {
    Box(Modifier.padding(horizontal = 8.dp).width(1.dp).height(16.dp).background(Borde))
}
