package com.dujani.artex.mas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dujani.artex.componentes.*
import com.dujani.artex.tema.Colores

// Organizacion leida del original: web/src/navigation/sidebar/sidebar-items.ts
// 6 grupos y 23 destinos, en espanol, cada uno en su apartado.
data class Destino(val nombre: String, val icono: ImageVector, val descripcion: String)
data class Grupo(val nombre: String, val destinos: List<Destino>)

val GRUPOS: List<Grupo> = listOf(
    Grupo("Resumen", listOf(
        Destino("Panel", Icons.Filled.Home, "Resumen de tu entorno de seguridad"),
        Destino("Chat", Icons.Filled.Chat, "Conversación con el agente")
    )),
    Grupo("Evaluaciones", listOf(
        Destino("Tareas", Icons.Filled.Assignment, "Evaluaciones y su detalle en 12 pestañas"),
        Destino("Hallazgos", Icons.Filled.Shield, "Hallazgos con evidencia vinculada"),
        Destino("Activos", Icons.Filled.Dns, "Inventario y cobertura de activos"),
        Destino("Sincronización de activos", Icons.Filled.Sync, "Fuentes externas de activos"),
        Destino("Espacio de trabajo", Icons.Filled.Folder, "Archivos de cada evaluación")
    )),
    Grupo("Evidencia", listOf(
        Destino("Tráfico", Icons.Filled.ShowChart, "Peticiones y respuestas capturadas"),
        Destino("Navegador", Icons.Filled.Language, "Navegador compartido del servidor"),
        Destino("Ejecución de herramientas", Icons.Filled.Terminal, "Herramientas ejecutadas con salida real"),
        Destino("Grabación LLM", Icons.Filled.RadioButtonChecked, "Grabaciones de modelos")
    )),
    Grupo("IA y herramientas", listOf(
        Destino("Modelos LLM", Icons.Filled.Psychology, "Proveedores y cadena de modelos"),
        Destino("Agentes", Icons.Filled.SmartToy, "Agentes del motor autónomo"),
        Destino("Habilidades", Icons.Filled.AutoAwesome, "Habilidades instaladas"),
        Destino("Herramientas", Icons.Filled.Build, "Catálogo de herramientas"),
        Destino("MCP", Icons.Filled.Extension, "Servidores MCP conectados")
    )),
    Grupo("Guardarraíles", listOf(
        Destino("Reglas de intercepción", Icons.Filled.Shield, "Aprobación previa de acciones"),
        Destino("Intercepción de activos", Icons.Filled.Block, "Activos protegidos"),
        Destino("Registros de aprobación", Icons.Filled.FactCheck, "Decisiones humanas registradas")
    )),
    Grupo("Administración", listOf(
        Destino("Notificaciones", Icons.Filled.Notifications, "Canales de aviso"),
        Destino("Bot de chat", Icons.Filled.Send, "Puente de mensajería"),
        Destino("Registros", Icons.Filled.Description, "Registros en vivo del servidor"),
        Destino("Ajustes del sistema", Icons.Filled.Settings, "Configuración del servidor")
    ))
)

@Composable
fun PantallaMas(remoto: Boolean, irA: (String) -> Unit, cambiarEntorno: () -> Unit) {
    var destinoAbierto by remember { mutableStateOf<Destino?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Cabecera("SEGURIDAD OFENSIVA")
        Column(Modifier.padding(horizontal = 18.dp)) {
            Text("Más", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Colores.Texto)
            Text("Todos los apartados de ARTEX", color = Colores.TextoSecundario, fontSize = 15.sp)
            Spacer(Modifier.height(14.dp))
            Tarjeta(Modifier.fillMaxWidth(), alTocar = cambiarEntorno) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(Icons.Filled.SwapHoriz, Colores.Morado, Colores.LilaActivo, 46)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Cambiar entorno", fontWeight = FontWeight.Bold, color = Colores.Texto)
                        Text(if (remoto) "Ahora: Servidor remoto" else "Ahora: Local",
                            color = Colores.TextoSecundario, fontSize = 13.sp)
                    }
                    Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
                }
            }
            GRUPOS.forEach { grupo ->
                Spacer(Modifier.height(20.dp))
                Text(grupo.nombre.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    color = Colores.TextoSecundario, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(10.dp))
                grupo.destinos.forEach { destino ->
                    Tarjeta(Modifier.fillMaxWidth(), alTocar = {
                        when (destino.nombre) {
                            "Panel", "Tareas", "Hallazgos", "Activos", "Tráfico", "Chat" -> irA(destino.nombre)
                            "Registros de aprobación", "Reglas de intercepción" -> irA("Aprobaciones")
                            else -> destinoAbierto = destino
                        }
                    }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconoEnCaja(destino.icono, Colores.Morado, Colores.LilaActivo, 46)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(destino.nombre, fontWeight = FontWeight.SemiBold, color = Colores.Texto)
                                Text(destino.descripcion, color = Colores.TextoSecundario, fontSize = 12.sp)
                            }
                            Icon(Icons.Filled.ChevronRight, null, tint = Colores.TextoSecundario)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    destinoAbierto?.let { destino ->
        AlertDialog(
            onDismissRequest = { destinoAbierto = null },
            title = { Text(destino.nombre) },
            text = {
                Column {
                    Text(destino.descripcion, color = Colores.TextoSecundario)
                    Spacer(Modifier.height(10.dp))
                    Proximamente(
                        if (remoto) "Apartado en reconstrucción píxel por píxel desde su imagen; su operación real del servidor se conecta en su turno, sin fingirla."
                        else "Este apartado requiere tu servidor ARTEX Linux; en Local no se finge su función."
                    )
                }
            },
            confirmButton = { TextButton(onClick = { destinoAbierto = null }) { Text("Cerrar") } }
        )
    }
}
