package com.dujani.artex.entorno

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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.red.ClienteArtex
import com.dujani.artex.tema.Colores
import kotlinx.coroutines.launch

// Imagen 001 Elegir entorno, elemento por elemento en orden de la imagen.
@Composable
fun PantallaEntorno(
    remotoInicial: Boolean,
    direccionInicial: String,
    alContinuar: (remoto: Boolean, direccion: String) -> Unit
) {
    var remoto by remember { mutableStateOf(remotoInicial) }
    var direccion by remember { mutableStateOf(direccionInicial) }
    var estadoMotor by remember { mutableStateOf<String?>(null) }
    var comprobando by remember { mutableStateOf(false) }
    var dialogoConexiones by remember { mutableStateOf(false) }
    val alcance = rememberCoroutineScope()

    fun comprobar() {
        if (!remoto) { estadoMotor = "Local limitado"; return }
        comprobando = true; estadoMotor = "Comprobando…"
        alcance.launch {
            val r = ClienteArtex.obtener(direccion, "/api/health")
            comprobando = false
            estadoMotor = if (r.isSuccess) "En línea" else "Sin conexión"
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA") {
            BotonCirculo(Icons.Filled.MoreVert, "Más opciones") { dialogoConexiones = true }
        }
        Column(Modifier.padding(horizontal = 18.dp)) {
            Text("Elegir entorno", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
            Text("Selecciona dónde se ejecutará el\nmotor de ARTEX.", color = Colores.TextoSecundario, fontSize = 16.sp)
            Spacer(Modifier.height(10.dp))

            Tarjeta(Modifier.fillMaxWidth(), seleccionada = remoto, alTocar = { remoto = true }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.Dns, Colores.Morado, Colores.LilaActivo, 54)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Servidor remoto", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Colores.Texto, modifier = Modifier.weight(1f))
                            Insignia("Recomendado", Colores.Verde, Colores.VerdeFondo)
                        }
                        Text("Motor completo, sandbox y PostgreSQL en tu servidor Linux",
                            color = Colores.TextoSecundario, fontSize = 14.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    if (remoto) Box(Modifier.size(28.dp).background(Colores.Morado, CircleShape), Alignment.Center) {
                        Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(17.dp))
                    } else Box(Modifier.size(28.dp).border(1.6.dp, Colores.Borde, CircleShape))
                }
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = Colores.Borde)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ChipEntorno(Icons.Filled.ViewInAr, "Sandbox")
                    ChipEntorno(Icons.Filled.Storage, "PostgreSQL")
                    ChipEntorno(Icons.Filled.Bolt, "Potencia total")
                }
            }
            Spacer(Modifier.height(10.dp))

            Tarjeta(Modifier.fillMaxWidth(), seleccionada = !remoto, alTocar = { remoto = false }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.PhoneAndroid, Colores.TextoSecundario, Color(0xFFF1F0F4), 54)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Local", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Colores.Texto, modifier = Modifier.weight(1f))
                            Insignia("Limitado", Colores.Ambar, Colores.AmbarFondo)
                        }
                        Text("Cliente y capacidades verificadas en este teléfono",
                            color = Colores.TextoSecundario, fontSize = 14.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    if (!remoto) Box(Modifier.size(28.dp).background(Colores.Morado, CircleShape), Alignment.Center) {
                        Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(17.dp))
                    } else Box(Modifier.size(28.dp).border(1.6.dp, Colores.Borde, CircleShape))
                }
            }
            Spacer(Modifier.height(10.dp))

            FilaMenu(Icons.Filled.Link, "Administrar conexiones", null) { dialogoConexiones = true }
            Spacer(Modifier.height(10.dp))
            FilaMenu(Icons.Filled.MonitorHeart, "Comprobar conexión", if (comprobando) "…" else null) { comprobar() }
            Spacer(Modifier.height(10.dp))
            FilaMenu(Icons.Filled.Memory, "Estado del motor", estadoMotor) { comprobar() }
            Spacer(Modifier.height(12.dp))

            Text("Dirección del servidor", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Colores.Texto)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = direccion, onValueChange = { direccion = it },
                modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = remoto,
                leadingIcon = { Icon(Icons.Filled.Language, null, tint = Colores.Morado) },
                trailingIcon = {
                    if (direccion.isNotEmpty()) IconButton(onClick = { direccion = "" }) {
                        Icon(Icons.Filled.Cancel, "Limpiar", tint = Colores.TextoSecundario)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Colores.Morado, unfocusedBorderColor = Colores.Borde,
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color(0xFFF3F2F6)
                )
            )
            Spacer(Modifier.height(8.dp))
            Text("Usa la URL de tu instancia ARTEX.\nDebe ser accesible desde esta red.",
                color = Colores.TextoSecundario, fontSize = 14.sp)
            Spacer(Modifier.height(10.dp))

            Box(
                Modifier.fillMaxWidth().height(58.dp).shadow(8.dp, RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(Colores.MoradoOscuro, Colores.Morado)), RoundedCornerShape(16.dp))
                    .clickable { alContinuar(remoto, direccion) },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Continuar", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.Filled.ArrowForward, null, tint = Color.White)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoEnCaja(Icons.Filled.Shield, Colores.Morado, Colores.LilaActivo, 46)
                Spacer(Modifier.width(12.dp))
                Text("Sin objetivos sin autorización y alcance documentado.",
                    color = Colores.TextoSecundario, fontSize = 14.sp)
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (dialogoConexiones) {
        AlertDialog(
            onDismissRequest = { dialogoConexiones = false },
            title = { Text("Administrar conexiones") },
            text = { Text(if (remoto) "Conexión remota directa a: $direccion\nSin intermediarios ni proxy del sistema."
                           else "Modo Local: cliente en este teléfono, motor completo en servidor.") },
            confirmButton = { TextButton(onClick = { dialogoConexiones = false }) { Text("Cerrar") } }
        )
    }
}

@Composable
private fun ChipEntorno(icono: androidx.compose.ui.graphics.vector.ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, null, tint = Colores.Morado, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(texto, fontSize = 13.sp, color = Colores.Texto)
    }
}

@Composable
private fun FilaMenu(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    texto: String, valor: String?, alTocar: () -> Unit
) {
    Tarjeta(Modifier.fillMaxWidth(), alTocar = alTocar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoEnCaja(icono, Colores.Morado, Colores.LilaActivo, 44)
            Spacer(Modifier.width(14.dp))
            Text(texto, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Colores.Texto, modifier = Modifier.weight(1f))
            if (valor != null) {
                val enLinea = valor == "En línea"
                if (enLinea) Box(Modifier.size(8.dp).background(Colores.Verde, CircleShape))
                Spacer(Modifier.width(6.dp))
                Text(valor, color = if (enLinea) Colores.Verde else Colores.TextoSecundario,
                    fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.width(6.dp))
            }
            Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
        }
    }
}
